package com.filestech.notes_tech.ui.home

import com.filestech.notes_tech.R
import com.filestech.notes_tech.domain.markdown.MarkdownPreviewReader
import com.filestech.notes_tech.domain.markdown.PreviewBlock
import com.filestech.notes_tech.domain.markdown.RunStyle
import com.filestech.notes_tech.domain.markdown.TaskMark
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * D-059 (3.7.0): the built-in templates, read as the note's reading shows them. Their Markdown is written in
 * code so that a list item keeps the space after its marker in every language; what is checked here is
 * that each template IS what it says — boxes are boxes, sections are headings, steps are numbered — and
 * that only the journal and the meeting carry the day.
 */
@DisplayName("Note templates")
class ModelesDeNotesTest {

    private val mots = mapOf(
        R.string.template_todo to "To-do",
        R.string.template_shopping to "Shopping list",
        R.string.template_shopping_produce to "Fruit and vegetables",
        R.string.template_shopping_groceries to "Groceries",
        R.string.template_shopping_household to "Household",
        R.string.template_meeting to "Meeting",
        R.string.template_meeting_attendees to "Attendees:",
        R.string.template_meeting_agenda to "Agenda",
        R.string.template_meeting_notes to "Notes",
        R.string.template_meeting_actions to "Actions",
        R.string.template_journal to "Journal",
        R.string.template_journal_today to "Today",
        R.string.template_journal_grateful to "Grateful for",
        R.string.template_journal_tomorrow to "Tomorrow",
        R.string.template_recipe to "Recipe",
        R.string.template_recipe_servings to "Servings:",
        R.string.template_recipe_time to "Time:",
        R.string.template_recipe_ingredients to "Ingredients",
        R.string.template_recipe_steps to "Steps",
    )

    private fun ecrire(modele: ModeleDeNote) = modele.ecrire({ mots.getValue(it) }, JOUR)

    /** The reading of a template, one line per block: `## title`, `[ ]` per open box, `-` per bullet, `1.` per step. */
    private fun lecture(modele: ModeleDeNote): List<String> =
        MarkdownPreviewReader.read(ecrire(modele).corps).map { bloc -> forme(bloc) }

    private fun forme(bloc: PreviewBlock): String = when (bloc) {
        is PreviewBlock.Heading -> "#".repeat(bloc.level) + " " + bloc.runs.joinToString("") { it.text }
        is PreviewBlock.ListBlock -> bloc.items.joinToString(" ") { item ->
            when {
                item.task == TaskMark.OPEN -> "[ ]"
                bloc.ordered -> "${bloc.start}."
                else -> "-"
            }
        }
        is PreviewBlock.Paragraph -> bloc.runs.joinToString("") { run ->
            if (RunStyle.BOLD in run.styles) "**${run.text}**" else run.text
        }
        else -> bloc.toString()
    }

    @Test
    fun `the to-do list is one empty box`() {
        assertThat(lecture(ModeleDeNote.TACHES)).containsExactly("[ ]")
    }

    @Test
    fun `the shopping list is three aisles, each with its box`() {
        assertThat(lecture(ModeleDeNote.COURSES)).containsExactly(
            "## Fruit and vegetables",
            "[ ]",
            "## Groceries",
            "[ ]",
            "## Household",
            "[ ]",
        ).inOrder()
    }

    @Test
    fun `the meeting has its attendees, a numbered agenda, notes and boxes for the actions`() {
        assertThat(lecture(ModeleDeNote.REUNION)).containsExactly(
            "**Attendees:**",
            "## Agenda",
            "1.",
            "## Notes",
            "## Actions",
            "[ ]",
        ).inOrder()
    }

    @Test
    fun `the journal is today, a bullet of gratitude and boxes for tomorrow`() {
        assertThat(lecture(ModeleDeNote.JOURNAL)).containsExactly(
            "## Today",
            "## Grateful for",
            "-",
            "## Tomorrow",
            "[ ]",
        ).inOrder()
    }

    @Test
    fun `the recipe has its two fields on two lines, its ingredients and numbered steps`() {
        assertThat(lecture(ModeleDeNote.RECETTE)).containsExactly(
            "**Servings:**\n**Time:**",
            "## Ingredients",
            "-",
            "## Steps",
            "1.",
        ).inOrder()
    }

    /** The last marker keeps its space — what a body kept in `strings.xml` would lose, Android trimming it. */
    @Test
    fun `every template ends on a marker and its space`() {
        ModeleDeNote.entries.forEach { modele ->
            assertThat(ecrire(modele).corps).endsWith(" ")
        }
    }

    @Test
    fun `only the journal and the meeting carry the day in their title`() {
        assertThat(ModeleDeNote.entries.associateWith { ecrire(it).titre }).containsExactly(
            ModeleDeNote.TACHES, "To-do",
            ModeleDeNote.COURSES, "Shopping list",
            ModeleDeNote.REUNION, "Meeting — $JOUR",
            ModeleDeNote.JOURNAL, "Journal — $JOUR",
            ModeleDeNote.RECETTE, "Recipe",
        )
    }

    private companion object {
        const val JOUR = "Dec 11, 2026"
    }
}
