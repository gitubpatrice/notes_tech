package com.filestech.notes_tech.ui.etiquettes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.filestech.notes_tech.R

/**
 * **A note's tags (D-061, 3.7.0)**, from the editor's ⋮ menu: those it has — a tap on one removes it —, a
 * field to add one or several (commas separate them, [Etiquettes.ajouter]), and the tags other notes show,
 * a tap adding one. Every change is written at once ([onChanger]): nothing to confirm, nothing lost on
 * leaving.
 *
 * The field asks the keyboard not to learn when the setting says so, as every field of the app: the
 * interceptor of `ClavierSansApprentissage` reaches the sheet's window (see `ProtectionDeSaisie`).
 *
 * @param enUsage the tags other notes show, `null` while they are read.
 */
@Composable
internal fun FeuilleDesEtiquettes(
    actuelles: List<String>,
    enUsage: List<String>?,
    onChanger: (List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var saisie by rememberSaveable { mutableStateOf("") }
    val ajouter = { texte: String ->
        onChanger(Etiquettes.ajouter(actuelles, texte))
        saisie = ""
    }
    val proposees = remember(enUsage, actuelles, saisie) {
        Etiquettes.suggestions(enUsage.orEmpty(), actuelles, saisie)
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.note_tags_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            if (actuelles.isEmpty()) {
                Text(
                    text = stringResource(R.string.note_tags_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    actuelles.forEach { etiquette ->
                        EtiquetteARetirer(etiquette) { onChanger(Etiquettes.retirer(actuelles, etiquette)) }
                    }
                }
            }
            OutlinedTextField(
                value = saisie,
                // Bounded: what is typed is kept in the saved state, which a pasted page would overflow.
                onValueChange = { saisie = it.take(SAISIE_MAX) },
                label = { Text(stringResource(R.string.note_tags_add)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { ajouter(saisie) }),
                trailingIcon = {
                    if (saisie.isNotBlank()) {
                        IconButton(onClick = { ajouter(saisie) }) {
                            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.note_tags_add_button))
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            if (proposees.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.note_tags_in_use),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    proposees.forEach { etiquette ->
                        SuggestionChip(
                            onClick = { ajouter(Etiquettes.completer(saisie, etiquette)) },
                            label = { Text(etiquette) },
                        )
                    }
                }
            }
        }
    }
}

/** One of the note's tags: a tap removes it, and TalkBack says so — "Remove the tag work". */
@Composable
private fun EtiquetteARetirer(etiquette: String, onRetirer: () -> Unit) {
    val retirer = stringResource(R.string.note_tags_remove, etiquette)
    InputChip(
        selected = false,
        onClick = onRetirer,
        label = { Text(etiquette) },
        trailingIcon = { Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.semantics { contentDescription = retirer },
    )
}

/** What the field keeps of a paste: a few dozen tags' worth. */
private const val SAISIE_MAX = 500
