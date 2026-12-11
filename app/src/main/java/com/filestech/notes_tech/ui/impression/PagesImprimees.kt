package com.filestech.notes_tech.ui.impression

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.print.PrintAttributes
import android.print.pdf.PrintedPdfDocument
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import android.text.style.UnderlineSpan
import androidx.core.graphics.withSave
import com.filestech.notes_tech.domain.markdown.CellAlignment
import com.filestech.notes_tech.domain.markdown.RunStyle
import com.filestech.notes_tech.domain.markdown.TextRun
import java.io.OutputStream

/**
 * **D-060 (3.7.0): a printed note, measured for one paper** — what the print screen asks for again at each
 * change of paper, orientation or margins. Built off the main thread (a long note takes a while to
 * measure); [ecrire] then draws it into a PDF, page by page.
 *
 * - **Black on white**, whatever the note's colour or the app's theme: paper. A done task is greyed, as in
 *   the reading; code on a light grey ground; a quote has its bar; links are underlined, their address
 *   left out (a `[[Title]]` means nothing on paper, a web address would make every line twice as long).
 * - Drawn with [StaticLayout] on [PrintedPdfDocument]'s pages — **no WebView**: no HTML to escape, no engine
 *   to keep from loading anything, and the same reading as the screen ([ElementsImprimes]).
 * - Units are PostScript points, 1/72 inch, those of a PDF page. Margins at least [MARGE], more if the
 *   printer asks; the page number, "2 / 5", in the bottom margin.
 *
 * @param verifier called between elements and between pages; it cancels by throwing, as
 *   [com.filestech.notes_tech.domain.markdown.MarkdownPreviewReader.read]'s.
 */
