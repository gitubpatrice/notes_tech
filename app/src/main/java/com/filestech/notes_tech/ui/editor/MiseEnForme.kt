package com.filestech.notes_tech.ui.editor

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/** D-058 (3.7.0): the buttons of the formatting bar. */
enum class GesteDeMiseEnForme { GRAS, ITALIQUE, TITRE, LISTE, CASE }

/**
 * **The formatting bar (3.7.0, D-058)**: bold, italic, heading, bullet list and checklist, written in the
 * Markdown the reading draws, where the cursor or the selection is.
 *
 * - A second press takes back what the first wrote: bold on a bold word makes it plain again, a heading
 *   goes `#`, `##`, `###`, then plain, a list whose lines all have a marker loses them. Each press is one
 *   step of the undo history, alone (see `HistoriqueDEcriture.noter`).
 * - Bold and italic go around the selection LINE BY LINE — emphasis does not cross a line in Markdown, and
 *   `**- a⏎- b**` would break the list —, never around a line's marker or heading `#`. See [Emphase].
 * - Checklist is D-048's [ListeACocher], the menu entry's rule.
 *
 * Pure, as [ListeACocher] and [InsertionDeTexte]: an offset wrong by one shows nowhere but in a test.
 */
internal object MiseEnForme {

    fun appliquer(geste: GesteDeMiseEnForme, valeur: TextFieldValue): TextFieldValue = when (geste) {
        GesteDeMiseEnForme.GRAS -> Emphase.basculer(valeur, Emphase.Sorte.GRAS)
        GesteDeMiseEnForme.ITALIQUE -> Emphase.basculer(valeur, Emphase.Sorte.ITALIQUE)
        GesteDeMiseEnForme.TITRE -> ParLignes.modifier(valeur, ::titres)
        GesteDeMiseEnForme.LISTE -> ParLignes.modifier(valeur, ::puces)
        GesteDeMiseEnForme.CASE -> ListeACocher.basculer(valeur)
    }

    /** Where a line's own text starts: past its container, list marker, box, and heading `#`. */
    fun debutDuTexte(ligne: String): Int {
        val debut = DebutsDeLigne.lire(ligne).longueur
        return debut + (TITRE.find(ligne.substring(debut))?.value?.length ?: 0)
    }

    /**
     * The next level, read on the first line — 1, 2, 3, then none — written on every line, after its list
     * marker if it has one (`- # a` is a heading in an item, as CommonMark reads it).
     */
    private fun titres(lignes: List<String>): List<Remplacement?> {
        val premiere = lignes.firstOrNull() ?: return emptyList()
        val niveau = titreDe(premiere)?.groupValues?.get(1)?.length ?: 0
        val nouveau = if (niveau >= NIVEAU_MAX) "" else "#".repeat(niveau + 1) + " "
        return lignes.map { ligne ->
            val ici = DebutsDeLigne.lire(ligne).longueur
            val actuel = titreDe(ligne)?.value.orEmpty()
            if (actuel == nouveau) null else Remplacement(ici, actuel.length, nouveau)
        }
    }

    private fun titreDe(ligne: String): MatchResult? = TITRE.find(ligne.substring(DebutsDeLigne.lire(ligne).longueur))

    /**
     * `- ` after the container of each line with no marker; when all have one, their markers — and boxes —
     * go: `1. [x] a` becomes `a`.
     */
    private fun puces(lignes: List<String>): List<Remplacement?> {
        val retirer = lignes.isNotEmpty() && lignes.all { DebutsDeLigne.lire(it).marqueur != null }
        return lignes.map { ligne ->
            val debut = DebutsDeLigne.lire(ligne)
            val ici = debut.conteneur.length
            val marqueur = debut.marqueur
            when {
                marqueur == null -> Remplacement(ici, 0, PUCE)
                retirer -> Remplacement(ici, marqueur.length + (debut.case?.length ?: 0), "")
                else -> null
            }
        }
    }

    /** An ATX heading's marker and the spaces after it: one to six `#`, then a space or the end of the line. */
    private val TITRE = Regex("^(#{1,6})(?:[ \\t]+|$)")
    private const val NIVEAU_MAX = 3
    private const val PUCE = "- "
}

/**
 * D-058: bold `**` and italic `*`.
 *
 * - **A selection**: its text, line by line, its spaces at the ends left out — `** a**` is no emphasis in
 *   CommonMark. Already wrapped (the marks just outside it, or at its very ends) → unwrapped; else wrapped,
 *   the selection kept on the same text, inside the marks.
 * - **The cursor**, by order of precedence:
 *   1. right before the closing marks of a run it is writing in (`**bold|**`) → it goes past them: the
 *      press that ends a bold word in a word processor;
 *   2. touching a word, or the marks around one (`**word**|`) → the word, wrapped or unwrapped;
 *   3. inside an empty pair (`**|**`) → the pair goes: a second press takes back the first;
 *   4. otherwise an empty pair, the cursor inside, to type in.
 *
 * Marks are read as CommonMark counts them: `***a***` is bold AND italic; `_` and `__` are read too, as the
 * user may have typed them, though the bar writes `*`, which also works inside a word (`w*or*d`).
 */
