package com.filestech.notes_tech.ui.etiquettes

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.filestech.notes_tech.R

/**
 * **The home screen's tag filter (D-061, 3.7.0)**, from its ⋮ menu, beside the colour's (D-053): "All tags",
 * then the tags of the list — those its cards show ([Etiquettes.enUsage]). The tag in use stays offered when
 * no note carries it any more, so that it can be seen, and left.
 *
 * None yet: the sheet says where tags are added, rather than showing an empty list.
 */
@Composable
internal fun FeuilleDuFiltreDEtiquette(
    etiquettes: List<String>,
    actuelle: String?,
    onChoisir: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val proposees = remember(etiquettes, actuelle) {
        if (actuelle == null || etiquettes.any { it.equals(actuelle, ignoreCase = true) }) {
            etiquettes
        } else {
            listOf(actuelle) + etiquettes
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
                .navigationBarsPadding(),
        ) {
            Text(
                text = stringResource(R.string.home_filter_tag),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 8.dp).semantics { heading() },
            )
            if (proposees.isEmpty()) {
                Text(
                    text = stringResource(R.string.home_filter_tag_none),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                return@Column
            }
            Column(Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
                LigneDuFiltre(stringResource(R.string.home_filter_tag_all), actuelle == null) { onChoisir(null) }
                proposees.forEach { etiquette ->
                    LigneDuFiltre(etiquette, etiquette.equals(actuelle, ignoreCase = true)) { onChoisir(etiquette) }
                }
            }
        }
    }
}

@Composable
private fun LigneDuFiltre(libelle: String, choisie: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = choisie, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        RadioButton(selected = choisie, onClick = null)
        Text(
            text = libelle,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

/**
 * The tag filter on: its tag, and a tap removes it — above the list, under the colour's, so that no note
 * looks gone.
 */
@Composable
internal fun PuceDuFiltreDEtiquette(etiquette: String, onRetirer: () -> Unit) {
    InputChip(
        selected = true,
        onClick = onRetirer,
        label = {
            Text(
                text = stringResource(R.string.home_filter_tag_active, etiquette),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        leadingIcon = { Icon(Icons.Outlined.Tag, contentDescription = null, modifier = Modifier.size(16.dp)) },
        trailingIcon = {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.home_filter_tag_clear),
                modifier = Modifier.size(18.dp),
            )
        },
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
    )
}
