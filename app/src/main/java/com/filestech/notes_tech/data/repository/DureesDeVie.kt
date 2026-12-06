package com.filestech.notes_tech.data.repository

import com.filestech.notes_tech.data.local.DatabaseProvider
import com.filestech.notes_tech.data.local.purgerLeJournal
import com.filestech.notes_tech.domain.model.DureeDeVie
import kotlinx.coroutines.CancellationException
import timber.log.Timber
import java.time.Clock
import javax.inject.Inject

/**
 * Notes that erase themselves (D-043, 3.4.0): set a note's lifetime, erase those whose lifetime is over.
 *
 * Apart from [NotesRepository], as the gestures on several notes are ([NotesEnLot]): its threshold of
 * functions holds a class that already says a great deal.
 */
class DureesDeVie @Inject constructor(private val databases: DatabaseProvider, private val clock: Clock) {

    /**
     * How long the note lives; `null` for always. A duration counts from now: choosing "1 hour" again
     * starts the hour again. Writes those two columns only — not `updated_at`, which orders the lists:
     * giving a note a lifetime is not editing it.
     *
     * A lifetime set erases the note's earlier versions (3.7.0, D-057): what is to vanish keeps no copy of
     * itself. After the lifetime, not with it: a version left by a failure goes with the note anyway — the
     * foreign key cascades —, and none is recorded for it from now on (`VersionsDeNotes`).
     */
    suspend fun poser(id: String, duree: DureeDeVie?): Boolean {
        val expireLe = duree?.duree?.let { clock.instant().plus(it).toEpochMilli() }
        val lectureUnique = duree == DureeDeVie.APRES_LECTURE
        val database = databases.get()
        val ecrite = database.noteWriteDao().updateLifetime(id, expireLe, lectureUnique) > 0
        if (ecrite && duree != null && database.noteVersionDao().deleteForNote(id) > 0) database.purgerLeJournal()
        return ecrite
    }

    /**
     * Erases the notes whose lifetime is over — the trash's too —, as "Delete permanently" erases one: the
     * same DELETE, so the full-text index (trigger `notes_ad`, `secure-delete`), the links (foreign keys)
     * and `PRAGMA secure_delete` treat them alike. A vault note needs no key for that.
     *
     * @return how many were erased.
     */
    suspend fun purger(): Int {
        val database = databases.get()
        // Audit 2026-12-06, P-3: the rows' old images leave the main file too (see `purgerLeJournal`).
        return database.noteWriteDao().deleteExpired(clock.millis()).also { if (it > 0) database.purgerLeJournal() }
    }

    /**
     * [purger], its failure kept quiet: the opening and the list call it as a catch-up, which the next
     * call — a minute later on the list — tries again. Not a failure to show.
     */
    suspend fun purgerSansEchec() {
        try {
            purger()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Timber.w(e, "purge des notes expirees differee")
        }
    }
}
