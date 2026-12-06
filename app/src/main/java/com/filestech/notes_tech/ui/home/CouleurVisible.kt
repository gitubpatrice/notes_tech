package com.filestech.notes_tech.ui.home

import com.filestech.notes_tech.domain.model.Note
import com.filestech.notes_tech.domain.model.NoteColor
import com.filestech.notes_tech.security.vault.VaultException
import com.filestech.notes_tech.security.vault.VaultSessionClosedException
import timber.log.Timber
import java.security.GeneralSecurityException

/**
 * The colour a list shows for this note (3.1.0), given the vaults open right now.
 *
 * ## 🔴 A sealed note shows its colour only while its vault is OPEN
 *
 * Its card says "Locked note" and hides its title, excerpt and tags — even with the vault open, a
 * decision of 2026-09-13. A colour on that card would tell what the card refuses to tell: a red-flagged
 * "medical" note, say. So it is drawn only while the vault is open — Patrice's option A, 2026-10-10 —
 * where it is the one way to tell a vault's notes apart, all named "Locked note". The vault closing,
 * automatic lock included, turns the card neutral again, since [coffresOuverts] is the sessions' flow.
 *
 * ⚠️ What this does NOT cover, and the privacy policy says: the colour is stored in clear in the
 * database — encrypted by SQLCipher as a whole, but outside the vault's own envelope, like the tags.
 *
 * One rule for every list — home, search, trash — so that none shows a colour another would hide.
 */
internal fun Note.couleurVisible(coffresOuverts: Set<String>): NoteColor? =
    color?.takeIf { !isLocked || folderId in coffresOuverts }

/**
 * The notes a colour filter keeps (3.7.0, D-053): those whose VISIBLE colour is [filtre] — `null` keeps them
 * all. On the visible colour, never on the stored one: a closed vault's note shows no colour, and a filter
 * that listed it under "red" would say what its card refuses to say ([couleurVisible]).
 */
internal fun List<Note>.deLaCouleur(filtre: NoteColor?, coffresOuverts: Set<String>): List<Note> =
    if (filtre == null) this else filter { it.couleurVisible(coffresOuverts) == filtre }

/**
 * The titles to show for the sealed notes of the OPEN vaults (3.7.0, D-055) — note id → title. Only the
 * title: the excerpt and the tags stay hidden. A note whose title cannot be read now — its vault closed
 * meanwhile, a damaged blob — or is empty keeps its "Locked note".
 */
internal suspend fun titresAMontrer(
    notes: List<Note>,
    coffresOuverts: Set<String>,
    dechiffrer: suspend (Note) -> String,
): Map<String, String> = buildMap {
    for (note in notes) {
        if (!note.isLocked || note.folderId !in coffresOuverts) continue
        val titre = try {
            dechiffrer(note)
        } catch (e: VaultSessionClosedException) {
            Timber.d(e, "titre de coffre : session fermee entre-temps")
            null
        } catch (e: VaultException) {
            // ⚠️ Not a `GeneralSecurityException` (3-axis audit, 2026-12-06, H1): a wrong tag comes as
            // `WrongSecretException`, a damaged blob as `MalformedVaultDataException` — neither may fail the list.
            Timber.w(e, "titre de coffre illisible")
            null
        } catch (e: GeneralSecurityException) {
            Timber.w(e, "titre de coffre illisible")
            null
        }
        if (!titre.isNullOrBlank()) put(note.id, titre)
    }
}
