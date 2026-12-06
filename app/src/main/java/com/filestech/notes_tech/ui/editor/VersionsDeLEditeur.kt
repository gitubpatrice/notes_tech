package com.filestech.notes_tech.ui.editor

import com.filestech.notes_tech.data.repository.VersionsDeNotes
import com.filestech.notes_tech.data.repository.VersionsDeNotes.VersionLisible
import com.filestech.notes_tech.domain.model.Note
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * D-057 (3.7.0): the earlier versions as one editor handles them — its writing session ([SeanceDEcriture]),
 * and the dialog that lists them. The view model writes the text; this keeps the rest out of it.
 *
 * ⚠️ A vault note's versions are listed IN CLEAR, and the session's base is its plaintext: [oublier] drops
 * both when the vault closes, as the editor drops its text.
 *
 * Main thread, but [garder] and [garderAvantRestauration], which write.
 *
 * @param noteAffichee the note whose text is on screen — `null` while loading, failed, or locked.
 */
internal class VersionsDeLEditeur(
    private val versions: VersionsDeNotes,
    private val portee: CoroutineScope,
    private val noteAffichee: () -> Note?,
) {
    private val seance = SeanceDEcriture()
    private val _feuille = MutableStateFlow<FeuilleDeVersions?>(null)

    /** The dialog, `null` while closed. */
    val feuille: StateFlow<FeuilleDeVersions?> = _feuille.asStateFlow()

    private var lecture: Job? = null

    /** A note loaded — or loaded again, its vault opened: the session starts from [etat]. */
    fun commencer(etat: SeanceDEcriture.Etat) = seance.commencer(etat)

    /** The vault closed, or the note is loaded again: nothing of its text is kept here. */
    fun oublier() {
        seance.oublier()
        fermer()
    }

    /**
     * The session ends on [courant] — the editor saves on leaving. Decided now, on the main thread, with the
     * text that save writes; recorded by [garder], after it.
     */
    fun clore(courant: SeanceDEcriture.Etat): SeanceDEcriture.Etat? = seance.clore(courant)

    /**
     * Best effort: a version not kept loses nothing of the note — its text is in the note, or was replaced by
     * the user. Its vault may have closed since — the process's stop closes them all —: no key to seal.
     */
    suspend fun garder(note: Note, version: SeanceDEcriture.Etat) {
        try {
            versions.enregistrer(note, version.titre, version.contenu, version.instant)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.w(e, "version non gardee")
        }
    }

    /** Opens the dialog, and reads the versions of the note on screen. */
    fun ouvrir() {
        val note = noteAffichee() ?: return
        lecture?.cancel()
        _feuille.value = FeuilleDeVersions()
        lecture = portee.launch {
            val lues = try {
                FeuilleDeVersions(chargement = false, versions = versions.lister(note))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.w(e, "versions illisibles")
                FeuilleDeVersions(chargement = false, echec = true)
            }
            // Closed meanwhile — by the user, or by the vault's lock —: it stays closed.
            _feuille.update { ouverte -> ouverte?.let { lues } }
        }
    }

    fun fermer() {
        lecture?.cancel()
        _feuille.value = null
    }

    /**
     * A restore's first step: records what it would lose — "restoring keeps the current text first"
     * (Patrice, 2026-12-06). Throws if it could not: then nothing is to be applied.
     */
    suspend fun garderAvantRestauration(note: Note, courant: SeanceDEcriture.Etat) {
        val aGarder = seance.avantRestauration(courant)
        withContext(NonCancellable) {
            aGarder.forEach { versions.enregistrer(note, it.titre, it.contenu, it.instant) }
        }
    }

    /** [version] applied: the session's base now, already among the versions; the dialog closes. */
    fun apresRestauration(version: VersionLisible) {
        seance.apresRestauration(SeanceDEcriture.Etat(version.titre, version.contenu, version.etatDu))
        fermer()
    }
}
