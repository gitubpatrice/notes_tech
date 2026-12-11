package com.filestech.notes_tech.ui.editor

import com.filestech.notes_tech.data.repository.NotesRepository

/**
 * **"Duplicate" (3.7.0, D-059)**: a note kept as one's own template, copied to be filled in.
 *
 * - **The text on screen**, saved or not yet: what the user sees is what is copied. The original is saved
 *   as ever when the editor leaves it for the copy, which opens at once.
 * - **Same folder, same colour and tags**; never pinned, favourite or archived: a new note of the list. In
 *   a vault, the copy is sealed in the very INSERT (`NotesRepository.create`), under the vault's key — open,
 *   the text being on screen; should it close in between, nothing is written, and the failure is said.
 * - **Never for a note with a lifetime or read once** (D-043): its copy would outlive what the user asked
 *   of it. The menu hides the entry; checked again here, for a lifetime set while the menu was open.
 *
 * Kept out of the view model, as [VersionsDeLEditeur]; it runs through the view model's own menu action —
 * one at a time, a failure said ([ActionDEditeur.OrigineDErreur.DUPLICATION]), the copy opened by
 * [ActionDEditeur.aOuvrir] as a `[[Title]]` created from a link.
 *
 * @param tenter the view model's `tenterUneAction`.
 * @param etatAffiche the editor's state while its note is shown — `null` while loading, failed, or locked.
 * @param ouvrir opens the copy, once written.
 */
internal class CopieDeLaNote(
    private val notes: NotesRepository,
    private val tenter: (ActionDEditeur.OrigineDErreur, suspend () -> Unit) -> Unit,
    private val etatAffiche: () -> EditorUiState?,
    private val ouvrir: (String) -> Unit,
) {

    /**
     * Copies the note on screen. [titreDeLaCopie] writes the copy's title from the original's — "(copy)" in the
     * user's language. An empty title stays empty; one the suffix would take past the ceiling stays as it is.
     */
    fun dupliquer(titreDeLaCopie: (String) -> String) {
        val etat = etatAffiche() ?: return
        val note = etat.note ?: return
        if (note.expiresAt != null || note.readOnce) return
        val titre = titreDeLaCopie(etat.title)
            .takeIf { etat.title.isNotBlank() && it.length <= NotesRepository.TITLE_MAX_LENGTH }
            ?: etat.title
        val contenu = etat.content.text
        tenter(ActionDEditeur.OrigineDErreur.DUPLICATION) {
            val copie = notes.create(
                folderId = note.folderId,
                title = titre,
                content = contenu,
                // D-061: no tags given to a vault note — those of an older note stay with it alone.
                tags = if (etat.isVaultNote) emptyList() else note.tags,
                color = note.color,
            )
            ouvrir(copie.id)
        }
    }
}
