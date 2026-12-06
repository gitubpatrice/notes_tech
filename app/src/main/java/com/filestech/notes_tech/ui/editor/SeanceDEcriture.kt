package com.filestech.notes_tech.ui.editor

import java.time.Instant

/**
 * **What a writing session leaves in the versions** (3.7.0, D-057): the rule, without the base.
 *
 * A session starts with the text loaded — its [base] — and ends when the editor saves on leaving: the
 * screen closed, the app sent to the background. At its end, if the text changed, the BASE is what is
 * recorded — the text the note had before, the one a person may want back; the current text is in the
 * note. The current text then becomes the next session's base.
 *
 * Restoring a version first records what would be lost: the session's base if the text changed since,
 * then the current text — "restoring keeps the current text first" (Patrice, 2026-12-06). The version
 * restored becomes the base, already recorded: the session's end does not record it twice.
 *
 * Pure and main-thread: the view model calls it from its gestures, and writes what it returns.
 */
internal class SeanceDEcriture {

    /** A text the note had, and when. */
    data class Etat(val titre: String, val contenu: String, val instant: Instant) {
        fun memeTexte(autre: Etat) = titre == autre.titre && contenu == autre.contenu

        /** Never the text: it may end up in a log. */
        override fun toString(): String = "Etat(instant=$instant)"
    }

    private var base: Etat? = null

    /** The [base] is already among the versions — restored from them, or just recorded. */
    private var baseEnregistree = false

    /** A note loaded — or reloaded, its vault opened again: the session starts from [etat]. */
    fun commencer(etat: Etat) {
        base = etat
        baseEnregistree = false
    }

    /** Nothing to record any more: the vault closed, its text left the screen. */
    fun oublier() {
        base = null
        baseEnregistree = false
    }

    /**
     * The session ends on [courant]. Returns the text to record — the base, if the text changed and it
     * is not recorded yet —, or `null`. [courant] becomes the next session's base, either way.
     */
    fun clore(courant: Etat): Etat? {
        val avant = base ?: return null
        if (avant.memeTexte(courant)) return null
        base = courant
        val aEnregistrer = avant.takeUnless { baseEnregistree }
        baseEnregistree = false
        return aEnregistrer
    }

    /**
     * Before a restore on [courant]: the texts to record, oldest first — nothing of the note is lost.
     *
     * ⚠️ Changes nothing: the restore records them, THEN applies the version and calls [apresRestauration].
     * A recording that fails leaves the session as it was, and its end records what it would have.
     */
    fun avantRestauration(courant: Etat): List<Etat> {
        val avant = base ?: return emptyList()
        return when {
            avant.memeTexte(courant) -> if (baseEnregistree) emptyList() else listOf(avant)
            baseEnregistree -> listOf(courant)
            else -> listOf(avant, courant)
        }
    }

    /** [version] restored: it is the base now, and already among the versions. */
    fun apresRestauration(version: Etat) {
        base = version
        baseEnregistree = true
    }
}
