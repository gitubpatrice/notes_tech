package com.filestech.notes_tech.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.filestech.notes_tech.R

/**
 * **Undo and Redo while writing (3.7.0, D-056)**: a thin bar under the note, so above the keyboard.
 *
 * ⚠️ Not in the top bar: it holds four actions while writing (tick, microphone, link, ⋮), and a fifth
 * crushed the title — the folder's name and the save's state — to zero pixels on the S9 (see the tick's
 * comment in `NoteEditorScreen`). Not in the ⋮ menu either: an Undo two taps away is not an Undo.
 *
 * Both buttons stay, greyed when there is nothing to undo or redo: a bar whose buttons came and went
 * would move under the finger, and TalkBack says "unavailable" rather than nothing.
 */
@Composable
internal fun BarreDEcriture(
    peutAnnuler: Boolean,
    peutRetablir: Boolean,
    onAnnuler: () -> Unit,
    onRetablir: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onAnnuler, enabled = peutAnnuler) {
            Icon(Icons.AutoMirrored.Outlined.Undo, contentDescription = stringResource(R.string.common_undo))
        }
        IconButton(onClick = onRetablir, enabled = peutRetablir) {
            Icon(Icons.AutoMirrored.Outlined.Redo, contentDescription = stringResource(R.string.note_editor_redo))
        }
    }
}
