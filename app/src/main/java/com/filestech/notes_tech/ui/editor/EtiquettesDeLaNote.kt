package com.filestech.notes_tech.ui.editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import com.filestech.notes_tech.data.repository.NotesRepository
import com.filestech.notes_tech.ui.etiquettes.Etiquettes
import com.filestech.notes_tech.ui.etiquettes.FeuilleDesEtiquettes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber

/**
 * **A note's tags (3.7.0, D-061)**: the ⋮ menu's sheet writes them at each change.
 *
 * - **Never a vault note's** ([permises]): its tags would stay in clear, outside the vault's envelope. The menu
 *   hides the entry; checked again here, for a note moved into a vault while the sheet was open.
 * - **Under the view model's [ecriture] lock**, like every save: `enregistrer` writes the tags too
 *   (`saveEdits`), and takes them from the state INSIDE that lock — so a save queued before a change, the
 *   closing one included, cannot write the old tags back over it.
 * - The note is read again once written: its date moved (`updateTags`), and the info panel shows it.
 *
 * Kept out of the view model, as [CopieDeLaNote]; it runs through the view model's own menu action — one at
 * a time, a failure said ([ActionDEditeur.OrigineDErreur.ETIQUETTES]).
 *
 * @param tenter the view model's `tenterUneAction`.
 */
internal class EtiquettesDeLaNote(
    private val notes: NotesRepository,
    private val ecriture: Mutex,
    private val tenter: (ActionDEditeur.OrigineDErreur, suspend () -> Unit) -> Unit,
    private val etat: MutableStateFlow<EditorUiState>,
) {

    /**
     * The tags other notes show, for the sheet's suggestions — none when they cannot be read: they are a
     * help, and the sheet adds and removes without them.
     */
    suspend fun enUsage(): List<String> = try {
        Etiquettes.distinctes(notes.visibleTags())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Timber.w(e, "etiquettes en usage")
        emptyList()
    }

    /** Writes [nouvelles] as the note's tags — nothing when they are its tags already. */
    fun changer(nouvelles: List<String>) {
        val courant = etat.value
        val note = courant.note?.takeIf { permises(courant) } ?: return
        if (nouvelles == note.tags) return
        tenter(ActionDEditeur.OrigineDErreur.ETIQUETTES) {
            ecriture.withLock {
                // Read again under the lock: the note may have entered a vault, or another note be on screen.
                if (!permises(etat.value) || etat.value.note?.id != note.id) return@withLock
                // `false`: the note is gone — deleted elsewhere meanwhile, a nominal case of the repository.
                if (!notes.updateTags(note.id, nouvelles)) return@withLock
                val relue = notes.find(note.id) ?: return@withLock
                etat.update { it.copy(note = relue) }
            }
        }
    }

    companion object {
        /** Whether the note on screen may have tags: shown, and neither in a vault nor sealed. */
        fun permises(etat: EditorUiState): Boolean =
            etat.texteAffiche && !etat.isVaultNote && etat.note?.isLocked == false
    }
}

/**
 * The sheet as the editor shows it: while [ouverte], for a note that may have tags. Closed on a failure to
 * write them, so that the message saying it is not hidden under the sheet.
 */
@Composable
internal fun EtiquettesDeLEditeur(
    ouverte: Boolean,
    state: EditorUiState,
    action: ActionDEditeur,
    etiquettes: EtiquettesDeLaNote,
    onFermer: () -> Unit,
) {
    LaunchedEffect(action) {
        if (action.erreur != null && action.origine == ActionDEditeur.OrigineDErreur.ETIQUETTES) onFermer()
    }
    val note = state.note
    if (!ouverte || note == null || !EtiquettesDeLaNote.permises(state)) return
    val enUsage by produceState<List<String>?>(null, etiquettes) { value = etiquettes.enUsage() }
    FeuilleDesEtiquettes(
        actuelles = note.tags,
        enUsage = enUsage,
        onChanger = etiquettes::changer,
        onDismiss = onFermer,
    )
}
