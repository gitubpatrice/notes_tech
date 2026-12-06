package com.filestech.notes_tech.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * **After an erasing, no file of the database keeps the erased row** (security audit of 2026-12-06, P-3).
 *
 * Room runs the base in write-ahead logging. A `DELETE` — even under `PRAGMA secure_delete = ON`
 * (`NotesDatabase`) — zeroes only the NEW image of the page, written to the `-wal` file; the old image
 * stays in `notes_tech.db` until a checkpoint copies the log back. SQLCipher checkpoints on its own only
 * after 1 000 pages (about 4 MB) — so the main file alone, without its log, was a consistent snapshot in
 * which a note erased for good was an ordinary row, for whoever holds the key. The same for a note put
 * in a vault: its old page held its text in clear.
 *
 * `wal_checkpoint(TRUNCATE)` copies every frame back, then empties the log: the zeroed page replaces the
 * old one in the main file, and no frame is left.
 *
 * ## 🔴 Never inside a transaction
 *
 * A checkpoint needs every reader on the latest snapshot; inside a transaction the gesture's own
 * snapshot is older than the write it waits for. Called from within one — a batch nests the one-note
 * gestures in its transaction (`NotesEnLot`) — it does nothing, and the gesture that holds the
 * transaction calls it after its commit.
 *
 * ## Best effort, said so
 *
 * A reader of another screen can hold an older snapshot for a moment: the checkpoint then reports
 * "busy" and copies what it can. It is tried again [ESSAIS] times, then left — the next erasing, or
 * SQLCipher's own checkpoint, finishes it. A failure is logged, never thrown: the row IS erased, only
 * the cleaning of its old image is late, and failing the user's gesture for it would be worse.
 *
 * In rollback-journal mode (low-memory phones, where Room does not choose WAL) there is no log: the
 * pragma answers at once and changes nothing.
 *
 * @return `true` if the log was emptied, `false` if it was left for later or the call was inside a
 *   transaction.
 */
internal suspend fun NotesDatabase.purgerLeJournal(): Boolean {
    if (inTransaction()) return false
    return withContext(Dispatchers.IO) {
        var vide = false
        var essai = 0
        while (!vide && essai < ESSAIS) {
            if (essai > 0) delay(PAUSE_ENTRE_ESSAIS_MS)
            vide = try {
                // One row: (busy, frames in the log, frames copied back). `busy = 0`: done.
                openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { curseur ->
                    curseur.moveToFirst() && curseur.getInt(0) == 0
                }
            } catch (e: RuntimeException) {
                // Not `SQLException` alone (data-room audit, 2026-12-06, B4): a base closed meanwhile throws
                // `IllegalStateException`. Nothing suspends in this block, so no cancellation is caught here.
                Timber.w(e, "checkpoint refuse")
                false
            }
            essai++
        }
        if (!vide) Timber.w("journal de la base laisse pour plus tard")
        vide
    }
}

private const val ESSAIS = 3
private const val PAUSE_ENTRE_ESSAIS_MS = 50L
