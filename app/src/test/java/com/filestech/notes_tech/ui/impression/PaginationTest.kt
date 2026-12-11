package com.filestech.notes_tech.ui.impression

import com.filestech.notes_tech.ui.impression.Pagination.Bloc
import com.filestech.notes_tech.ui.impression.Pagination.Morceau
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/** D-060 (3.7.0): a printed note cut into pages — between lines, never inside one, and always to the end. */
@DisplayName("Printed pages")
class PaginationTest {

    private fun lignes(nombre: Int, hauteur: Float = 10f) = List(nombre) { hauteur }

    @Test
    fun `an empty note is one blank page`() {
        assertThat(Pagination.paginer(emptyList(), 100f)).containsExactly(emptyList<Morceau>())
        assertThat(Pagination.paginer(listOf(Bloc(emptyList())), 100f)).containsExactly(emptyList<Morceau>())
    }

    @Test
    fun `what fits stays on one page, each block below the last with its space`() {
        val pages = Pagination.paginer(listOf(Bloc(lignes(3)), Bloc(lignes(2), espaceAvant = 5f)), 100f)

        assertThat(pages).containsExactly(listOf(Morceau(0, 0, 3, 0f), Morceau(1, 0, 2, 35f)))
    }

    @Test
    fun `a block is cut between two lines, and goes on at the top of the next page`() {
        val pages = Pagination.paginer(listOf(Bloc(lignes(25))), 100f)

        assertThat(pages).containsExactly(
            listOf(Morceau(0, 0, 10, 0f)),
            listOf(Morceau(0, 10, 20, 0f)),
            listOf(Morceau(0, 20, 25, 0f)),
        ).inOrder()
    }

    @Test
    fun `the space before a block is dropped at the top of a page`() {
        val pages = Pagination.paginer(listOf(Bloc(lignes(9)), Bloc(lignes(2), espaceAvant = 8f)), 100f)

        // 90 + 8 + 10 would pass 100: the second block starts the next page, at its very top.
        assertThat(pages).containsExactly(listOf(Morceau(0, 0, 9, 0f)), listOf(Morceau(1, 0, 2, 0f))).inOrder()
    }

    @Test
    fun `a heading is never left alone at the bottom of a page`() {
        val titre = Bloc(lignes(1, 20f), espaceAvant = 8f, avecLeSuivant = true)
        val pages = Pagination.paginer(listOf(Bloc(lignes(7)), titre, Bloc(lignes(3), espaceAvant = 8f)), 100f)

        // 70 + 8 + 20 = 98 would fit — not with the first line of its text under it.
        assertThat(pages).containsExactly(
            listOf(Morceau(0, 0, 7, 0f)),
            listOf(Morceau(1, 0, 1, 0f), Morceau(2, 0, 3, 28f)),
        ).inOrder()
    }

    @Test
    fun `a heading with nothing after it is kept whole only`() {
        val titre = Bloc(lignes(1, 20f), espaceAvant = 8f, avecLeSuivant = true)

        assertThat(Pagination.paginer(listOf(Bloc(lignes(7)), titre), 100f))
            .containsExactly(listOf(Morceau(0, 0, 7, 0f), Morceau(1, 0, 1, 78f)))
    }

    /** A table row is one "line": moved whole to the next page, never cut. */
    @Test
    fun `a line that does not fit goes whole to the next page`() {
        val pages = Pagination.paginer(listOf(Bloc(lignes(8)), Bloc(listOf(30f, 30f))), 100f)

        assertThat(pages).containsExactly(listOf(Morceau(0, 0, 8, 0f)), listOf(Morceau(1, 0, 2, 0f))).inOrder()
    }

    /** The witness that the cutting ends: a row taller than a page takes one page, cut by its bottom. */
    @Test
    fun `a line taller than a page goes alone on its page, and what follows on the next`() {
        val pages = Pagination.paginer(listOf(Bloc(lignes(2)), Bloc(listOf(250f, 10f))), 100f)

        assertThat(pages).containsExactly(
            listOf(Morceau(0, 0, 2, 0f)),
            listOf(Morceau(1, 0, 1, 0f)),
            listOf(Morceau(1, 1, 2, 0f)),
        ).inOrder()
    }
}
