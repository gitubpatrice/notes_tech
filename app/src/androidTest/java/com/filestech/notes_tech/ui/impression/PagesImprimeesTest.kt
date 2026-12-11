package com.filestech.notes_tech.ui.impression

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.print.PrintAttributes
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.filestech.notes_tech.domain.markdown.MarkdownPreviewReader
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

/**
 * D-060 (3.7.0): a note printed for real — measured, drawn into a PDF, and that PDF read back by Android's
 * own [PdfRenderer]: a valid file, as many pages as announced to the print screen, ink on them. The cutting
 * itself is tested on the JVM (`PaginationTest`), the elements too (`ElementsImprimesTest`).
 */
@RunWith(AndroidJUnit4::class)
class PagesImprimeesTest {

    private val contexte = InstrumentationRegistry.getInstrumentation().targetContext
    private val fichiers = mutableListOf<File>()

    @After
    fun tearDown() {
        fichiers.forEach { it.delete() }
    }

    @Test
    fun a_short_note_is_one_page_with_ink_on_it() {
        val pages = pages("Courses", "- [ ] Lait\n- [x] Pain\n\n**fin**")
        val fichier = pdf(pages)

        assertThat(pages.nombre).isEqualTo(1)
        assertThat(fichier.readBytes().copyOf(5).toString(Charsets.US_ASCII)).isEqualTo("%PDF-")
        lire(fichier) { rendu ->
            assertThat(rendu.pageCount).isEqualTo(1)
            assertThat(pointsSombres(rendu, 0)).isGreaterThan(0)
        }
    }

    @Test
    fun a_long_note_runs_over_as_many_pages_as_it_announced() {
        val contenu = (1..300).joinToString("\n\n") { "Paragraphe $it, du texte pour remplir les pages." }
        val pages = pages("Longue", contenu)

        assertThat(pages.nombre).isGreaterThan(3)
        lire(pdf(pages)) { rendu ->
            assertThat(rendu.pageCount).isEqualTo(pages.nombre)
            assertThat(pointsSombres(rendu, pages.nombre - 1)).isGreaterThan(0)
        }
    }

    /** One blank page — the page number aside: a PDF of no page is no document. */
    @Test
    fun an_empty_note_is_one_page() {
        val pages = pages("", "")

        assertThat(pages.nombre).isEqualTo(1)
        lire(pdf(pages)) { assertThat(it.pageCount).isEqualTo(1) }
    }

    @Test
    fun every_kind_of_block_is_drawn() {
        val contenu = listOf(
            "# Titre",
            "> une citation",
            "```\nval code = 1\n```",
            "| a | b |\n|:-:|--:|\n| 1 | 2 |",
            "---",
            "1. [x] fait\n   - dedans\n2. [ ] à faire",
            "![une image](x.png) [[Une note]] ~~barré~~ <b>html</b>",
        ).joinToString("\n\n")

        lire(pdf(pages("Tout", contenu))) { rendu ->
            assertThat(rendu.pageCount).isAtLeast(1)
            assertThat(pointsSombres(rendu, 0)).isGreaterThan(0)
        }
    }

    /** The print screen's other papers: turned, and so small that the margins must give way. */
    @Test
    fun a_turned_page_and_a_tiny_one_still_print() {
        val paysage = attributs(PrintAttributes.MediaSize.ISO_A4.asLandscape())
        val minuscule = attributs(PrintAttributes.MediaSize("minuscule", "minuscule", 1500, 1500))
        val texte = "- [ ] " + "mot ".repeat(200)

        val elements = ElementsImprimes.de("Titre", MarkdownPreviewReader.read(texte))
        listOf(paysage, minuscule).forEach { papier ->
            val pages = PagesImprimees(contexte, papier, elements)
            lire(pdf(pages)) { assertThat(it.pageCount).isEqualTo(pages.nombre) }
        }
    }

    private fun attributs(papier: PrintAttributes.MediaSize = PrintAttributes.MediaSize.ISO_A4) =
        PrintAttributes.Builder()
            .setMediaSize(papier)
            .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

    private fun pages(titre: String, contenu: String) =
        PagesImprimees(contexte, attributs(), ElementsImprimes.de(titre, MarkdownPreviewReader.read(contenu)))

    private fun pdf(pages: PagesImprimees): File {
        val fichier = File(contexte.cacheDir, "impression-${UUID.randomUUID()}.pdf").also { fichiers += it }
        fichier.outputStream().use { pages.ecrire(it) }
        return fichier
    }

    private fun lire(fichier: File, bloc: (PdfRenderer) -> Unit) {
        PdfRenderer(ParcelFileDescriptor.open(fichier, ParcelFileDescriptor.MODE_READ_ONLY)).use(bloc)
    }

    /** How many points of page [numero] are dark, drawn at the PDF's own size on white. */
    private fun pointsSombres(rendu: PdfRenderer, numero: Int): Int = rendu.openPage(numero).use { page ->
        val image = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
        image.eraseColor(Color.WHITE)
        page.render(image, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
        val points = IntArray(image.width * image.height)
        image.getPixels(points, 0, image.width, 0, 0, image.width, image.height)
        image.recycle()
        points.count { Color.red(it) < 128 }
    }
}
