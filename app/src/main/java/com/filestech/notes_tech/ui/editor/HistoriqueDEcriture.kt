package com.filestech.notes_tech.ui.editor

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * **Undo / Redo while writing (3.7.0, D-056)**: the changes of the title and of the body, one history.
 *
 * ## Changes, not copies
 *
 * A note has no size limit: a copy of a 200 000-character body per step would hold megabytes for a few
 * words typed. Each step keeps only what changed — at [Modification.debut], [Modification.avant] became
 * [Modification.apres] — found by [DifferenceDeTexte], the field's own.
 *
 * ## Grouped as a person types
 *
 * One step per word, not per letter: an insertion that goes on from the last one, within [regroupementMs],
 * joins it, until a space or a line break starts a new word; a run of Backspace (or of Delete) joins the
 * same way. A paste, a dictation, a link, a box ticked: each its own step. A press of the formatting bar
 * (D-058) is noted `isolee`: nothing joins it, nor it anything — the `****` of the bold button pressed
 * right after a word would otherwise go with the word, and one Undo take both.
 *
 * ## Out of step, nothing is applied
 *
 * Every change of the two texts reaches [noter] — the view model's writers all call it. Should one ever
 * not, the step would no longer match the text: [annuler] and [retablir] check that the text holds what
 * the step put there, and if not they forget the whole history rather than undo the wrong characters.
 *
 * ⚠️ A vault note's history holds pieces of its plaintext: the view model forgets it when the vault
 * closes, as it drops the text itself. It is never written to the saved state.
 */
