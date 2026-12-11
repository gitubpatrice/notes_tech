package com.filestech.notes_tech.ui.etiquettes

import com.filestech.notes_tech.domain.importation.LecteurMarkdown
import com.filestech.notes_tech.domain.model.EncryptedBody
import com.filestech.notes_tech.domain.model.Note
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant

/** D-061 (3.7.0): what a typed tag becomes, and what the lists show, suggest and filter of the tags. */
@DisplayName("Tags")
class EtiquettesTest {

    @Test
    fun `a comma separates tags, a leading hash and the spaces around go`() {
        assertThat(Etiquettes.ajouter(emptyList(), "work")).containsExactly("work")
        assertThat(Etiquettes.ajouter(emptyList(), " #work ,  home,, ,#")).containsExactly("work", "home").inOrder()
        assertThat(Etiquettes.ajouter(emptyList(), "to\tdo\nlater")).containsExactly("to do later")
    }

    @Test
    fun `nothing is left of a blank piece, a lone hash, or hashes alone`() {
        assertThat(Etiquettes.nettoyer("   ")).isNull()
        assertThat(Etiquettes.nettoyer("#")).isNull()
        assertThat(Etiquettes.nettoyer(" ## ")).isNull()
        assertThat(Etiquettes.nettoyer("##ideas")).isEqualTo("ideas")
        // Only a LEADING hash: the language keeps its own.
        assertThat(Etiquettes.nettoyer("C#")).isEqualTo("C#")
    }

    @Test
    fun `a tag the note has, whatever its case, is not added again — typed twice neither`() {
        assertThat(Etiquettes.ajouter(listOf("Work"), "work, WORK, home, Home"))
            .containsExactly("Work", "home")
            .inOrder()
    }

    @Test
    fun `the tags a note has are never rewritten — an imported note keeps both cases`() {
        assertThat(Etiquettes.ajouter(listOf("Work", "work"), "home"))
            .containsExactly("Work", "work", "home")
            .inOrder()
    }

    @Test
    fun `the import's bounds — characters per tag, tags per note`() {
        val longue = Etiquettes.ajouter(emptyList(), "x".repeat(LecteurMarkdown.ETIQUETTE_MAX + 50)).single()
        assertThat(longue).hasLength(LecteurMarkdown.ETIQUETTE_MAX)
        // Cut in the middle of an emoji, the tag loses the half: never a lone surrogate in the database.
        val emoji = Etiquettes.nettoyer("x".repeat(LecteurMarkdown.ETIQUETTE_MAX - 1) + "\uD83D\uDE00")
        assertThat(emoji).isEqualTo("x".repeat(LecteurMarkdown.ETIQUETTE_MAX - 1))

        val presque = (1 until LecteurMarkdown.ETIQUETTES_MAX).map { "t$it" }
        val pleines = Etiquettes.ajouter(presque, "a, b, c")
        assertThat(pleines).hasSize(LecteurMarkdown.ETIQUETTES_MAX)
        assertThat(pleines.last()).isEqualTo("a")
        assertThat(Etiquettes.ajouter(pleines, "d")).isEqualTo(pleines)
    }

    @Test
    fun `removing takes that tag away, and no other`() {
        assertThat(Etiquettes.retirer(listOf("work", "Work", "home"), "work")).containsExactly("Work", "home").inOrder()
    }

    @Test
    fun `a sealed note shows no tag — in a list, a suggestion, or a filter`() {
        val scellee = note("s", listOf("medical")).copy(encrypted = EncryptedBody(byteArrayOf(1, 2, 3)))
        val claire = note("c", listOf("work"))

        assertThat(Etiquettes.visibles(scellee)).isEmpty()
        assertThat(Etiquettes.enUsage(listOf(scellee, claire))).containsExactly("work")
        assertThat(listOf(scellee, claire).delEtiquette("medical")).isEmpty()
    }

    @Test
    fun `the tags in use — once each whatever the case, accents with their letter`() {
        val notes = listOf(note("1", listOf("zèbre", "Eau")), note("2", listOf("école", "eau", "apple", "Banana")))

        assertThat(Etiquettes.enUsage(notes)).containsExactly("apple", "Banana", "Eau", "école", "zèbre").inOrder()
    }

    @Test
    fun `the suggestions leave out the note's tags, and follow the piece being typed`() {
        val enUsage = listOf("home", "homework", "Work", "travel")

        assertThat(Etiquettes.suggestions(enUsage, listOf("work"), "")).containsExactly("home", "homework", "travel")
        assertThat(Etiquettes.suggestions(enUsage, emptyList(), "travel, HOM")).containsExactly("home", "homework")
        assertThat(Etiquettes.suggestions(enUsage, emptyList(), "#wor")).containsExactly("homework", "Work")
    }

    @Test
    fun `at most twenty suggestions`() {
        val enUsage = (1..30).map { "t$it" }

        assertThat(Etiquettes.suggestions(enUsage, emptyList(), "")).hasSize(Etiquettes.SUGGESTIONS_MAX)
    }

    @Test
    fun `a suggestion tapped stands for the piece being typed, the pieces before it are added with it`() {
        assertThat(Etiquettes.ajouter(emptyList(), Etiquettes.completer("wor", "work"))).containsExactly("work")
        assertThat(Etiquettes.ajouter(emptyList(), Etiquettes.completer("", "work"))).containsExactly("work")
        assertThat(Etiquettes.ajouter(emptyList(), Etiquettes.completer("home, wor", "work")))
            .containsExactly("home", "work")
            .inOrder()
    }

    @Test
    fun `the filter keeps the notes showing the tag, whatever its case — every note without one`() {
        val notes = listOf(note("1", listOf("Work")), note("2", listOf("home")), note("3", emptyList()))

        assertThat(notes.delEtiquette(null)).isEqualTo(notes)
        assertThat(notes.delEtiquette("work").map { it.id }).containsExactly("1")
    }

    private fun note(id: String, tags: List<String>): Note = Note(
        id = id,
        title = "Note $id",
        content = "",
        folderId = "dossier",
        tags = tags,
        pinned = false,
        favorite = false,
        archived = false,
        trashedAt = null,
        createdAt = INSTANT,
        updatedAt = INSTANT,
        encrypted = null,
        encVersion = 1,
    )

    private companion object {
        val INSTANT: Instant = Instant.parse("2026-12-11T10:00:00Z")
    }
}
