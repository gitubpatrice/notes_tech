package com.filestech.notes_tech.ui.impression

/**
 * **D-060 (3.7.0): a printed note cut into pages**, line by line. Pure, tested on the JVM (`PaginationTest`):
 * [PagesImprimees] gives each element's line heights, and draws the pieces this returns.
 *
 * - A block is cut between two of its lines, never inside one. A table gives one "line" per row, so that a
 *   row is never cut.
 * - The space before a block is dropped at the top of a page: it separates blocks, not a page from its top.
 * - A heading is kept with the first line of what follows it ([Bloc.avecLeSuivant]): never alone at the
 *   bottom of a page.
 * - A line taller than a page — a huge table row — goes alone at the top of a page, cut by its bottom:
 *   every page takes at least one line, so the cutting always ends.
 * - Always one page at least: an empty note prints a blank page, as an empty document.
 */
internal object Pagination {

    /** A block to place: the heights of its lines, top to bottom, and the space above it. */
    data class Bloc(val lignes: List<Float>, val espaceAvant: Float = 0f, val avecLeSuivant: Boolean = false)

    /** Lines [de] until [jusqua] (excluded) of block [bloc], placed at [y] from the top of its page's text. */
    data class Morceau(val bloc: Int, val de: Int, val jusqua: Int, val y: Float)

    /** The pieces of each page, in order; [hauteur] is the height a page gives the text. */
    fun paginer(blocs: List<Bloc>, hauteur: Float): List<List<Morceau>> {
        require(hauteur > 0f) { "page de hauteur $hauteur" }
        val pages = mutableListOf(mutableListOf<Morceau>())
        var y = 0f
        fun pageVide() = pages.last().isEmpty()
        fun nouvellePage() {
            pages += mutableListOf<Morceau>()
            y = 0f
        }
        blocs.forEachIndexed { index, bloc ->
            if (bloc.lignes.isEmpty()) return@forEachIndexed
            if (!pageVide() && y + bloc.espaceAvant + hauteurGardee(blocs, index) > hauteur) nouvellePage()
            if (!pageVide()) y += bloc.espaceAvant
            var de = 0
            while (de < bloc.lignes.size) {
                val tiennent = lignesQuiTiennent(bloc.lignes, de, hauteur - y)
                if (tiennent == de && !pageVide()) {
                    nouvellePage()
                    continue
                }
                // None fits on an empty page: a line taller than a page, alone, cut by the page's bottom.
                val jusqua = maxOf(tiennent, de + 1)
                pages.last() += Morceau(index, de, jusqua, y)
                y = minOf(y + bloc.lignes.subList(de, jusqua).sum(), hauteur)
                de = jusqua
                if (de < bloc.lignes.size) nouvellePage()
            }
        }
        return pages
    }

    /** The end (excluded) of the lines from [de] that fit in [place]: [de] itself when not even one does. */
    private fun lignesQuiTiennent(lignes: List<Float>, de: Int, place: Float): Int {
        var jusqua = de
        var prise = 0f
        while (jusqua < lignes.size && prise + lignes[jusqua] <= place) {
            prise += lignes[jusqua]
            jusqua++
        }
        return jusqua
    }

    /**
     * What must fit at the bottom of a page for block [index] to start there: its first line — or, for a
     * heading, all of it and the first line of what follows.
     */
    private fun hauteurGardee(blocs: List<Bloc>, index: Int): Float {
        val bloc = blocs[index]
        if (!bloc.avecLeSuivant) return bloc.lignes.first()
        val suivant = blocs.subList(index + 1, blocs.size).firstOrNull { it.lignes.isNotEmpty() }
            ?: return bloc.lignes.sum()
        return bloc.lignes.sum() + suivant.espaceAvant + suivant.lignes.first()
    }
}