internal class HistoriqueDEcriture(
    private val maximum: Int = PAS_MAX,
    private val regroupementMs: Long = REGROUPEMENT_MS,
    private val caracteresMax: Int = CARACTERES_MAX,
) {

    enum class Champ { TITRE, CORPS }

    /** At [debut] in [champ], [avant] became [apres]; the selections before and after, to put back. */
    data class Modification(
        val champ: Champ,
        val debut: Int,
        val avant: String,
        val apres: String,
        val selectionAvant: TextRange,
        val selectionApres: TextRange,
        val instant: Long,
        val isolee: Boolean = false,
    ) {
        val poids: Int get() = avant.length + apres.length
    }

    /** What [annuler] or [retablir] gives: the field to change, and its new value. */
    data class Retour(val champ: Champ, val valeur: TextFieldValue)

    private val passe = ArrayDeque<Modification>()
    private val futur = ArrayDeque<Modification>()
    private var poids = 0

    val peutAnnuler: Boolean get() = passe.isNotEmpty()
    val peutRetablir: Boolean get() = futur.isNotEmpty()

    /**
     * [avant] became [apres] in [champ]. A change of the selection alone is not a step. Any new step
     * drops what could be redone, as in every editor.
     *
     * @param isolee a step of its own, never joined to the one before or after it.
     */
    fun noter(champ: Champ, avant: TextFieldValue, apres: TextFieldValue, instant: Long, isolee: Boolean = false) {
        val d = DifferenceDeTexte.entre(avant.text, apres.text) ?: return
        val nouvelle = Modification(
            champ = champ,
            debut = d.debut,
            avant = avant.text.substring(d.debut, d.finAvant),
            apres = apres.text.substring(d.debut, d.finApres),
            selectionAvant = avant.selection,
            selectionApres = apres.selection,
            instant = instant,
            isolee = isolee,
        )
        futur.clear()
        val derniere = passe.lastOrNull()
        val jointe = derniere?.let { joindre(it, nouvelle) }
        if (jointe != null) {
            poids -= passe.removeLast().poids
            empiler(jointe)
        } else {
            empiler(nouvelle)
        }
        recalculerLeFutur()
    }

    /** The last step undone, given the two fields as they are; `null` if there is none, or out of step. */
    fun annuler(titre: TextFieldValue, corps: TextFieldValue): Retour? {
        val m = passe.removeLastOrNull() ?: return null
        poids -= m.poids
        val courant = if (m.champ == Champ.TITRE) titre else corps
        if (!courant.text.contient(m.debut, m.apres)) return toutOublier()
        futur.addLast(m)
        recalculerLeFutur()
        val texte = courant.text.replaceRange(m.debut, m.debut + m.apres.length, m.avant)
        return Retour(m.champ, TextFieldValue(texte, m.selectionAvant.dans(texte)))
    }

    /** The last undone step done again; `null` if there is none, or out of step. */
    fun retablir(titre: TextFieldValue, corps: TextFieldValue): Retour? {
        val m = futur.removeLastOrNull() ?: return null
        val courant = if (m.champ == Champ.TITRE) titre else corps
        if (!courant.text.contient(m.debut, m.avant)) return toutOublier()
        empiler(m)
        recalculerLeFutur()
        val texte = courant.text.replaceRange(m.debut, m.debut + m.avant.length, m.apres)
        return Retour(m.champ, TextFieldValue(texte, m.selectionApres.dans(texte)))
    }

    /** Nothing left to undo or redo: a note loaded again, a vault closed. */
    fun oublier() {
        passe.clear()
        futur.clear()
        poids = 0
    }

    private fun toutOublier(): Retour? {
        oublier()
        return null
    }

    private fun empiler(m: Modification) {
        passe.addLast(m)
        poids += m.poids
        // The oldest steps go first: past [maximum] steps, or past [caracteresMax] characters held —
        // one paste of a whole book is kept, alone if need be.
        while (passe.size > maximum || (poids > caracteresMax && passe.size > 1)) {
            poids -= passe.removeFirst().poids
        }
    }

    /** The redo side is bounded too: what it holds counts with the rest. */
    private fun recalculerLeFutur() {
        while (futur.isNotEmpty() && futur.sumOf { it.poids } + poids > caracteresMax && futur.size > 1) {
            futur.removeFirst()
        }
    }

    /** [nouvelle] joined to [derniere] when it goes on typing — or erasing — the same word; `null` otherwise. */
    private fun joindre(derniere: Modification, nouvelle: Modification): Modification? {
        if (derniere.isolee || nouvelle.isolee) return null
        if (derniere.champ != nouvelle.champ || nouvelle.instant - derniere.instant > regroupementMs) return null
        val insertions = derniere.avant.isEmpty() && nouvelle.avant.isEmpty()
        val effacements = derniere.apres.isEmpty() && nouvelle.apres.isEmpty()
        return when {
            insertions &&
                nouvelle.debut == derniere.debut + derniere.apres.length &&
                !nouveauMot(derniere.apres, nouvelle.apres) ->
                derniere.copy(
                    apres = derniere.apres + nouvelle.apres,
                    selectionApres = nouvelle.selectionApres,
                    instant = nouvelle.instant,
                )
            // Backspace: each one erases just before the last.
            effacements && nouvelle.debut + nouvelle.avant.length == derniere.debut ->
                derniere.copy(
                    debut = nouvelle.debut,
                    avant = nouvelle.avant + derniere.avant,
                    selectionApres = nouvelle.selectionApres,
                    instant = nouvelle.instant,
                )
            // Delete: each one erases at the same place.
            effacements && nouvelle.debut == derniere.debut ->
                derniere.copy(
                    avant = derniere.avant + nouvelle.avant,
                    selectionApres = nouvelle.selectionApres,
                    instant = nouvelle.instant,
                )
            else -> null
        }
    }

    private companion object {
        const val PAS_MAX = 200
        const val REGROUPEMENT_MS = 1_000L
        const val CARACTERES_MAX = 1_000_000

        /** A space or a line break typed after a word starts the next step; a line break always does. */
        fun nouveauMot(ecrit: String, ajout: String): Boolean {
            if ('\n' in ajout) return true
            val debutBlanc = ajout.first().isWhitespace()
            return debutBlanc && !ecrit.last().isWhitespace()
        }

        fun String.contient(debut: Int, morceau: String): Boolean =
            debut >= 0 && debut + morceau.length <= length && regionMatches(debut, morceau, 0, morceau.length)

        fun TextRange.dans(texte: String) = TextRange(start.coerceIn(0, texte.length), end.coerceIn(0, texte.length))
    }
}
