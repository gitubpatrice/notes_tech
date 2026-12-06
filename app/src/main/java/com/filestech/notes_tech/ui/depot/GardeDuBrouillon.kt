package com.filestech.notes_tech.ui.depot

/**
 * 🔴 **A draft not dropped is not handed to whoever opens the drop next** — security audit of 2026-12-06,
 * P-1.
 *
 * The drop's activity outlives Home, another app, the screen turning off: touching the tile brought its
 * task back "as it was", the draft on show, to whoever held the phone — the app lock was never asked,
 * the drop steps over it by design (D-042). Its texts promised that nothing keeps a draft once the
 * screen is left.
 *
 * Kept: going to another app a moment — copy a number, come back — the use 3.5.0 chose to keep. So:
 * - **the screen turned off**: forgotten at once — the phone is left;
 * - **away longer than [delaiMs]**: forgotten before the screen shows again.
 *
 * The clock is the one that counts deep sleep too (`SystemClock.elapsedRealtime`): a phone asleep in
 * between is time away. Pure, so that a JVM test holds the rule ([GardeDuBrouillonTest]).
 */
internal class GardeDuBrouillon(private val delaiMs: Long = DELAI_MS) {

    private var quitteA: Long? = null

    /** The drop left the foreground at [maintenant]. `true`: forget the draft now — the screen is off. */
    fun quitte(maintenant: Long, ecranAllume: Boolean): Boolean {
        quitteA = maintenant
        return !ecranAllume
    }

    /** The drop is back at [maintenant]. `true`: it was away too long — forget the draft before it shows. */
    fun revient(maintenant: Long): Boolean {
        val depuis = quitteA ?: return false
        quitteA = null
        return maintenant - depuis > delaiMs
    }

    companion object {
        /** Long enough to copy a number elsewhere and come back; said on the screen (`depot_erased_when_away`). */
        const val DELAI_MS = 60_000L
    }
}
