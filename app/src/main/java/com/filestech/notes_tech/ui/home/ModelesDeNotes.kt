package com.filestech.notes_tech.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.filestech.notes_tech.R

/** A new note's title and body, written from a template (3.7.0, D-059). */
data class NoteDeModele(val titre: String, val corps: String)

/**
 * **D-059 (3.7.0): the built-in templates**, offered by the list's ⋮ menu.
 *
 * Their Markdown is written HERE and their words come from the strings, so that a list stays a list in
 * every language: Android trims the spaces at the ends of a resource string, and `- ` or `1. ` without its
 * space is no list item (D-045) — a body kept in `strings.xml` would lose its last item's marker.
 *
 * The journal and the meeting carry the day in their title; the others do not, as a list of "To-do" notes
 * is told apart by what is in them.
 */
enum class ModeleDeNote(@StringRes val nom: Int, val icone: ImageVector) {
    TACHES(R.string.template_todo, Icons.Outlined.Checklist),
    COURSES(R.string.template_shopping, Icons.Outlined.ShoppingCart),
    REUNION(R.string.template_meeting, Icons.Outlined.Groups),
    JOURNAL(R.string.template_journal, Icons.AutoMirrored.Outlined.MenuBook),
    RECETTE(R.string.template_recipe, Icons.Outlined.Restaurant),
    ;

    /**
     * The note this template starts: [texte] reads a string of the app, [jour] is today, as the lists write
     * a date without its time.
     */
    fun ecrire(texte: (Int) -> String, jour: String): NoteDeModele {
        // An empty line under each heading: 🔴 `## Ingredients⏎- ` read as ONE heading, "## Ingredients", the
        // reading's parser taking the lone `-` for a setext underline even under an ATX heading
        // (`ModelesDeNotesTest`). A section left empty keeps its line, where its first word is written.
        fun section(id: Int, contenu: String) = "## ${texte(id)}\n\n$contenu"
        fun champ(id: Int) = "**${texte(id)}** "
        return when (this) {
            TACHES -> NoteDeModele(texte(nom), TACHE)
            COURSES -> NoteDeModele(
                texte(nom),
                listOf(
                    R.string.template_shopping_produce,
                    R.string.template_shopping_groceries,
                    R.string.template_shopping_household,
                ).joinToString(SEPARATION) { section(it, TACHE) },
            )
            REUNION -> NoteDeModele(
                "${texte(nom)} — $jour",
                listOf(
                    champ(R.string.template_meeting_attendees),
                    section(R.string.template_meeting_agenda, ETAPE),
                    section(R.string.template_meeting_notes, ""),
                    section(R.string.template_meeting_actions, TACHE),
                ).joinToString(SEPARATION),
            )
            JOURNAL -> NoteDeModele(
                "${texte(nom)} — $jour",
                listOf(
                    section(R.string.template_journal_today, ""),
                    section(R.string.template_journal_grateful, PUCE),
                    section(R.string.template_journal_tomorrow, TACHE),
                ).joinToString(SEPARATION),
            )
            RECETTE -> NoteDeModele(
                texte(nom),
                listOf(
                    champ(R.string.template_recipe_servings) + "\n" + champ(R.string.template_recipe_time),
                    section(R.string.template_recipe_ingredients, PUCE),
                    section(R.string.template_recipe_steps, ETAPE),
                ).joinToString(SEPARATION),
            )
        }
    }

    private companion object {
        const val TACHE = "- [ ] "
        const val PUCE = "- "
        const val ETAPE = "1. "

        /** An empty line between sections: what ends a list in CommonMark, before the next heading. */
        const val SEPARATION = "\n\n"
    }
}

/** The templates, one line each; a tap creates the note and opens it. */
@Composable
internal fun FeuilleDesModeles(onChoisir: (ModeleDeNote) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState()) {
        Column(Modifier.fillMaxWidth().padding(bottom = 24.dp).navigationBarsPadding()) {
            Text(
                text = stringResource(R.string.home_new_from_template),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp).semantics { heading() },
            )
            ModeleDeNote.entries.forEach { modele ->
                ListItem(
                    headlineContent = { Text(stringResource(modele.nom)) },
                    leadingContent = { Icon(modele.icone, contentDescription = null) },
                    modifier = Modifier.clickable { onChoisir(modele) },
                )
            }
        }
    }
}