internal object Emphase {

    enum class Sorte(val marque: String) {
        GRAS("**"),
        ITALIQUE("*"),
        ;

        /** Whether runs of [avant] and [apres] marks around a text make this emphasis. */
        fun entoure(avant: Int, apres: Int): Boolean = when (this) {
            GRAS -> avant >= 2 && apres >= 2
            ITALIQUE -> avant % 2 == 1 && apres % 2 == 1
        }
    }

    /** `[debut, fin)` of the text. */
    private data class Morceau(val debut: Int, val fin: Int)

    fun basculer(valeur: TextFieldValue, sorte: Sorte): TextFieldValue {
        val texte = valeur.text
        val debutSel = valeur.selection.min.coerceIn(0, texte.length)
        val finSel = valeur.selection.max.coerceIn(debutSel, texte.length)
        return if (debutSel == finSel) {
            auCurseur(texte, debutSel, sorte)
        } else {
            autourDeLaSelection(texte, debutSel, finSel, sorte) ?: valeur
        }
    }

    private fun autourDeLaSelection(texte: String, debutSel: Int, finSel: Int, sorte: Sorte): TextFieldValue? {
        val morceaux = ParLignes.lignesTouchees(texte, debutSel, finSel).mapNotNull { ligne ->
            val debutDuTexte = ligne.debut + MiseEnForme.debutDuTexte(texte.substring(ligne.debut, ligne.fin))
            rogner(texte, maxOf(debutSel, debutDuTexte), minOf(finSel, ligne.fin))
        }
        if (morceaux.isEmpty()) return null
        val existantes = morceaux.map { marquesAutour(texte, it.debut, it.fin, sorte) }
        val remplacements = if (existantes.all { it != null }) {
            existantes.flatMap { it.orEmpty() }
        } else {
            morceaux.zip(existantes).filter { it.second == null }.flatMap { (morceau, _) -> entourer(morceau, sorte) }
        }
        val selection = TextRange(
            ParLignes.suivre(debutSel, remplacements, avantUnAjout = false),
            ParLignes.suivre(finSel, remplacements, avantUnAjout = true),
        )
        return TextFieldValue(ParLignes.appliquer(texte, remplacements), selection)
    }

    private fun auCurseur(texte: String, position: Int, sorte: Sorte): TextFieldValue {
        val debutDeLigne = DebutsDeLigne.debutDeLaLigne(texte, position)
        val finDeLigne = DebutsDeLigne.finDeLaLigne(texte, position)
        val bas = debutDeLigne + MiseEnForme.debutDuTexte(texte.substring(debutDeLigne, finDeLigne))
        // In the line's marker or `#`: from where its text starts, never inside `- ` or `1.`.
        val ici = position.coerceIn(bas, finDeLigne)

        sortie(texte, ici, bas, finDeLigne, sorte)?.let { return TextFieldValue(texte, TextRange(it)) }
        val mot = motAutour(texte, ici, bas, finDeLigne)
        val remplacements = when {
            mot != null -> marquesAutour(texte, mot.debut, mot.fin, sorte) ?: entourer(mot, sorte)
            else -> marquesAutour(texte, ici, ici, sorte)
        }
        if (remplacements != null) {
            // At the word's start the cursor stays before the marks; at its end, after them: out of the word.
            val curseur = ParLignes.suivre(ici, remplacements, avantUnAjout = mot != null && ici <= mot.debut)
            return TextFieldValue(ParLignes.appliquer(texte, remplacements), TextRange(curseur))
        }
        val nouveau = texte.substring(0, ici) + sorte.marque + sorte.marque + texte.substring(ici)
        return TextFieldValue(nouveau, TextRange(ici + sorte.marque.length))
    }

    /**
     * Where the cursor goes to leave the emphasis it is writing in: past the closing marks right after it,
     * when they close a run opened earlier on the line; `null` otherwise.
     */
    private fun sortie(texte: String, ici: Int, bas: Int, fin: Int, sorte: Sorte): Int? {
        // Right after the text written in the run: not at the line's start, not after a space or a mark.
        if (ici == bas) return null
        val precedent = texte[ici - 1]
        if (precedent.isWhitespace() || precedent in MARQUES) return null
        return MARQUES.firstNotNullOfOrNull { c ->
            val fermeture = suiteApres(texte, ici, fin) { it == c }
            (ici + fermeture).takeIf { fermeture > 0 && ouverteAvant(texte, bas, ici, c, fermeture, sorte) }
        }
    }

