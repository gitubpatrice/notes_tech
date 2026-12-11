package com.filestech.notes_tech.ui.impression

import com.filestech.notes_tech.domain.markdown.MarkdownPreviewReader
import com.filestech.notes_tech.domain.markdown.PreviewBlock
import com.filestech.notes_tech.domain.markdown.RunStyle
import com.filestech.notes_tech.domain.markdown.TextRun
import com.filestech.notes_tech.ui.impression.Contenant.CITATION
import com.filestech.notes_tech.ui.impression.Contenant.LISTE
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * D-060 (3.7.0): a note as it is printed — the blocks of its reading laid flat, each with what it sits in
 * and what marks its first line. Read through the reading's own parser, so that what is printed is what
 * the screen shows.
 */
@DisplayName("Printed elements")
class ElementsImprimesTest {

    private fun elements(source: String, titre: String = "") =
        ElementsImprimes.de(titre, MarkdownPreviewReader.read(source))

    private fun texte(element: ElementImprime): String =
        (element as ElementImprime.Paragraphe).runs.joinToString("") { it.text }

    @Test
    fun `the note's title comes first, and a blank title is left out`() {
        val avecTitre = elements("Corps", titre = "  Courses  ")

        assertThat(avecTitre.map { (it as ElementImprime.Paragraphe).sorte })
            .containsExactly(Sorte.TITRE_DE_LA_NOTE, Sorte.CORPS).inOrder()
        assertThat(texte(avecTitre.first())).isEqualTo("Courses")
        assertThat(elements("Corps", titre = "  ")).hasSize(1)
    }

    @Test
    fun `headings keep their level, from four down set alike`() {
        val sortes = elements("# a\n\n## b\n\n### c\n\n#### d\n\n###### e")
            .map { (it as ElementImprime.Paragraphe).sorte }

        assertThat(sortes).containsExactly(Sorte.TITRE_1, Sorte.TITRE_2, Sorte.TITRE_3, Sorte.TITRE_4, Sorte.TITRE_4)
            .inOrder()
    }

    @Test
    fun `a paragraph keeps its styles`() {
        val runs = (elements("un **gras** `code`").single() as ElementImprime.Paragraphe).runs

        assertThat(runs).contains(TextRun("gras", setOf(RunStyle.BOLD)))
        assertThat(runs).contains(TextRun("code", setOf(RunStyle.CODE)))
    }

    @Test
    fun `a list item is marked on its first line, a nested one sits one list deeper`() {
        val liste = elements("- a\n  - b\n- c")

        assertThat(liste).containsExactly(
            ElementImprime.Paragraphe(listOf(TextRun("a")), marque = Marque.Puce, dans = listOf(LISTE)),
            ElementImprime.Paragraphe(listOf(TextRun("b")), marque = Marque.Puce, dans = listOf(LISTE, LISTE)),
            ElementImprime.Paragraphe(listOf(TextRun("c")), marque = Marque.Puce, dans = listOf(LISTE)),
        ).inOrder()
    }

    /** From its first number — the others are not read, as CommonMark has it —, up to its nine digits. */
    @Test
    fun `a numbered list counts from its start, however high`() {
        val marques = elements("7. a\n7. b").map { (it as ElementImprime.Paragraphe).marque }
        val loin = elements("999999999. a\n1. b").map { (it as ElementImprime.Paragraphe).marque }

        assertThat(marques).containsExactly(Marque.Numero("7."), Marque.Numero("8.")).inOrder()
        assertThat(loin).containsExactly(Marque.Numero("999999999."), Marque.Numero("1000000000.")).inOrder()
    }

    @Test
    fun `a task has its box, after its number in a numbered list`() {
        val marques = elements("- [ ] a\n- [x] b\n\n1. [x] c").map { (it as ElementImprime.Paragraphe).marque }

        assertThat(marques).containsExactly(
            Marque.Case(faite = false),
            Marque.Case(faite = true),
            Marque.Case(faite = true, numero = "1."),
        ).inOrder()
    }

    /** As the reading greys it (D-047): a done task and what is nested in it, until an open task. */
    @Test
    fun `a done task is greyed with what it holds, an open task under it is not`() {
        val faits = elements("- [x] a\n  - b\n  - [ ] c").map { (it as ElementImprime.Paragraphe).fait }

        assertThat(faits).containsExactly(true, true, false).inOrder()
    }

    /** A template's `- [ ] `: a box to tick by hand on the paper. */
    @Test
    fun `an empty item keeps its mark`() {
        val vide = elements("## Tâches\n\n- [ ] ").last() as ElementImprime.Paragraphe

        assertThat(vide.runs).isEmpty()
        assertThat(vide.marque).isEqualTo(Marque.Case(faite = false))
        assertThat(vide.dans).containsExactly(LISTE)
    }

    @Test
    fun `a quote in a list item sits in both, in that order, and takes the item's mark`() {
        val cite = elements("- > dit").single() as ElementImprime.Paragraphe

        assertThat(cite.dans).containsExactly(LISTE, CITATION).inOrder()
        assertThat(cite.marque).isEqualTo(Marque.Puce)
    }

    @Test
    fun `code, raw HTML and an unparsed note are printed as written, monospaced`() {
        val code = elements("```\nval a = 1\n```").single() as ElementImprime.Paragraphe
        val telQuel = ElementsImprimes.de("", listOf(PreviewBlock.AsWritten("tel quel"))).single()

        assertThat(code.sorte).isEqualTo(Sorte.CODE)
        assertThat(texte(code)).isEqualTo("val a = 1")
        assertThat((telQuel as ElementImprime.Paragraphe).sorte).isEqualTo(Sorte.CODE)
        assertThat(texte(telQuel)).isEqualTo("tel quel")
    }

    @Test
    fun `a table and a rule are their own elements`() {
        val elements = elements("| a | b |\n|---|---|\n| 1 | 2 |\n\n---\n\nfin")

        assertThat(elements[0]).isInstanceOf(ElementImprime.Tableau::class.java)
        assertThat(elements[1]).isEqualTo(ElementImprime.Trait())
        assertThat(texte(elements[2])).isEqualTo("fin")
    }

    /** A list, a table or a rule first in an item: the item's mark on a line of its own, nothing lost. */
    @Test
    fun `a list first in an item gives the outer mark its own line`() {
        val elements = elements("1. - a")

        assertThat(elements).containsExactly(
            ElementImprime.Paragraphe(emptyList(), marque = Marque.Numero("1."), dans = listOf(LISTE)),
            ElementImprime.Paragraphe(listOf(TextRun("a")), marque = Marque.Puce, dans = listOf(LISTE, LISTE)),
        ).inOrder()
    }
}
