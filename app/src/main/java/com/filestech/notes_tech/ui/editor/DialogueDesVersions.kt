package com.filestech.notes_tech.ui.editor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.filestech.notes_tech.R
import com.filestech.notes_tech.data.repository.VersionsDeNotes.VersionLisible
import com.filestech.notes_tech.ui.common.ActionDeDialogue
import com.filestech.notes_tech.ui.common.rememberNoteDateFormatter
import com.filestech.notes_tech.ui.secure.ProprietesDeDialogueSecret

/**
 * D-057 (3.7.0): the note's earlier versions, the most recent first. One touched is shown whole, and
 * restored from there — never from the list, where only its first line shows.
 *
 * ⚠️ An `AlertDialog`, not a bottom sheet, for [NoteInfoDialog]'s reason: no drag handle left unnamed.
 * 🔴 A vault note's versions are its plaintext: [dansUnCoffre] protects the dialog's own window from its
 * first frame (`ProprietesDeDialogueSecret`), as every window showing a vault's secret is.
 */
@Composable
internal fun DialogueDesVersions(
    feuille: FeuilleDeVersions?,
    dansUnCoffre: Boolean,
    onRestaurer: (VersionLisible) -> Unit,
    onFermer: () -> Unit,
) {
    if (feuille == null) return
    // The version shown whole — by its id, so that a list read again keeps what is shown, or drops it. A
    // random id, nothing of the note: it may go into the saved state, and survive a rotation.
    var montree by rememberSaveable { mutableStateOf<String?>(null) }
    val proprietes = if (dansUnCoffre) ProprietesDeDialogueSecret else DialogProperties()
    val version = feuille.versions.firstOrNull { it.id == montree }
    if (version != null) {
        ApercuDeVersion(
            version = version,
            proprietes = proprietes,
            onRestaurer = { onRestaurer(version) },
            onRetour = { montree = null },
        )
        return
    }
    AlertDialog(
        onDismissRequest = onFermer,
        properties = proprietes,
        icon = { Icon(Icons.Outlined.History, contentDescription = null) },
        title = { Text(stringResource(R.string.note_versions)) },
        text = {
            // Scrollable as a whole: twenty versions and the explanation, at a large font scale.
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = stringResource(R.string.note_versions_explanation),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                ListeDesVersions(feuille = feuille, onMontrer = { montree = it.id })
            }
        },
        confirmButton = { ActionDeDialogue(texte = stringResource(R.string.common_close), onClick = onFermer) },
    )
}

@Composable
private fun ListeDesVersions(feuille: FeuilleDeVersions, onMontrer: (VersionLisible) -> Unit) {
    when {
        feuille.chargement -> CircularProgressIndicator(Modifier.padding(8.dp))
        feuille.echec -> Text(
            text = stringResource(R.string.note_versions_failed),
            color = MaterialTheme.colorScheme.error,
        )
        feuille.versions.isEmpty() -> Text(stringResource(R.string.note_versions_empty))
        else -> {
            val date = rememberNoteDateFormatter()
            feuille.versions.forEachIndexed { rang, version ->
                if (rang > 0) HorizontalDivider()
                // One node per version, date and first line merged — what a screen reader reads as one item.
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onMontrer(version) }
                        .padding(vertical = 10.dp),
                ) {
                    Text(
                        text = date(version.etatDu),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = premiereLigne(version),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** A version whole — its title, then its text — and the one way to restore it. */
@Composable
private fun ApercuDeVersion(
    version: VersionLisible,
    proprietes: DialogProperties,
    onRestaurer: () -> Unit,
    onRetour: () -> Unit,
) {
    val date = rememberNoteDateFormatter()
    AlertDialog(
        onDismissRequest = onRetour,
        properties = proprietes,
        title = { Text(date(version.etatDu)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (version.titre.isNotBlank()) {
                    Text(
                        text = version.titre,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                Text(text = version.contenu, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = { ActionDeDialogue(texte = stringResource(R.string.common_restore), onClick = onRestaurer) },
        dismissButton = { ActionDeDialogue(texte = stringResource(R.string.common_back), onClick = onRetour) },
    )
}

/** What a version's row shows: its title, or else the first line of its text that is not blank. */
internal fun premiereLigne(version: VersionLisible): String = version.titre.takeIf { it.isNotBlank() }
    ?: version.contenu.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
