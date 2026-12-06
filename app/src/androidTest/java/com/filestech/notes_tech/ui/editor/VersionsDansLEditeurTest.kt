package com.filestech.notes_tech.ui.editor

import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.filestech.notes_tech.data.export.NoteExporter
import com.filestech.notes_tech.data.prefs.AppSettings
import com.filestech.notes_tech.data.repository.DureesDeVie
import com.filestech.notes_tech.data.repository.FoldersRepository
import com.filestech.notes_tech.data.repository.LinksRepository
import com.filestech.notes_tech.data.repository.NotesRepository
import com.filestech.notes_tech.data.repository.VersionsDeNotes
import com.filestech.notes_tech.domain.model.Note
import com.filestech.notes_tech.security.clipboard.SensitiveClipboard
import com.filestech.notes_tech.security.vault.FolderVaultService
import com.filestech.notes_tech.ui.navigation.Destination
import com.google.common.truth.Truth.assertThat
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
import javax.inject.Inject

/**
 * D-057 (3.7.0): the versions as the editor makes them — the text a writing session started from, kept when
 * it ends; a restore that keeps the current text first; the list gone with the vault that closes.
 *
 * Through the real editor ViewModel and the real repositories. ⚠️ It writes to the app's real database — its
 * folders and their notes, with a random suffix, deleted in [tearDown].
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class VersionsDansLEditeurTest {

    @get:Rule
    val hilt = HiltAndroidRule(this)

    @Inject
    lateinit var notes: NotesRepository

    @Inject
    lateinit var durees: DureesDeVie

    @Inject
    lateinit var versions: VersionsDeNotes

    @Inject
    lateinit var links: LinksRepository

    @Inject
    lateinit var exporter: NoteExporter

    @Inject
    lateinit var folders: FoldersRepository

    @Inject
    lateinit var vaults: FolderVaultService

    @Inject
    lateinit var settings: AppSettings

    @Inject
    lateinit var clipboard: SensitiveClipboard

    private val suffixe = UUID.randomUUID().toString().take(8)
    private val portee = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val magasin = ViewModelStore()
    private val dossiers = mutableListOf<String>()

    @Before
    fun setUp() {
        hilt.inject()
    }

    @After
    fun tearDown(): Unit = runBlocking {
        withContext(Dispatchers.Main) { magasin.clear() }
        portee.cancel()
        dossiers.forEach { dossier ->
            vaults.lock(dossier)
            notes.listAllAlive().filter { it.folderId == dossier }.forEach { notes.deletePermanently(it.id) }
            folders.delete(dossier)
        }
    }

    @Test
    fun leaving_after_writing_keeps_the_text_the_note_had_before(): Unit = runBlocking {
        val note = noteOrdinaire("milk")
        val editeur = ouvrir(note.id)

        withContext(Dispatchers.Main) {
            editeur.onContentChange(TextFieldValue("milk, eggs"))
            editeur.saveNow()
        }

        val gardees = attendreLesVersions(note, 1)
        assertThat(gardees.single().contenu).isEqualTo("milk")
        assertThat(notes.find(note.id)?.content).isEqualTo("milk, eggs")
    }

    /** Opened and left without a change, a note leaves nothing among its versions. */
    @Test
    fun a_note_only_read_keeps_no_version(): Unit = runBlocking {
        val note = noteOrdinaire("milk")
        val editeur = ouvrir(note.id)

        withContext(Dispatchers.Main) { editeur.saveNow() }
        // The witness: a change, saved after, does leave one — so the first save had its chance to.
        withContext(Dispatchers.Main) {
            editeur.onContentChange(TextFieldValue("milk, eggs"))
            editeur.saveNow()
        }

        assertThat(attendreLesVersions(note, 1).single().contenu).isEqualTo("milk")
    }

    /** "Restoring keeps the current text first" (Patrice, 2026-12-06) — and the version is the note's again. */
    @Test
    fun a_restore_keeps_the_current_text_then_puts_the_version_back(): Unit = runBlocking {
        val note = noteOrdinaire("milk")
        val editeur = ouvrir(note.id)
        withContext(Dispatchers.Main) {
            editeur.onContentChange(TextFieldValue("milk, eggs"))
            editeur.saveNow()
        }
        attendreLesVersions(note, 1)
        withContext(Dispatchers.Main) { editeur.onContentChange(TextFieldValue("milk, eggs, bread")) }

        withContext(Dispatchers.Main) { editeur.versionsDeLaNote.ouvrir() }
        val feuille = withTimeout(ATTENTE_MS) {
            editeur.versionsDeLaNote.feuille.first { it != null && !it.chargement }
        }
        withContext(Dispatchers.Main) { editeur.restaurerLaVersion(requireNotNull(feuille).versions.single()) }

        val issue = withTimeout(ATTENTE_MS) { editeur.action.first { it.versionRestauree } }
        assertThat(issue.erreur).isNull()
        assertThat(editeur.state.value.content.text).isEqualTo("milk")
        assertThat(editeur.versionsDeLaNote.feuille.value).isNull()
        // The text replaced is among the versions — the one saved, and the one being typed.
        assertThat(versions.lister(note).map { it.contenu })
            .containsAtLeast("milk", "milk, eggs", "milk, eggs, bread")
        // Undo takes the restore back.
        withContext(Dispatchers.Main) { editeur.annuler() }
        assertThat(editeur.state.value.content.text).isEqualTo("milk, eggs, bread")
    }

    /** 🔴 A vault note's versions are on screen in clear: the vault that closes takes them off. */
    @Test
    fun a_vault_that_closes_closes_the_versions(): Unit = runBlocking {
        val dossier = folders.create("Vault $suffixe").id.also { dossiers += it }
        vaults.createPassphraseVault(dossier, PHRASE)
        val note = notes.create(folderId = dossier, title = "Bank", content = "PIN 4242")
        val editeur = ouvrir(note.id)
        withContext(Dispatchers.Main) {
            editeur.onContentChange(TextFieldValue("PIN 5353"))
            editeur.saveNow()
        }
        attendreLesVersions(requireNotNull(notes.find(note.id)), 1)
        withContext(Dispatchers.Main) { editeur.versionsDeLaNote.ouvrir() }
        withTimeout(ATTENTE_MS) { editeur.versionsDeLaNote.feuille.first { it != null && !it.chargement } }

        vaults.lockAll()

        withTimeout(ATTENTE_MS) { editeur.state.first { it.lockedVault != null } }
        assertThat(editeur.versionsDeLaNote.feuille.value).isNull()
    }

    private suspend fun noteOrdinaire(content: String): Note {
        val dossier = folders.create("Plain $suffixe").id.also { dossiers += it }
        return notes.create(folderId = dossier, title = "Groceries $suffixe", content = content)
    }

    private suspend fun ouvrir(noteId: String): NoteEditorViewModel {
        val editeur = withContext(Dispatchers.Main) { editeur(noteId) }
        withTimeout(ATTENTE_MS) { editeur.state.first { !it.loading } }
        return editeur
    }

    /** The versions are kept after the save, in the process's scope: read until [nombre] are there. */
    private suspend fun attendreLesVersions(note: Note, nombre: Int): List<VersionsDeNotes.VersionLisible> =
        withTimeout(ATTENTE_MS) {
            var lues = versions.lister(note)
            while (lues.size < nombre) {
                delay(SONDAGE_MS)
                lues = versions.lister(note)
            }
            lues
        }

    /** The editor of [noteId], as the navigation would build it — cleared in [tearDown]. */
    private fun editeur(noteId: String): NoteEditorViewModel {
        val fabrique = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T = NoteEditorViewModel(
                notes = notes,
                links = links,
                exporter = exporter,
                folders = folders,
                durees = durees,
                versions = versions,
                vaults = vaults,
                settings = settings,
                clipboard = clipboard,
                applicationScope = portee,
                savedState = SavedStateHandle(mapOf(Destination.ARG_NOTE_ID to noteId)),
            ) as T
        }
        return ViewModelProvider.create(magasin, fabrique)[NoteEditorViewModel::class]
    }

    private companion object {
        const val PHRASE = "correct horse battery staple"
        const val ATTENTE_MS = 20_000L
        const val SONDAGE_MS = 50L
    }
}
