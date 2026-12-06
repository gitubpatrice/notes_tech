package com.filestech.notes_tech.ui.settings

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import com.filestech.notes_tech.R
import com.filestech.notes_tech.ui.common.MIME_ZIP
import com.filestech.notes_tech.ui.common.partagerUnFichier
import kotlinx.coroutines.launch

/**
 * What an export's outcome does on screen: the archive shared, or said empty, or the error told — for the
 * Settings' "Export all" and, since 3.7.0, the selection's "Export" on the home screen (D-054). One place,
 * so that the two never disagree on an empty archive or on the message.
 *
 * ⚠️ The outcome is CONSUMED ([consume]) before the message shows: a rotation must not share it twice.
 *
 * ⚠️ `LocalResources`, not the application context: the language the user chose is set on the activity's
 * context by `attachBaseContext`; an `applicationContext.getString` would answer in the system's language.
 */
@Composable
internal fun PartageDeLExport(state: ExportUiState, consume: () -> Unit, snackbars: SnackbarHostState) {
    val portee = rememberCoroutineScope()
    val ressources = LocalResources.current
    val contexte = LocalContext.current
    val titreDuSelecteur = stringResource(R.string.common_share)

    LaunchedEffect(state.result, state.error) {
        val resultat = state.result
        val erreur = state.error
        when {
            // 🔴 **Une archive VIDE ne se partage pas, elle se signale.**
            //
            // Sans ce test, exporter sans aucune note ouvrait le sélecteur de partage sur un fichier
            // sans contenu : l'utilisateur envoyait une sauvegarde vide en croyant sauvegarder ses
            // notes. La référence pose la question en amont et affiche `homeNoNotes`
            // (`settings_screen.dart:515-519`) ; ici le contrôle est fait sur l'issue, seul endroit
            // où le nombre réellement exporté est connu — le message et l'absence de partage sont
            // les mêmes. Since 3.7.0, a selection of notes that all have a lifetime ends here too, and
            // says why.
            resultat != null && resultat.exported == 0 && resultat.skippedLocked == 0 -> {
                consume()
                val message = if (resultat.skippedEphemeral > 0) {
                    ressources.getString(R.string.selection_export_lifetime)
                } else {
                    ressources.getString(R.string.home_no_notes)
                }
                portee.launch { snackbars.showSnackbar(message) }
            }

            resultat != null -> {
                partagerUnFichier(
                    context = contexte,
                    uri = resultat.uri,
                    mimeType = MIME_ZIP,
                    sujet = ressources.getString(R.string.export_share_subject, resultat.exported),
                    titreDuSelecteur = titreDuSelecteur,
                )
                val bilan = if (resultat.isComplete) {
                    ressources.getString(R.string.settings_export_done, resultat.exported)
                } else {
                    ressources.getString(
                        R.string.settings_export_done_partial,
                        resultat.exported,
                        resultat.skippedLocked,
                    )
                }
                val message = if (resultat.skippedEphemeral > 0) {
                    bilan + " " + ressources.getString(R.string.selection_export_lifetime)
                } else {
                    bilan
                }
                consume()
                portee.launch { snackbars.showSnackbar(message) }
            }

            erreur != null -> {
                val message = ressources.getString(R.string.settings_export_error, ressources.getString(erreur))
                consume()
                portee.launch { snackbars.showSnackbar(message) }
            }
        }
    }
}
