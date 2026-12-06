package com.filestech.notes_tech.data.repository

import androidx.room.withTransaction
import com.filestech.notes_tech.data.local.DatabaseProvider
import com.filestech.notes_tech.data.local.entity.NoteVersionEntity
import com.filestech.notes_tech.data.local.purgerLeJournal
import com.filestech.notes_tech.domain.model.Note
import com.filestech.notes_tech.security.vault.FolderVaultService
import timber.log.Timber
import java.security.GeneralSecurityException
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

/**
 * **The earlier versions of a note** (3.7.0, D-057; issue #10, point 2), chosen by Patrice on 2026-12-06:
 *
 * - one at the end of each writing session — the text the note had BEFORE it ([enregistrer]);
 * - the last [MAXIMUM] of each note, the older ones erased, the base's files cleaned of them (P-3);
 * - **a vault note's sealed** with its vault's key, readable only while the vault is open;
 * - **none for a note with a lifetime** (D-043): not recorded, and setting a lifetime erases them
 *   (`DureesDeVie`) — what is to vanish keeps no copy;
 * - **never in a backup nor an export**: both read `notes` only;
 * - entering or leaving a vault erases them (`NotesRepository`, `FolderVaultService`): sealed under one
 *   key, they would not open under another, and in clear they would stay in clear in a vault.
 */
class VersionsDeNotes @Inject constructor(
    private val databases: DatabaseProvider,
    private val folders: FoldersRepository,
    private val vaults: FolderVaultService,
) {

    /**
     * A version as the editor shows it, in clear — held in memory only while the list is open.
     *
     * @param etatDu when the note had this text.
     */
    data class VersionLisible(val id: String, val etatDu: Instant, val titre: String, val contenu: String) {
        /** Never the text: it may end up in a log. */
        override fun toString(): String = "VersionLisible(id=$id)"
    }

    /**
     * Records that [note] had [titre] and [contenu] at [etatDu]. Nothing for a note with a lifetime, nor for
     * an empty text — a note just created has no earlier text worth keeping.
     *
     * The note is read again in the transaction: moved into or out of a vault, or given a lifetime, since
     * [note] was read, it gets no version — sealed under the wrong key, or kept against its lifetime.
     *
     * @return `true` once recorded.
     * @throws com.filestech.notes_tech.security.vault.VaultSessionClosedException a vault note's vault is
     *   closed: there is no key to seal it.
     */
    suspend fun enregistrer(note: Note, titre: String, contenu: String, etatDu: Instant): Boolean {
        if (note.expiresAt != null || note.readOnce) return false
        if (titre.isEmpty() && contenu.isEmpty()) return false
        val id = UUID.randomUUID().toString()
        val scellee = folders.isVaultFolder(note.folderId)
        val ligne = if (scellee) {
            NoteVersionEntity(
                id = id,
                noteId = note.id,
                stateAt = etatDu.toEpochMilli(),
                title = "",
                content = "",
                encryptedContent = vaults.sealVersion(note.folderId, note.id, id, titre, contenu),
            )
        } else {
            NoteVersionEntity(id, note.id, etatDu.toEpochMilli(), titre, contenu, encryptedContent = null)
        }
        val database = databases.get()
        val elaguees = database.withTransaction {
            val actuelle = database.noteDao().findById(note.id)
            val memeEtat = actuelle != null &&
                actuelle.folderId == note.folderId &&
                actuelle.expiresAt == null &&
                !actuelle.readOnce
            if (!memeEtat) return@withTransaction null
            database.noteVersionDao().insert(ligne)
            database.noteVersionDao().keepMostRecent(note.id, MAXIMUM)
        } ?: return false
        // An older version out: its text leaves the base's files too.
        if (elaguees > 0) database.purgerLeJournal()
        return true
    }

    /**
     * [note]'s versions, the most recent first, in clear. One whose blob does not open — damaged — is left
     * out, not the whole list.
     *
     * @throws com.filestech.notes_tech.security.vault.VaultSessionClosedException [note]'s vault is closed.
     */
    suspend fun lister(note: Note): List<VersionLisible> =
        databases.get().noteVersionDao().listForNote(note.id).mapNotNull { ligne ->
            val instant = Instant.ofEpochMilli(ligne.stateAt)
            val blob = ligne.encryptedContent
            if (blob == null) {
                VersionLisible(ligne.id, instant, ligne.title, ligne.content)
            } else {
                try {
                    val (titre, contenu) = vaults.openVersion(note.folderId, note.id, ligne.id, blob)
                    VersionLisible(ligne.id, instant, titre, contenu)
                } catch (e: GeneralSecurityException) {
                    Timber.w(e, "version illisible")
                    null
                }
            }
        }

    companion object {
        /** Patrice, 2026-12-06: the last 20. */
        const val MAXIMUM = 20
    }
}
