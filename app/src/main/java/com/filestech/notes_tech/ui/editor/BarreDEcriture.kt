package com.filestech.notes_tech.ui.editor

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.FormatItalic
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.filestech.notes_tech.R

/**
 * **The writing bar**, a thin row under the note, so above the keyboard: since 3.7.0, the formatting
 * buttons on the left (D-058), Undo and Redo on the right (D-056).
 *
 * ⚠️ Not in the top bar: it holds four actions while writing (tick, microphone, link, ⋮), and a fifth
 * crushed the title — the folder's name and the save's state — to zero pixels on the S9 (see the tick's
 * comment in `NoteEditorScreen`). Not in the ⋮ menu either: an Undo two taps away is not an Undo.
 *
 * Every button stays, greyed when it can do nothing: a bar whose buttons came and went would move under
 * the finger, and TalkBack says "unavailable" rather than nothing. The formatting buttons are greyed while
 * the TITLE is being written ([formatage] `false`): they write into the body, and a bold the user did not
 * see happen would be worse than none.
 *
 * The formatting buttons scroll sideways in a narrow window — seven buttons of 48 dp need 336 dp; Undo and
 * Redo always stay in reach.
 */
@Composable
internal fun BarreDEcriture(
    peutAnnuler: Boolean,
    peutRetablir: Boolean,
    onAnnuler: () -> Unit,
    onRetablir: () -> Unit,
    formatage: Boolean,
    onMettreEnForme: (GesteDeMiseEnForme) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
            BOUTONS_DE_MISE_EN_FORME.forEach { bouton ->
                IconButton(onClick = { onMettreEnForme(bouton.geste) }, enabled = formatage) {
                    Icon(bouton.icone, contentDescription = stringResource(bouton.libelle))
                }
            }
        }
        IconButton(onClick = onAnnuler, enabled = peutAnnuler) {
            Icon(Icons.AutoMirrored.Outlined.Undo, contentDescription = stringResource(R.string.common_undo))
        }
        IconButton(onClick = onRetablir, enabled = peutRetablir) {
            Icon(Icons.AutoMirrored.Outlined.Redo, contentDescription = stringResource(R.string.note_editor_redo))
        }
    }
}

private class BoutonDeMiseEnForme(val geste: GesteDeMiseEnForme, val icone: ImageVector, @StringRes val libelle: Int)

/** In the order of the gestures; the checklist has the ⋮ menu entry's icon and name (D-048). */
private val BOUTONS_DE_MISE_EN_FORME = listOf(
    BoutonDeMiseEnForme(GesteDeMiseEnForme.GRAS, Icons.Outlined.FormatBold, R.string.note_editor_format_bold),
    BoutonDeMiseEnForme(GesteDeMiseEnForme.ITALIQUE, Icons.Outlined.FormatItalic, R.string.note_editor_format_italic),
    BoutonDeMiseEnForme(GesteDeMiseEnForme.TITRE, Icons.Outlined.Title, R.string.note_editor_format_heading),
    BoutonDeMiseEnForme(
        GesteDeMiseEnForme.LISTE,
        Icons.AutoMirrored.Outlined.FormatListBulleted,
        R.string.note_editor_format_bullets,
    ),
    BoutonDeMiseEnForme(GesteDeMiseEnForme.CASE, Icons.Outlined.Checklist, R.string.note_editor_menu_checklist),
)
