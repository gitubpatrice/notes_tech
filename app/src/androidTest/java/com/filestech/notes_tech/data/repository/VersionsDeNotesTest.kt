package com.filestech.notes_tech.data.repository

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.filestech.notes_tech.data.local.DatabaseProvider
import com.filestech.notes_tech.data.local.entity.NoteVersionEntity
import com.filestech.notes_tech.domain.model.DureeDeVie
import com.filestech.notes_tech.domain.model.Note
import com.filestech.notes_tech.security.vault.FolderVaultService
import com.filestech.notes_tech.security.vault.VaultSessionClosedException
import com.google.common.truth.Truth.assertThat
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/**
 * D-057 (3.7.0): the earlier versions of a note, on the app's real base — in clear or sealed, the last 20,
 * none for a note with a lifetime, and none across a vault's border.
 *
 * ⚠️ It writes to the app's real database — its folders and their notes, with a random suffix, deleted in
 * [tearDown]; the versions go with their notes (foreign key, `ON DELETE CASCADE`).
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class VersionsDeNotesTest {

    @get:Rule
    val hilt = HiltAndroidRule(this)

    @Inject
    lateinit var notes: NotesRepository

    @Inject
    lateinit var folders: FoldersRepository

    @Inject
    lateinit var vaults: FolderVaultService

    @Inject
    lateinit var versions: VersionsDeNotes

    @Inject
    lateinit var durees: DureesDeVie

    @Inject
    lateinit var databases: DatabaseProvider

    private val suffixe = UUID.randomUUID().toString().take(8)
    private val dossiers = mutableListOf<String>()

    @Before
    fun setUp() {
        hilt.inject()
    }

    @After
    fun tearDown(): Unit = runBlocking {
        dossiers.forEach { dossier ->
            vaults.lock(dossier)
            notes.listAllAlive().filter { it.folderId == dossier }.forEach { notes.deletePermanently(it.id) }
            folders.delete(dossier)
        }
    }

    @Test
    fun a_plain_note_s_versions_are_kept_in_clear_the_most_recent_first(): Unit = runBlocking {
        val note = noteOrdinaire("milk")

        assertThat(versions.enregistrer(note, "Groceries", "milk", instant(1))).isTrue()
        assertThat(versions.enregistrer(note, "Groceries", "milk, eggs", instant(2))).isTrue()

        assertThat(versions.lister(note).map { it.contenu }).containsExactly("milk, eggs", "milk").inOrder()
        val lignes = lignes(note.id)
        assertThat(lignes.map { it.encryptedContent }).containsExactly(null, null)
    }

    @Test
    fun only_the_last_twenty_are_kept(): Unit = runBlocking {
        val note = noteOrdinaire("v")

        (1..VersionsDeNotes.MAXIMUM + 2).forEach { n -> versions.enregistrer(note, "", "v$n", instant(n.toLong())) }

        val gardees = versions.lister(note)
        assertThat(gardees).hasSize(VersionsDeNotes.MAXIMUM)
        // The two oldest went: the last kept is the third.
        assertThat(gardees.last().contenu).isEqualTo("v3")
        assertThat(gardees.first().contenu).isEqualTo("v${VersionsDeNotes.MAXIMUM + 2}")
    }

    /** 🔴 A vault note's versions are its plaintext: sealed at rest, and readable only while its vault is open. */
    @Test
    fun a_vault_note_s_versions_are_sealed_and_read_only_while_the_vault_is_open(): Unit = runBlocking {
        val note = noteDeCoffre()
        val secret = "PIN 4242 $suffixe"

        assertThat(versions.enregistrer(note, "Bank", secret, instant(1))).isTrue()

        val ligne = lignes(note.id).single()
        assertThat(ligne.title).isEmpty()
        assertThat(ligne.content).isEmpty()
        assertThat(String(requireNotNull(ligne.encryptedContent), Charsets.ISO_8859_1)).doesNotContain("4242")
        assertThat(versions.lister(note).single().contenu).isEqualTo(secret)

        vaults.lock(note.folderId)
        val echec = runCatching { versions.lister(note) }.exceptionOrNull()
        assertThat(echec).isInstanceOf(VaultSessionClosedException::class.java)
    }

    /** What is to vanish keeps no copy (D-043): none recorded, and a lifetime set erases those there were. */
    @Test
    fun a_note_with_a_lifetime_keeps_no_version(): Unit = runBlocking {
        val note = noteOrdinaire("milk")
        versions.enregistrer(note, "Groceries", "milk", instant(1))

        assertThat(durees.poser(note.id, DureeDeVie.UN_JOUR)).isTrue()

        assertThat(lignes(note.id)).isEmpty()
        val avecDuree = requireNotNull(notes.find(note.id))
        assertThat(versions.enregistrer(avecDuree, "Groceries", "milk", instant(2))).isFalse()
        // Nor with the note read before the lifetime was set: the repository reads it again.
        assertThat(versions.enregistrer(note, "Groceries", "milk", instant(3))).isFalse()
        assertThat(lignes(note.id)).isEmpty()
    }

    /** In clear, its versions would stay in clear in a vault: they do not follow the note in. */
    @Test
    fun a_note_moved_into_a_vault_leaves_its_versions_behind(): Unit = runBlocking {
        val note = noteOrdinaire("milk")
        versions.enregistrer(note, "Groceries", "milk", instant(1))
        val coffre = coffreOuvert()

        assertThat(notes.moveToFolder(note.id, coffre)).isTrue()

        assertThat(lignes(note.id)).isEmpty()
    }

    /** Moved between two ordinary folders, it keeps them; recorded for its old folder, it gets none. */
    @Test
    fun a_move_between_ordinary_folders_keeps_the_versions(): Unit = runBlocking {
        val note = noteOrdinaire("milk")
        versions.enregistrer(note, "Groceries", "milk", instant(1))
        val autre = folders.create("Other $suffixe").id.also { dossiers += it }

        assertThat(notes.moveToFolder(note.id, autre)).isTrue()

        assertThat(lignes(note.id)).hasSize(1)
        assertThat(versions.enregistrer(note, "Groceries", "milk, eggs", instant(2))).isFalse()
    }

    /** At equal instants, the last recorded are kept (data-room audit, 2026-12-06, B1). */
    @Test
    fun at_equal_instants_the_last_recorded_are_kept(): Unit = runBlocking {
        val note = noteOrdinaire("v")

        (1..VersionsDeNotes.MAXIMUM + 2).forEach { n -> versions.enregistrer(note, "", "v$n", instant(1)) }

        val gardees = versions.lister(note).map { it.contenu }
        assertThat(gardees).hasSize(VersionsDeNotes.MAXIMUM)
        assertThat(gardees.first()).isEqualTo("v${VersionsDeNotes.MAXIMUM + 2}")
        assertThat(gardees.last()).isEqualTo("v3")
    }

    /**
     * 3-axis audit, 2026-12-06, H1: a blob that is another version's does not open under this one's
     * associated data. It is left out — the list is not lost for it.
     */
    @Test
    fun a_version_whose_blob_does_not_open_is_left_out(): Unit = runBlocking {
        val note = noteDeCoffre()
        versions.enregistrer(note, "Bank", "first", instant(1))
        versions.enregistrer(note, "Bank", "second", instant(2))
        val premiere = lignes(note.id).last()
        databases.get().noteVersionDao().insert(premiere.copy(id = UUID.randomUUID().toString(), stateAt = 0L))

        assertThat(versions.lister(note).map { it.contenu }).containsExactly("second", "first").inOrder()
    }

    /**
     * 3-axis audit, 2026-12-06, M1: an emptied note is not sealed on entering a vault — its versions in clear
     * must not enter with it.
     */
    @Test
    fun an_emptied_note_moved_into_a_vault_leaves_its_versions_behind(): Unit = runBlocking {
        val dossier = folders.create("Plain $suffixe").id.also { dossiers += it }
        val vide = notes.create(folderId = dossier, title = "", content = "")
        versions.enregistrer(vide, "Groceries", "milk", instant(1))
        val coffre = coffreOuvert()

        assertThat(notes.moveToFolder(vide.id, coffre)).isTrue()

        assertThat(lignes(vide.id)).isEmpty()
    }

    /**
     * A version in clear in a vault — an empty note's, from before its folder became one — is never shown,
     * and the vault's next opening erases it (data-room audit, 2026-12-06, M1).
     */
    @Test
    fun a_version_in_clear_in_a_vault_is_never_shown_and_goes_at_the_next_opening(): Unit = runBlocking {
        val dossier = folders.create("Plain $suffixe").id.also { dossiers += it }
        val vide = notes.create(folderId = dossier, title = "", content = "")
        versions.enregistrer(vide, "Groceries", "milk", instant(1))
        vaults.createPassphraseVault(dossier, PHRASE)
        // The vault is created: whatever ran then, the version is put back in clear, as a race would leave it.
        val claire = NoteVersionEntity("claire-$suffixe", vide.id, 2_000L, "Groceries", "milk", null)
        databases.get().noteVersionDao().insert(claire)
        val dansLeCoffre = requireNotNull(notes.find(vide.id))

        assertThat(versions.lister(dansLeCoffre)).isEmpty()

        vaults.reprotectPlaintextNotes(dossier)
        assertThat(lignes(vide.id)).isEmpty()
    }

    @Test
    fun a_note_erased_takes_its_versions_with_it(): Unit = runBlocking {
        val note = noteOrdinaire("milk")
        versions.enregistrer(note, "Groceries", "milk", instant(1))

        assertThat(notes.deletePermanently(note.id)).isTrue()

        assertThat(lignes(note.id)).isEmpty()
    }

    private suspend fun lignes(noteId: String) = databases.get().noteVersionDao().listForNote(noteId)

    private suspend fun noteOrdinaire(content: String): Note {
        val dossier = folders.create("Plain $suffixe").id.also { dossiers += it }
        return notes.create(folderId = dossier, title = "Groceries", content = content)
    }

    private suspend fun coffreOuvert(): String {
        val dossier = folders.create("Vault $suffixe").id.also { dossiers += it }
        vaults.createPassphraseVault(dossier, PHRASE)
        return dossier
    }

    /** A note sealed in a passphrase vault created and left open. */
    private suspend fun noteDeCoffre(): Note {
        val note = notes.create(folderId = coffreOuvert(), title = "Bank", content = "secret $suffixe")
        return requireNotNull(notes.find(note.id)).also { assertThat(it.isLocked).isTrue() }
    }

    private fun instant(secondes: Long) = Instant.ofEpochSecond(1_800_000_000L + secondes)

    private companion object {
        const val PHRASE = "correct horse battery staple"
    }
}
