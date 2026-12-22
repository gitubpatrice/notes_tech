package com.filestech.notes_tech.data.sauvegarde

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.DocumentsContract
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.nio.file.Files
import java.time.Clock

/**
 * A document the picker hands back is not always new (3.8.0): the user may tap the file of an earlier
 * backup to replace it, and Nextcloud's provider hands back the file that already has the name. Such a
 * document is never deleted before anything was written to it — an intact backup lost.
 */
class DocumentDejaRempliTest {

    private val resolver = mockk<ContentResolver>()
    private val context = mockk<Context> { every { contentResolver } returns resolver }
    private val document = mockk<Uri>()
    private val sauvegarde = SauvegardeChiffree(context, mockk(), mockk(), Clock.systemUTC())
    private lateinit var enAttente: File

    @BeforeEach
    fun setUp() {
        mockkStatic(DocumentsContract::class)
        every { DocumentsContract.deleteDocument(resolver, document) } returns true
        enAttente = Files.createTempFile("sauvegarde", ".ntbackup").toFile().apply { writeBytes(SAUVEGARDE) }
    }

    @AfterEach
    fun tearDown() {
        unmockkStatic(DocumentsContract::class)
        enAttente.delete()
    }

    /** What the provider says of the document's size: `null` for a column it leaves empty. */
    private fun taille(octets: Long?) {
        val ligne = mockk<Cursor>(relaxUnitFun = true) {
            every { moveToFirst() } returns true
            every { isNull(0) } returns (octets == null)
            every { getLong(0) } returns (octets ?: 0L)
        }
        every { resolver.query(document, any(), any(), any(), any()) } returns ligne
    }

    private fun supprimeUneFois() = verify(exactly = 1) { DocumentsContract.deleteDocument(resolver, document) }

    private fun jamaisSupprime() = verify(exactly = 0) { DocumentsContract.deleteDocument(any(), any()) }

    private fun deposer() = runBlocking {
        sauvegarde.deposer(SauvegardeChiffree.Preparee(enAttente, SauvegardeChiffree.Creation(1, 3, 0)), document)
    }

    @Test
    fun `a document left empty when the process died is deleted`() = runBlocking {
        taille(0)

        sauvegarde.oublier(document)

        supprimeUneFois()
    }

    @Test
    fun `an earlier backup picked to be replaced stays when the process died`() = runBlocking {
        taille(1160)

        sauvegarde.oublier(document)

        jamaisSupprime()
    }

    @Test
    fun `a provider that does not tell the size, or refuses to, keeps its document`() = runBlocking {
        taille(null)
        sauvegarde.oublier(document)
        jamaisSupprime()

        every { resolver.query(document, any(), any(), any(), any()) } returns null
        sauvegarde.oublier(document)
        jamaisSupprime()

        every { resolver.query(document, any(), any(), any(), any()) } throws SecurityException("refus")
        sauvegarde.oublier(document)
        jamaisSupprime()
    }

    @Test
    fun `an earlier backup that would not open stays, and the waiting file goes`() {
        taille(1160)
        every { resolver.openOutputStream(document, "w") } throws FileNotFoundException("refus")

        assertThrows(FileNotFoundException::class.java) { deposer() }

        jamaisSupprime()
        assertThat(enAttente.exists()).isFalse()
    }

    @Test
    fun `a new document that would not open is deleted, as before`() {
        taille(0)
        every { resolver.openOutputStream(document, "w") } throws FileNotFoundException("refus")

        assertThrows(FileNotFoundException::class.java) { deposer() }

        supprimeUneFois()
    }

    @Test
    fun `once written over, a document that does not read back is deleted, as before`() {
        // Opened for writing, what it held is gone or mixed with this backup: the screen says so.
        taille(1160)
        every { resolver.openOutputStream(document, "w") } returns ByteArrayOutputStream()
        every { resolver.openInputStream(document) } returns ByteArrayInputStream(byteArrayOf(1, 2, 3))

        assertThrows(SauvegardeChiffree.RelectureEchoueeException::class.java) { deposer() }

        supprimeUneFois()
    }

    @Test
    fun `a backup that reads back is kept`() {
        taille(0)
        every { resolver.openOutputStream(document, "w") } returns ByteArrayOutputStream()
        every { resolver.openInputStream(document) } returns ByteArrayInputStream(SAUVEGARDE)

        assertThat(deposer()).isEqualTo(SauvegardeChiffree.Creation(1, 3, 0))

        jamaisSupprime()
    }

    private companion object {
        val SAUVEGARDE = ByteArray(1160) { (it * 7).toByte() }
    }
}
