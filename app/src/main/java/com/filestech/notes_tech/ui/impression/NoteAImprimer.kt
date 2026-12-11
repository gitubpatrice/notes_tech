package com.filestech.notes_tech.ui.impression

import com.filestech.notes_tech.domain.export.NoteMarkdown
import com.filestech.notes_tech.ui.editor.EditorUiState

/**
 * **What the print screen gets of the note on screen (D-060, 3.7.0)** — `null` where printing is refused.
 *
 * - **The text on screen**, saved or not yet, as "Duplicate" (D-059) copies it.
 * - **Never a note with a lifetime or read once** (D-043): never printed, as never exported (audit
 *   2026-12-06, P-2) — a sheet of paper outlives any lifetime. The menu hides the entry; checked again
 *   here, for a lifetime set while the menu was open.
 * - **[nom]**, the print job's: the system shows it — in its print queue and its notification, the lock
 *   screen's included — and makes it the PDF's file name. The export's name ([NoteMarkdown.safeFileName]);
 *   for a vault note, the name of a note without a title: its title stays inside the app, as in the lists
 *   (D-055).
 */
internal data class NoteAImprimer(val nom: String, val titre: String, val contenu: String) {

    companion object {
        fun de(etat: EditorUiState): NoteAImprimer? {
            val note = etat.note?.takeIf { etat.texteAffiche } ?: return null
            if (note.expiresAt != null || note.readOnce) return null
            val titreDuNom = if (etat.isVaultNote || note.isLocked) "" else etat.title
            val nom = NoteMarkdown.safeFileName(titreDuNom, note.id).removeSuffix(".md")
            return NoteAImprimer(nom, etat.title, etat.content.text)
        }
    }
}
