package com.filestech.notes_tech.ui.editor

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/** Replaces `[debut, debut + ancienne)` of the old text with [nouveau]. */
internal data class Remplacement(val debut: Int, val ancienne: Int, val nouveau: String)

/**
 * What the writing gestures share: the lines the cursor or the selection touches, the edits made in them,
 * and where the cursor and the selection land once the text has changed under them. Taken out of D-048's
 * [ListeACocher] for D-058's formatting bar (3.7.0), which edits the same lines the same way.
 *
 * Pure, and tested through its rules: an offset wrong by one shows nowhere but in a test.
 */
internal object ParLignes {

    /** A line of the text: `[debut, fin)`, [fin] at its line end or at the end of the text. */
    data class Ligne(val debut: Int, val fin: Int)

    /**
     * [regle] on the lines the cursor or the selection touches. It is given their texts and returns the edit
     * of each — relative to the line's start, `null` to leave it —, in the same order. The blank lines of a
     * selection are left out; the cursor's line is given even when blank, to write the first item there.
     *
     * The cursor goes after what is added where it stands, to write on; the start of a selection stays
     * before it, and takes it in.
     */
    fun modifier(valeur: TextFieldValue, regle: (List<String>) -> List<Remplacement?>): TextFieldValue {
        val texte = valeur.text
        val debutSel = valeur.selection.min.coerceIn(0, texte.length)
        val finSel = valeur.selection.max.coerceIn(debutSel, texte.length)
        val lignes = lignesTouchees(texte, debutSel, finSel)
        val visees = if (lignes.size == 1) lignes else lignes.filter { texte.substring(it.debut, it.fin).isNotBlank() }
        val parLigne = regle(visees.map { texte.substring(it.debut, it.fin) })
        require(parLigne.size == visees.size) { "one edit, or null, per line" }
        val remplacements = visees.zip(parLigne).mapNotNull { (ligne, r) -> r?.copy(debut = ligne.debut + r.debut) }
        if (remplacements.isEmpty()) return valeur
        val fin = suivre(finSel, remplacements, avantUnAjout = false)
        val selection = if (debutSel == finSel) {
            TextRange(fin)
        } else {
            TextRange(suivre(debutSel, remplacements, avantUnAjout = true), fin)
        }
        return TextFieldValue(text = appliquer(texte, remplacements), selection = selection)
    }

    /** [remplacements], in text order and apart, made in [texte]. */
    fun appliquer(texte: String, remplacements: List<Remplacement>): String {
        // From the last one up, so that the offsets of those above stay valid.
        val resultat = StringBuilder(texte)
        remplacements.asReversed().forEach { resultat.replace(it.debut, it.debut + it.ancienne, it.nouveau) }
        return resultat.toString()
    }

    /**
     * Where [position] of the old text lands in the new one, [remplacements] being in text order. An offset
     * before an edit stays; one after it moves by what the edit added or took; one inside the replaced
     * part goes to the end of what replaced it.
     *
     * @param avantUnAjout an offset right where something is ADDED stays before it: the start of a
     *   selection, which then takes in the new box. A cursor goes after it, to write the item.
     */
    fun suivre(position: Int, remplacements: List<Remplacement>, avantUnAjout: Boolean): Int {
        var decalage = 0
        for (r in remplacements) {
            when {
                position < r.debut -> return position + decalage
                avantUnAjout && position == r.debut && r.ancienne == 0 -> return position + decalage
                position >= r.debut + r.ancienne -> decalage += r.nouveau.length - r.ancienne
                else -> return r.debut + decalage + r.nouveau.length
            }
        }
        return position + decalage
    }

    /**
     * The lines [debut]..[fin] touches. A selection that ends right at the start of a line does not take
     * that line: it was selected up to the line break before it.
     */
    fun lignesTouchees(texte: String, debut: Int, fin: Int): List<Ligne> {
        // Ending right after a line end: the selection stops at the line above — at the START of that line
        // end, a `\r\n` being one.
        val derniere = when {
            fin <= debut || !DebutsDeLigne.estUneFinDeLigne(texte[fin - 1]) -> fin
            texte[fin - 1] == '\n' && fin - 2 >= debut && texte[fin - 2] == '\r' -> fin - 2
            else -> fin - 1
        }
        val lignes = mutableListOf<Ligne>()
        var depart = DebutsDeLigne.debutDeLaLigne(texte, debut)
        while (true) {
            val bout = DebutsDeLigne.finDeLaLigne(texte, depart)
            lignes += Ligne(depart, bout)
            if (bout >= derniere || bout == texte.length) return lignes
            depart = DebutsDeLigne.ligneSuivante(texte, bout)
        }
    }
}