    /** Whether `[bas, ici)` holds a run of [c] that [fermeture] closes as [sorte], a text right after it. */
    private fun ouverteAvant(texte: String, bas: Int, ici: Int, c: Char, fermeture: Int, sorte: Sorte): Boolean {
        var i = bas
        while (i < ici) {
            val ouverture = suiteApres(texte, i, ici) { it == c }
            val suivant = i + ouverture
            val ouvreUnTexte = ouverture > 0 && suivant < ici && !texte[suivant].isWhitespace()
            if (ouvreUnTexte && sorte.entoure(ouverture, fermeture)) return true
            i = suivant + 1
        }
        return false
    }

    /**
     * The letters and digits the cursor touches — or that the marks it touches enclose, `**word**|` —
     * within `[bas, haut)`; `null` if none.
     */
    private fun motAutour(texte: String, ici: Int, bas: Int, haut: Int): Morceau? {
        fun lettre(i: Int) = i in bas until haut && texte[i].isLetterOrDigit()
        val marquesAvant = suiteAvant(texte, ici, bas) { it in MARQUES }
        val marquesApres = suiteApres(texte, ici, haut) { it in MARQUES }
        val ancre = when {
            lettre(ici - 1) || lettre(ici) -> ici
            lettre(ici - marquesAvant - 1) -> ici - marquesAvant
            lettre(ici + marquesApres) -> ici + marquesApres
            else -> return null
        }
        var debut = ancre
        while (lettre(debut - 1)) debut--
        var fin = ancre
        while (lettre(fin)) fin++
        return Morceau(debut, fin)
    }

    /**
     * The marks of [sorte] around `[debut, fin)` — just outside it, or at its very ends —, as their removals;
     * `null` if there are none. Also past one layer of the other mark: `**_a_**` is bold around italic.
     */
    private fun marquesAutour(texte: String, debut: Int, fin: Int, sorte: Sorte): List<Remplacement>? {
        for (c in MARQUES) {
            val autre = MARQUES.first { it != c }
            for (couche in listOf(null, autre)) {
                (dehors(texte, debut, fin, c, couche, sorte) ?: dedans(texte, debut, fin, c, couche, sorte))
                    ?.let { return it }
            }
        }
        return null
    }

    private fun dehors(texte: String, debut: Int, fin: Int, c: Char, couche: Char?, sorte: Sorte): List<Remplacement>? {
        val d = debut - (couche?.let { k -> suiteAvant(texte, debut, 0) { it == k } } ?: 0)
        val f = fin + (couche?.let { k -> suiteApres(texte, fin, texte.length) { it == k } } ?: 0)
        val avant = suiteAvant(texte, d, 0) { it == c }
        val apres = suiteApres(texte, f, texte.length) { it == c }
        if (!sorte.entoure(avant, apres)) return null
        val largeur = sorte.marque.length
        return listOf(Remplacement(d - largeur, largeur, ""), Remplacement(f, largeur, ""))
    }

    private fun dedans(texte: String, debut: Int, fin: Int, c: Char, couche: Char?, sorte: Sorte): List<Remplacement>? {
        val d = debut + (couche?.let { k -> suiteApres(texte, debut, fin) { it == k } } ?: 0)
        val f = fin - (couche?.let { k -> suiteAvant(texte, fin, d) { it == k } } ?: 0)
        val avant = suiteApres(texte, d, f) { it == c }
        val apres = suiteAvant(texte, f, d + avant) { it == c }
        // Nothing but marks: no text inside them.
        if (avant + apres >= f - d || !sorte.entoure(avant, apres)) return null
        val largeur = sorte.marque.length
        return listOf(Remplacement(d, largeur, ""), Remplacement(f - largeur, largeur, ""))
    }

    private fun entourer(morceau: Morceau, sorte: Sorte) = listOf(
        Remplacement(morceau.debut, 0, sorte.marque),
        Remplacement(morceau.fin, 0, sorte.marque),
    )

    /** `[debut, fin)` without the spaces at its ends; `null` if nothing else. */
    private fun rogner(texte: String, debut: Int, fin: Int): Morceau? {
        var d = debut
        var f = fin
        while (d < f && texte[d].isWhitespace()) d++
        while (f > d && texte[f - 1].isWhitespace()) f--
        return if (d < f) Morceau(d, f) else null
    }

    /** How many characters right before [position], down to [borne], are [dans]. */
    private inline fun suiteAvant(texte: String, position: Int, borne: Int, dans: (Char) -> Boolean): Int {
        var n = 0
        while (position - n > borne && dans(texte[position - n - 1])) n++
        return n
    }

    /** How many characters from [position], up to [borne], are [dans]. */
    private inline fun suiteApres(texte: String, position: Int, borne: Int, dans: (Char) -> Boolean): Int {
        var n = 0
        while (position + n < borne && dans(texte[position + n])) n++
        return n
    }

    private const val MARQUES = "*_"
}
