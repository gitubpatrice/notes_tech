package com.filestech.notes_tech.ui.impression

import com.filestech.notes_tech.domain.markdown.PreviewBlock
import com.filestech.notes_tech.domain.markdown.TaskMark
import com.filestech.notes_tech.domain.markdown.TextRun

/**
 * **D-060 (3.7.0): what a printed note is made of** — the blocks of its reading ([PreviewBlock]), laid flat:
 * one element per paragraph, heading, piece of code, table or rule, each knowing what it sits in and what
 * marks its first line. Pure, tested on the JVM (`ElementsImprimesTest`); [PagesImprimees] measures and
 * draws it.
 */
internal sealed interface ElementImprime {

    /** What it sits in, outermost first: each list indents it by one step, each quote draws one bar. */
    val dans: List<Contenant>

    /**
     * Text: a paragraph, a heading, code — or a list item's text, its [marque] before its first line.
     *
     * @property fait the text of a done task, greyed as the reading greys it (D-047) — and what is nested in
     *   it, until an open task sets it back.
     */
    data class Paragraphe(
        val runs: List<TextRun>,
        val sorte: Sorte = Sorte.CORPS,
        val marque: Marque? = null,
        val fait: Boolean = false,
        override val dans: List<Contenant> = emptyList(),
    ) : ElementImprime

    data class Tableau(val tableau: PreviewBlock.Table, override val dans: List<Contenant> = emptyList()) :
        ElementImprime

    data class Trait(override val dans: List<Contenant> = emptyList()) : ElementImprime
}

internal enum class Contenant { LISTE, CITATION }

/** How a text is set: the note's own title first, then the headings of its text, its body, its code. */
internal enum class Sorte { TITRE_DE_LA_NOTE, TITRE_1, TITRE_2, TITRE_3, TITRE_4, CORPS, CODE }

/** What marks a list item's first line. */
internal sealed interface Marque {
    data object Puce : Marque

    data class Numero(val texte: String) : Marque

    /** A task box — after its number in a numbered list, as the reading draws it. */
    data class Case(val faite: Boolean, val numero: String? = null) : Marque
}

internal object ElementsImprimes {

    /** The note [titre] — left out when blank — then the [blocs] of its text, in order. */
    fun de(titre: String, blocs: List<PreviewBlock>): List<ElementImprime> = buildList {
        if (titre.isNotBlank()) add(ElementImprime.Paragraphe(listOf(TextRun(titre.trim())), Sorte.TITRE_DE_LA_NOTE))
        blocs.forEach { ajouter(it, Lieu()) }
    }

    private data class Lieu(val dans: List<Contenant> = emptyList(), val fait: Boolean = false)

    /** [marque] is the list item's, for the first line of its first block. */
    private fun MutableList<ElementImprime>.ajouter(bloc: PreviewBlock, lieu: Lieu, marque: Marque? = null) {
        fun texte(runs: List<TextRun>, sorte: Sorte) =
            add(ElementImprime.Paragraphe(runs, sorte, marque, lieu.fait, lieu.dans))

        // ⚠️ Exhaustive, no `else`: a new kind of block must not compile until it is printed.
        when (bloc) {
            is PreviewBlock.Heading -> texte(bloc.runs, sorteDuTitre(bloc.level))
            is PreviewBlock.Paragraph -> texte(bloc.runs, Sorte.CORPS)
            // Code, raw HTML and a note the reading did not parse: as written, monospaced — as the reading.
            is PreviewBlock.Code -> texte(listOf(TextRun(bloc.text)), Sorte.CODE)
            is PreviewBlock.RawHtml -> texte(listOf(TextRun(bloc.text)), Sorte.CODE)
            is PreviewBlock.AsWritten -> texte(listOf(TextRun(bloc.text)), Sorte.CODE)
            is PreviewBlock.ListBlock -> {
                // A list first in an item (`- - a`): the outer item's mark on a line of its own.
                if (marque != null) texte(emptyList(), Sorte.CORPS)
                bloc.items.indices.forEach { ajouterLElement(bloc, it, lieu) }
            }
            is PreviewBlock.Quote -> {
                val dedans = lieu.copy(dans = lieu.dans + Contenant.CITATION)
                if (bloc.blocks.isEmpty() && marque != null) texte(emptyList(), Sorte.CORPS)
                bloc.blocks.forEachIndexed { index, enfant -> ajouter(enfant, dedans, marque.takeIf { index == 0 }) }
            }
            is PreviewBlock.Table -> {
                if (marque != null) texte(emptyList(), Sorte.CORPS)
                add(ElementImprime.Tableau(bloc, lieu.dans))
            }
            PreviewBlock.Rule -> {
                if (marque != null) texte(emptyList(), Sorte.CORPS)
                add(ElementImprime.Trait(lieu.dans))
            }
        }
    }

    private fun MutableList<ElementImprime>.ajouterLElement(liste: PreviewBlock.ListBlock, index: Int, lieu: Lieu) {
        val element = liste.items[index]
        // `Long`: a list may start at 999 999 999, as the reading counts it.
        val numero = if (liste.ordered) "${liste.start.toLong() + index}." else null
        val tache = element.task
        val marque = when {
            tache != null -> Marque.Case(faite = tache == TaskMark.DONE, numero = numero)
            numero != null -> Marque.Numero(numero)
            else -> Marque.Puce
        }
        val dedans = Lieu(
            dans = lieu.dans + Contenant.LISTE,
            fait = when (tache) {
                TaskMark.DONE -> true
                TaskMark.OPEN -> false
                null -> lieu.fait
            },
        )
        // An empty item — a template's `- [ ] ` — keeps its mark: a box to tick by hand on the paper.
        if (element.blocks.isEmpty()) {
            add(ElementImprime.Paragraphe(emptyList(), Sorte.CORPS, marque, dedans.fait, dedans.dans))
            return
        }
        element.blocks.forEachIndexed { rang, bloc -> ajouter(bloc, dedans, marque.takeIf { rang == 0 }) }
    }

    private fun sorteDuTitre(niveau: Int): Sorte = when (niveau) {
        1 -> Sorte.TITRE_1
        2 -> Sorte.TITRE_2
        3 -> Sorte.TITRE_3
        else -> Sorte.TITRE_4
    }
}
