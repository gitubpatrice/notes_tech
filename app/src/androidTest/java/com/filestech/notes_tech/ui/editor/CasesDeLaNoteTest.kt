package com.filestech.notes_tech.ui.editor

import androidx.compose.ui.text.TextRange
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
import com.filestech.notes_tech.domain.model.DureeDeVie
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
 * The checklists of 3.5.0 through the real editor ViewModel, the real repositories and a passphrase vault
 * sealed for real: a box ticked from the reading (D-047), the menu's checklist (D-048), Enter continuing
 * a list (D-049) — each written into the note and SAVED, a vault note's encrypted like a keystroke. Since
 * 3.7.0, the other gestures that write a note from the editor: the formatting bar (D-058) and "Duplicate"
 * (D-059).
 *
 * The rules themselves are tested on the JVM (`TaskBoxesTest`, `ListesDeMarkdownTest`); this class checks
 * that the ViewModel applies them and that what it writes reaches the database.
 *
 * ⚠️ It writes to the app's real database — one folder per test and its notes, with a random suffix,
 * deleted in [tearDown] — as `FermetureDuCoffreTest` does.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class CasesDeLaNoteTest {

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
    fun a_box_ticked_in_the_reading_is_written_and_saved(): Unit = runBlocking {
        val note = noteOrdinaire(LISTE)
        val editeur = ouvrir(note)

        withContext(Dispatchers.Main) {
            editeur.basculerCase(2)
            editeur.saveNow()
        }

        assertThat(editeur.state.value.content.text).isEqualTo("- [x] Lait\n- [x] Pain")
        attendreLeContenu(note, "- [x] Lait\n- [x] Pain")
    }

    /** A vault note is saved sealed, as when it is typed in: read back through a new editor, ticked. */
    @Test
    fun a_box_ticked_in_a_vault_note_is_saved_encrypted(): Unit = runBlocking {
        val note = noteDeCoffre(LISTE)
        val editeur = ouvrir(note)
        val avant = notes.find(note)!!.updatedAt

        withContext(Dispatchers.Main) {
            editeur.basculerCase(13)
            editeur.saveNow()
        }

        withTimeout(ATTENTE_MS) { while (notes.find(note)!!.updatedAt == avant) delay(SONDE_MS) }
        assertThat(notes.find(note)!!.isLocked).isTrue()
        assertThat(texteRelu(note)).isEqualTo("- [ ] Lait\n- [ ] Pain")
    }

    /** The guard: an offset that no longer points at a box writes nothing. */
    @Test
    fun a_stale_offset_writes_nothing(): Unit = runBlocking {
        val note = noteOrdinaire(LISTE)
        val editeur = ouvrir(note)

        withContext(Dispatchers.Main) {
            editeur.basculerCase(0)
            editeur.basculerCase(40)
        }

        assertThat(editeur.state.value.content.text).isEqualTo(LISTE)
    }

    @Test
    fun the_checklist_entry_and_Enter_write_into_the_note(): Unit = runBlocking {
        val note = noteOrdinaire("Lait")
        val editeur = ouvrir(note)

        withContext(Dispatchers.Main) {
            editeur.onContentChange(TextFieldValue("Lait", TextRange(4)))
            editeur.mettreEnForme(GesteDeMiseEnForme.CASE)
        }
        assertThat(editeur.state.value.content.text).isEqualTo("- [ ] Lait")
        assertThat(editeur.state.value.content.selection).isEqualTo(TextRange(10))

        // Enter at the end, as the field sends it: one line break typed at the cursor.
        withContext(Dispatchers.Main) {
            editeur.onContentChange(TextFieldValue("- [ ] Lait\n", TextRange(11)))
            editeur.saveNow()
        }
        assertThat(editeur.state.value.content.text).isEqualTo("- [ ] Lait\n- [ ] ")
        assertThat(editeur.state.value.content.selection).isEqualTo(TextRange(17))
        attendreLeContenu(note, "- [ ] Lait\n- [ ] ")
    }

    /** D-058 (3.7.0): a formatting button writes into the note, is saved, and one Undo takes it back alone. */
    @Test
    fun a_formatting_button_writes_into_the_note_and_is_undone_alone(): Unit = runBlocking {
        val note = noteOrdinaire("Lait")
        val editeur = ouvrir(note)

        withContext(Dispatchers.Main) {
            editeur.onContentChange(TextFieldValue("Lait", TextRange(4)))
            editeur.mettreEnForme(GesteDeMiseEnForme.GRAS)
            editeur.saveNow()
        }
        assertThat(editeur.state.value.content.text).isEqualTo("**Lait**")
        attendreLeContenu(note, "**Lait**")

        withContext(Dispatchers.Main) { editeur.annuler() }
        assertThat(editeur.state.value.content.text).isEqualTo("Lait")
    }

    /**
     * D-059 (3.7.0): "Duplicate" copies the text ON SCREEN — not saved yet — into the same folder, under the
     * title it is given, and asks the screen to open the copy.
     */
    @Test
    fun duplicate_copies_the_text_on_screen_and_opens_the_copy(): Unit = runBlocking {
        val note = noteOrdinaire("Lait")
        val editeur = ouvrir(note)

        withContext(Dispatchers.Main) {
            editeur.onContentChange(TextFieldValue("Lait\nPain", TextRange(9)))
            editeur.copieDeLaNote.dupliquer { "$it (copy)" }
        }
        val copie = withTimeout(ATTENTE_MS) { editeur.action.first { it.aOuvrir != null } }.aOuvrir!!

        val lue = notes.find(copie)!!
        assertThat(copie).isNotEqualTo(note)
        assertThat(lue.title).isEqualTo("Courses $suffixe (copy)")
        assertThat(lue.content).isEqualTo("Lait\nPain")
        assertThat(lue.folderId).isEqualTo(notes.find(note)!!.folderId)
    }

    /** In a vault, the copy is sealed as it is written — and reads back as the original. */
    @Test
    fun a_vault_note_s_copy_is_sealed(): Unit = runBlocking {
        val note = noteDeCoffre(LISTE)
        val editeur = ouvrir(note)

        withContext(Dispatchers.Main) { editeur.copieDeLaNote.dupliquer { "$it (copy)" } }
        val copie = withTimeout(ATTENTE_MS) { editeur.action.first { it.aOuvrir != null } }.aOuvrir!!

        assertThat(notes.find(copie)!!.isLocked).isTrue()
        assertThat(texteRelu(copie)).isEqualTo(LISTE)
    }

    /** A note with a lifetime is never copied: the second lock, behind the menu that hides the entry. */
    @Test
    fun a_note_with_a_lifetime_is_not_copied(): Unit = runBlocking {
        val note = noteOrdinaire("Lait")
        val editeur = ouvrir(note)
        withContext(Dispatchers.Main) { editeur.setLifetime(DureeDeVie.UN_JOUR) }
        // Its outcome is posted after the state: once it is there, the note on screen carries its lifetime.
        withTimeout(ATTENTE_MS) { editeur.action.first { it.dureeDeVie != null } }
        assertThat(editeur.state.value.note?.expiresAt).isNotNull()
        val dossier = notes.find(note)!!.folderId
        val avant = notes.listAllAlive().count { it.folderId == dossier }

        withContext(Dispatchers.Main) { editeur.copieDeLaNote.dupliquer { "$it (copy)" } }

        // Refused before anything is launched: nothing to wait for.
        assertThat(editeur.action.value.aOuvrir).isNull()
        assertThat(editeur.action.value.enCours).isFalse()
        assertThat(notes.listAllAlive().count { it.folderId == dossier }).isEqualTo(avant)
    }

    /**
     * D-061 (3.7.0): tags changed, then the editor closed at once — its closing save, whose snapshot was taken
     * before the tags were written, queued behind them on the lock. 🔴 It writes the text, and must not write
     * the old tags back: `enregistrer` reads them from the state inside the lock. With `courant`'s, this fails.
     */
    @Test
    fun tags_changed_just_before_closing_are_kept_by_the_closing_save(): Unit = runBlocking {
        val note = noteOrdinaire("Lait")
        val editeur = ouvrir(note)

        withContext(Dispatchers.Main) {
            editeur.onContentChange(TextFieldValue("Lait\nPain", TextRange(9)))
            editeur.etiquettesDeLaNote.changer(listOf("courses-$suffixe"))
            editeur.saveNow()
        }
        attendreLeContenu(note, "Lait\nPain")

        assertThat(notes.find(note)!!.tags).containsExactly("courses-$suffixe")
        assertThat(editeur.state.value.note?.tags).containsExactly("courses-$suffixe")
    }

    /** A vault note's tags are never written: they would stay in clear, outside the vault's envelope. */
    @Test
    fun a_vault_note_gets_no_tags(): Unit = runBlocking {
        val note = noteDeCoffre(LISTE)
        val editeur = ouvrir(note)

        withContext(Dispatchers.Main) { editeur.etiquettesDeLaNote.changer(listOf("medical")) }

        // Refused before anything is launched: nothing to wait for.
        assertThat(editeur.action.value.enCours).isFalse()
        assertThat(notes.find(note)!!.tags).isEmpty()
    }

    /** The suggestions: the tags other notes show — never those a sealed note carries, which its card hides. */
    @Test
    fun the_suggestions_hold_the_tags_lists_show_and_not_a_sealed_note_s(): Unit = runBlocking {
        val dossier = folders.create("Plain $suffixe").id.also { dossiers += it }
        notes.create(folderId = dossier, title = "A", content = "a", tags = listOf("visible-$suffixe"))
        val coffre = folders.create("Vault $suffixe").id.also { dossiers += it }
        vaults.createPassphraseVault(coffre, PHRASE)
        val scellee = notes.create(folderId = coffre, title = "B", content = "b", tags = listOf("hidden-$suffixe"))
        assertThat(notes.find(scellee.id)!!.isLocked).isTrue()
        val editeur = ouvrir(noteOrdinaire("Lait"))

        val enUsage = editeur.etiquettesDeLaNote.enUsage()

        assertThat(enUsage).contains("visible-$suffixe")
        assertThat(enUsage).doesNotContain("hidden-$suffixe")
    }

    private suspend fun noteOrdinaire(contenu: String): String {
        val dossier = folders.create("Plain $suffixe").id.also { dossiers += it }
        return notes.create(folderId = dossier, title = "Courses $suffixe", content = contenu).id
    }

    /** A note sealed in a passphrase vault created and left open for the test. */
    private suspend fun noteDeCoffre(contenu: String): String {
        val dossier = folders.create("Vault $suffixe").id.also { dossiers += it }
        vaults.createPassphraseVault(dossier, PHRASE)
        val note = notes.create(folderId = dossier, title = "Courses $suffixe", content = contenu)
        assertThat(notes.find(note.id)!!.isLocked).isTrue()
        return note.id
    }

    private suspend fun ouvrir(note: String): NoteEditorViewModel {
        val editeur = withContext(Dispatchers.Main) { editeur(note) }
        withTimeout(ATTENTE_MS) { editeur.state.first { !it.loading } }
        return editeur
    }

    /** The note's text as a NEW editor reads it — decrypted, for a vault note whose vault is open. */
    private suspend fun texteRelu(note: String): String {
        val autre = withContext(Dispatchers.Main) {
            ViewModelProvider.create(ViewModelStore(), fabrique(note))[NoteEditorViewModel::class]
        }
        return withTimeout(ATTENTE_MS) { autre.state.first { !it.loading } }.content.text
    }

    private suspend fun attendreLeContenu(note: String, attendu: String) = withTimeout(ATTENTE_MS) {
        while (notes.find(note)?.content != attendu) delay(SONDE_MS)
    }

    /** The editor of [noteId], as the navigation would build it — cleared in [tearDown]. */
    private fun editeur(noteId: String): NoteEditorViewModel =
        ViewModelProvider.create(magasin, fabrique(noteId))[NoteEditorViewModel::class]

    private fun fabrique(noteId: String) = object : ViewModelProvider.Factory {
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

    private companion object {
        const val LISTE = "- [ ] Lait\n- [x] Pain"
        const val PHRASE = "correct horse battery staple"
        const val ATTENTE_MS = 20_000L
        const val SONDE_MS = 50L
    }
}