internal class PagesImprimees(
    private val context: Context,
    private val attributs: PrintAttributes,
    elements: List<ElementImprime>,
    verifier: () -> Unit = {},
) {
    private val media = requireNotNull(attributs.mediaSize) { "aucun format de papier" }

    // As `PrintedPdfDocument` sizes its pages: mils to points, truncated.
    private val largeurDePage = points(media.widthMils).toInt().toFloat()
    private val hauteurDePage = points(media.heightMils).toInt().toFloat()
    private val marges = attributs.minMargins ?: PrintAttributes.Margins.NO_MARGINS

    // On a very small paper, margins of a quarter of it at most: some text must fit.
    private val gauche = margeDe(marges.leftMils, largeurDePage)
    private val droite = largeurDePage - margeDe(marges.rightMils, largeurDePage)
    private val haut = margeDe(marges.topMils, hauteurDePage)
    private val margeDuBas = margeDe(marges.bottomMils, hauteurDePage)
    private val hauteurUtile = (hauteurDePage - haut - margeDuBas).coerceAtLeast(1f)

    private val rendus: List<Rendu>
    private val pages: List<List<Pagination.Morceau>>

    init {
        rendus = elements.map { element ->
            verifier()
            when (element) {
                is ElementImprime.Paragraphe -> Texte(element)
                is ElementImprime.Tableau -> Grille(element)
                is ElementImprime.Trait -> Filet(element)
            }
        }
        val blocs = elements.mapIndexed { index, element ->
            Pagination.Bloc(
                lignes = rendus[index].lignes,
                espaceAvant = espaceAvant(elements.getOrNull(index - 1), element),
                avecLeSuivant = element is ElementImprime.Paragraphe && element.sorte in TITRES,
            )
        }
        pages = Pagination.paginer(blocs, hauteurUtile)
    }

    /** How many pages: at least one, blank for an empty note. */
    val nombre: Int get() = pages.size

    /**
     * Every page, into [sortie] — which is NOT closed: it writes into the print screen's file, which the
     * print screen closes itself.
     */
    fun ecrire(sortie: OutputStream, verifier: () -> Unit = {}) {
        val document = PrintedPdfDocument(context, attributs)
        try {
            pages.forEachIndexed { numero, morceaux ->
                verifier()
                val page = document.startPage(numero)
                dessinerLaPage(page.canvas, numero, morceaux)
                document.finishPage(page)
            }
            document.writeTo(sortie)
        } finally {
            document.close()
        }
    }

    private fun dessinerLaPage(toile: Canvas, numero: Int, morceaux: List<Pagination.Morceau>) {
        toile.withSave {
            clipRect(0f, haut, largeurDePage, haut + hauteurUtile)
            translate(0f, haut)
            morceaux.forEach { rendus[it.bloc].dessiner(this, it.de, it.jusqua, it.y) }
        }
        val pied = PEINTURE_DU_PIED
        toile.drawText("${numero + 1} / $nombre", largeurDePage / 2, hauteurDePage - margeDuBas / 2, pied)
    }

    private fun margeDe(mils: Int, cote: Float): Float = maxOf(MARGE, points(mils)).coerceAtMost(cote / 4)

    /** The left of a text in [dans]: one step per list, one bar's room per quote. */
    private fun retrait(dans: List<Contenant>): Float = dans.sumOf { contenant ->
        when (contenant) {
            Contenant.LISTE -> RETRAIT_DE_LISTE.toDouble()
            Contenant.CITATION -> RETRAIT_DE_CITATION.toDouble()
        }
    }.toFloat()

    /**
     * Where a text in [dans] starts — far enough from the right edge, however deep it is nested; never left
     * of the margin, on a paper narrower than that.
     */
    private fun xDe(dans: List<Contenant>): Float =
        (gauche + retrait(dans)).coerceAtMost(maxOf(gauche, droite - LARGEUR_MINIMALE))

    /** A quote's bar for each quote in [dans], from [dessus] to [dessous]. */
    private fun barres(toile: Canvas, dans: List<Contenant>, dessus: Float, dessous: Float) {
        dans.forEachIndexed { index, contenant ->
            if (contenant != Contenant.CITATION) return@forEachIndexed
            val x = xDe(dans.subList(0, index))
            toile.drawRect(x, dessus, x + LARGEUR_DE_BARRE, dessous, PEINTURE_DE_BARRE)
        }
    }

    /** What a page cut lays out: line heights, and how to draw lines [de] until [jusqua] at [y]. */
    private sealed interface Rendu {
        val lignes: List<Float>

        fun dessiner(toile: Canvas, de: Int, jusqua: Int, y: Float)
    }

    private inner class Texte(private val element: ElementImprime.Paragraphe) : Rendu {
        private val peinture = peinture(element.sorte, element.fait)
        private val x = xDe(element.dans)
        private val largeur = (droite - x).toInt().coerceAtLeast(1)
        private val disposition = disposer(texteDe(element.runs), peinture, largeur)

        override val lignes: List<Float> = List(disposition.lineCount) { ligne ->
            (disposition.getLineBottom(ligne) - disposition.getLineTop(ligne)).toFloat()
        }

        override fun dessiner(toile: Canvas, de: Int, jusqua: Int, y: Float) {
            val dessus = disposition.getLineTop(de).toFloat()
            val hauteur = disposition.getLineBottom(jusqua - 1) - dessus
            barres(toile, element.dans, y, y + hauteur)
            if (element.sorte == Sorte.CODE) {
                toile.drawRect(x - FOND_AUTOUR, y, x + largeur, y + hauteur, PEINTURE_DU_FOND_DE_CODE)
            }
            toile.withSave {
                // Its lines only: the layout holds the whole text, other lines of which are on other pages.
                clipRect(0f, y, largeurDePage, y + hauteur)
                translate(x, y - dessus)
                disposition.draw(this)
            }
            val marque = element.marque
            if (de == 0 && marque != null) {
                // Before the text of the item it marks: after the innermost list, before any quote's bar.
                val derniereListe = element.dans.lastIndexOf(Contenant.LISTE)
                val bord = xDe(element.dans.subList(0, derniereListe + 1)) - ECART_DE_LA_MARQUE
                marquer(toile, marque, bord, y + disposition.getLineBaseline(0) - dessus, peinture)
            }
        }
    }

    private inner class Grille(private val element: ElementImprime.Tableau) : Rendu {
        private val x = xDe(element.dans)
        private val tableau = element.tableau
        private val rangees = listOfNotNull(tableau.header.takeIf { it.isNotEmpty() }) + tableau.rows
        private val colonnes = rangees.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
        private val largeurDeColonne = (droite - x) / colonnes
        private val cellules: List<List<StaticLayout>> = rangees.mapIndexed { rang, rangee ->
            val entete = rang == 0 && tableau.header.isNotEmpty()
            val peinture = peinture(Sorte.CORPS, fait = false).apply { if (entete) typeface = Typeface.DEFAULT_BOLD }
            val largeur = (largeurDeColonne - 2 * MARGE_DE_CELLULE).toInt().coerceAtLeast(1)
            List(colonnes) { colonne ->
                disposer(texteDe(rangee.getOrNull(colonne).orEmpty()), peinture, largeur, alignement(colonne))
            }
        }

        override val lignes: List<Float> = cellules.map { rangee -> rangee.maxOf { it.height } + 2 * MARGE_DE_CELLULE }

        override fun dessiner(toile: Canvas, de: Int, jusqua: Int, y: Float) {
            var dessus = y
            for (rang in de until jusqua) {
                val hauteur = lignes[rang]
                barres(toile, element.dans, dessus, dessus + hauteur)
                cellules[rang].forEachIndexed { colonne, cellule ->
                    val gaucheDeCellule = x + colonne * largeurDeColonne
                    toile.drawRect(
                        gaucheDeCellule,
                        dessus,
                        gaucheDeCellule + largeurDeColonne,
                        dessus + hauteur,
                        PEINTURE_DE_BORDURE,
                    )
                    toile.withSave {
                        translate(gaucheDeCellule + MARGE_DE_CELLULE, dessus + MARGE_DE_CELLULE)
                        cellule.draw(this)
                    }
                }
                dessus += hauteur
            }
        }

        private fun alignement(colonne: Int): Layout.Alignment = when (tableau.alignments.getOrNull(colonne)) {
            CellAlignment.CENTER -> Layout.Alignment.ALIGN_CENTER
            CellAlignment.END -> Layout.Alignment.ALIGN_OPPOSITE
            CellAlignment.START, null -> Layout.Alignment.ALIGN_NORMAL
        }
    }

    private inner class Filet(private val element: ElementImprime.Trait) : Rendu {
        override val lignes: List<Float> = listOf(HAUTEUR_DE_FILET)

        override fun dessiner(toile: Canvas, de: Int, jusqua: Int, y: Float) {
            barres(toile, element.dans, y, y + HAUTEUR_DE_FILET)
            val milieu = y + HAUTEUR_DE_FILET / 2
            toile.drawLine(xDe(element.dans), milieu, droite, milieu, PEINTURE_DE_FILET)
        }
    }

    private companion object {
        /** 3/4 inch: Word's and LibreOffice's narrowest usual margin. */
        const val MARGE = 54f
        const val RETRAIT_DE_LISTE = 20f
        const val RETRAIT_DE_CITATION = 12f
        const val LARGEUR_DE_BARRE = 2f
        const val ECART_DE_LA_MARQUE = 5f
        const val FOND_AUTOUR = 3f
        const val MARGE_DE_CELLULE = 4f
        const val HAUTEUR_DE_FILET = 12f
        const val LARGEUR_MINIMALE = 120f
        const val ESPACE_ENTRE_BLOCS = 8f
        const val ESPACE_DANS_UNE_LISTE = 3f
        const val ESPACE_SOUS_LE_TITRE = 14f
        const val INTERLIGNE = 1.15f
        const val NOIR = 0xFF000000.toInt()
        const val GRIS = 0xFF666666.toInt()
        const val GRIS_CLAIR = 0xFFBBBBBB.toInt()
        const val FOND_DE_CODE = 0xFFEEEEEE.toInt()

        val TITRES = setOf(Sorte.TITRE_DE_LA_NOTE, Sorte.TITRE_1, Sorte.TITRE_2, Sorte.TITRE_3, Sorte.TITRE_4)

        val PEINTURE_DE_BARRE = Paint().apply { color = GRIS_CLAIR }
        val PEINTURE_DU_FOND_DE_CODE = Paint().apply { color = FOND_DE_CODE }
        val PEINTURE_DE_BORDURE = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.5f
            color = GRIS
        }
        val PEINTURE_DE_FILET = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 0.75f
            color = GRIS_CLAIR
        }
        val PEINTURE_DU_PIED = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 8f
            color = GRIS
            textAlign = Paint.Align.CENTER
        }

        fun points(mils: Int): Float = mils / 1000f * 72f

        fun espaceAvant(precedent: ElementImprime?, element: ElementImprime): Float = when {
            precedent == null -> 0f
            precedent is ElementImprime.Paragraphe && precedent.sorte == Sorte.TITRE_DE_LA_NOTE -> ESPACE_SOUS_LE_TITRE
            Contenant.LISTE in precedent.dans && Contenant.LISTE in element.dans -> ESPACE_DANS_UNE_LISTE
            else -> ESPACE_ENTRE_BLOCS
        }

        fun peinture(sorte: Sorte, fait: Boolean) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = when (sorte) {
                Sorte.TITRE_DE_LA_NOTE -> 20f
                Sorte.TITRE_1 -> 17f
                Sorte.TITRE_2 -> 14.5f
                Sorte.TITRE_3 -> 12.5f
                Sorte.TITRE_4 -> 11.5f
                Sorte.CORPS -> 11f
                Sorte.CODE -> 9.5f
            }
            typeface = when (sorte) {
                Sorte.CORPS -> Typeface.DEFAULT
                Sorte.CODE -> Typeface.MONOSPACE
                else -> Typeface.DEFAULT_BOLD
            }
            color = if (fait) GRIS else NOIR
        }

        // `Layout`'s break strategy, API 23 — lint wants `LineBreaker`'s, API 29, of the same value (1).
        @SuppressLint("WrongConstant")
        fun disposer(
            texte: CharSequence,
            peinture: TextPaint,
            largeur: Int,
            alignement: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        ): StaticLayout = StaticLayout.Builder.obtain(texte, 0, texte.length, peinture, largeur)
            .setAlignment(alignement)
            .setLineSpacing(0f, INTERLIGNE)
            .setIncludePad(false)
            .setBreakStrategy(Layout.BREAK_STRATEGY_HIGH_QUALITY)
            .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NORMAL)
            .build()

        /** The runs as styled text: the reading's styles, in black and grey. */
        fun texteDe(runs: List<TextRun>): CharSequence {
            val texte = SpannableStringBuilder()
            runs.forEach { run ->
                val debut = texte.length
                texte.append(run.text)
                if (texte.length == debut) return@forEach
                fun marquer(style: Any) = texte.setSpan(style, debut, texte.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                val styles = run.styles
                if (RunStyle.BOLD in styles) marquer(StyleSpan(Typeface.BOLD))
                // An image stands as its text, never loaded: in grey italics, as the reading shows it.
                if (RunStyle.ITALIC in styles || RunStyle.IMAGE in styles) marquer(StyleSpan(Typeface.ITALIC))
                if (RunStyle.IMAGE in styles) marquer(ForegroundColorSpan(GRIS))
                if (RunStyle.STRIKETHROUGH in styles) marquer(StrikethroughSpan())
                if (RunStyle.CODE in styles) {
                    marquer(TypefaceSpan("monospace"))
                    marquer(BackgroundColorSpan(FOND_DE_CODE))
                }
                if (run.link != null) marquer(UnderlineSpan())
            }
            return texte
        }

        /** [marque] drawn so that it ends at [bord], on the text's first [ligneDeBase]. */
        fun marquer(toile: Canvas, marque: Marque, bord: Float, ligneDeBase: Float, peinture: TextPaint) {
            when (marque) {
                Marque.Puce -> aGauche(toile, "•", bord, ligneDeBase, peinture)
                is Marque.Numero -> aGauche(toile, marque.texte, bord, ligneDeBase, peinture)
                is Marque.Case -> {
                    // Drawn, not a ☐ character: a font may lack it, or show it as a colour emoji.
                    val cote = peinture.textSize * 0.8f
                    val gaucheDeCase = bord - cote
                    val dessus = ligneDeBase - cote
                    val trait = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 0.8f
                        color = peinture.color
                    }
                    toile.drawRect(gaucheDeCase, dessus, bord, ligneDeBase, trait)
                    if (marque.faite) {
                        val coche = Path().apply {
                            moveTo(gaucheDeCase + cote * 0.2f, dessus + cote * 0.55f)
                            lineTo(gaucheDeCase + cote * 0.42f, dessus + cote * 0.78f)
                            lineTo(gaucheDeCase + cote * 0.82f, dessus + cote * 0.22f)
                        }
                        toile.drawPath(coche, trait.apply { strokeWidth = 1.2f })
                    }
                    marque.numero?.let { aGauche(toile, it, gaucheDeCase - ECART_DE_LA_MARQUE, ligneDeBase, peinture) }
                }
            }
        }

        fun aGauche(toile: Canvas, texte: String, bord: Float, ligneDeBase: Float, peinture: TextPaint) {
            toile.drawText(texte, bord - peinture.measureText(texte), ligneDeBase, peinture)
        }
    }
}
