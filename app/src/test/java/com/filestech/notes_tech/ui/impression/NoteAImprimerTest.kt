package com.filestech.notes_tech.ui.impression

import androidx.compose.ui.text.input.TextFieldValue
import com.filestech.notes_tech.domain.model.Folder
import com.filestech.notes_tech.domain.model.Note
import com.filestech.notes_tech.domain.model.VaultDescriptor
import com.filestech.notes_tech.domain.model.VaultMode
import com.filestech.notes_tech.ui.editor.EditorUiState
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant

/**
 * D-060 (3.7.0): what the print screen gets of the note on screen — and where it gets nothing. The name is
 * the system's to show, in its queue and its notification: a vault note's title never goes there.
 */
@DisplayName("Note to print")
class NoteAImprimerTest {

    private val etat = EditorUiState(
        loading = false,
        titre = TextFieldValue("Courses"),
        content = TextFieldValue("- [ ] Lait"),
        note = note(),
        folder = dossier(coffre = false),
    )

    @Test
    fun `the text on screen, under the note's title`() {
        assertThat(NoteAImprimer.de(etat)).isEqualTo(NoteAImprimer("Courses", "Courses", "- [ ] Lait"))
    }

    @Test
    fun `a name the export would give — a fallback for a blank title`() {
        val sansTitre = NoteAImprimer.de(etat.copy(titre = TextFieldValue("  ")))!!
        val barre = NoteAImprimer.de(etat.copy(titre = TextFieldValue("a/b: c")))!!

        assertThat(sansTitre.nom).isEqualTo("note-12345678")
        assertThat(barre.nom).doesNotContain("/")
        assertThat(barre.nom).doesNotContain(":")
    }

    @Test
    fun `a vault note prints its title, but names the job without it`() {
        val imprimee = NoteAImprimer.de(etat.copy(folder = dossier(coffre = true)))!!

        assertThat(imprimee.titre).isEqualTo("Courses")
        assertThat(imprimee.nom).isEqualTo("note-12345678")
    }

    @Test
    fun `a note with a lifetime, or read once, is never printed`() {
        assertThat(NoteAImprimer.de(etat.copy(note = note().copy(expiresAt = INSTANT)))).isNull()
        assertThat(NoteAImprimer.de(etat.copy(note = note().copy(readOnce = true)))).isNull()
    }

    @Test
    fun `nothing while the note is not on screen`() {
        assertThat(NoteAImprimer.de(etat.copy(loading = true))).isNull()
        assertThat(NoteAImprimer.de(etat.copy(note = null))).isNull()
        assertThat(NoteAImprimer.de(etat.copy(lockedVault = dossier(coffre = true)))).isNull()
    }

    private fun note(): Note = Note(
        id = "12345678-aaaa-bbbb-cccc-dddddddddddd",
        title = "Courses",
        content = "- [ ] Lait",
        folderId = "dossier",
        tags = emptyList(),
        pinned = false,
        favorite = false,
        archived = false,
        trashedAt = null,
        createdAt = INSTANT,
        updatedAt = INSTANT,
        encrypted = null,
        encVersion = 1,
    )

    private fun dossier(coffre: Boolean): Folder = Folder(
        id = "dossier",
        name = "Dossier",
        parentId = null,
        color = null,
        icon = null,
        createdAt = INSTANT,
        updatedAt = INSTANT,
        vault = if (coffre) VaultDescriptor(VaultMode.PASSPHRASE, failedAttempts = 0) else null,
    )

    private companion object {
        val INSTANT: Instant = Instant.parse("2026-12-11T10:00:00Z")
    }
}
