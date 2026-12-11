package com.filestech.notes_tech.ui.editor

import android.view.KeyEvent
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.filestech.notes_tech.ui.editor.HistoriqueDEcriture.Champ
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/** D-056 (3.7.0): Undo / Redo while writing — steps grouped by word, both fields, never out of step. */
@DisplayName("Historique d'écriture")
class HistoriqueDEcritureTest {

    private val historique = HistoriqueDEcriture()
    private var titre = TextFieldValue()
    private var corps = TextFieldValue()
    private var instant = 0L

    /** The body becomes [texte], cursor at its end, [apres] ms after the last change. */
    private fun taperDansLeCorps(texte: String, apres: Long = 100) {
        instant += apres
        val nouveau = TextFieldValue(texte, TextRange(texte.length))
        historique.noter(Champ.CORPS, corps, nouveau, instant)
        corps = nouveau
    }

    /** Types [mot] letter by letter at the end of the body. */
    private fun frapper(mot: String) = mot.forEach { taperDansLeCorps(corps.text + it) }

    private fun annuler() = historique.annuler(titre, corps)?.also { appliquer(it) }

    private fun retablir() = historique.retablir(titre, corps)?.also { appliquer(it) }

    private fun appliquer(retour: HistoriqueDEcriture.Retour) = when (retour.champ) {
        Champ.TITRE -> titre = retour.valeur
        Champ.CORPS -> corps = retour.valeur
    }

    @Test
    fun `nothing to undo at first, nor to redo`() {
        assertThat(historique.peutAnnuler).isFalse()
        assertThat(historique.peutRetablir).isFalse()
        assertThat(annuler()).isNull()
        assertThat(retablir()).isNull()
    }

    @Test
    fun `a word typed letter by letter is undone in one step, the cursor put back`() {
        frapper("Hello")
        annuler()
        assertThat(corps.text).isEmpty()
        assertThat(corps.selection).isEqualTo(TextRange(0))
        assertThat(historique.peutAnnuler).isFalse()
    }

    @Test
    fun `two words are two steps`() {
        frapper("Hello")
        frapper(" world")
        annuler()
        assertThat(corps.text).isEqualTo("Hello")
        annuler()
        assertThat(corps.text).isEmpty()
    }

    @Test
    fun `a pause starts a new step`() {
        frapper("Hel")
        taperDansLeCorps("Hell", apres = 5_000)
        annuler()
        assertThat(corps.text).isEqualTo("Hel")
    }

    @Test
    fun `a line break always starts a new step`() {
        frapper("Hello")
        frapper("\nNext")
        annuler()
        assertThat(corps.text).isEqualTo("Hello")
    }

    /**
     * D-058: the bold button's `****`, pressed right after a word, goes on from it within the second —
     * joined, one Undo took the word with it. A step noted `isolee` joins nothing, and nothing joins it.
     */
    @Test
    fun `a step noted alone is never joined, before or after`() {
        frapper("mot")
        instant += 100
        val marques = TextFieldValue("mot**", TextRange(5))
        historique.noter(Champ.CORPS, corps, marques, instant, isolee = true)
        corps = marques
        // Goes on from it, within the second, no space: would join an ordinary step.
        frapper("x")

        annuler()
        assertThat(corps.text).isEqualTo("mot**")
        annuler()
        assertThat(corps.text).isEqualTo("mot")
        annuler()
        assertThat(corps.text).isEmpty()
    }

    @Test
    fun `a run of Backspace is one step, and undoing it puts the word back`() {
        frapper("Hello")
        taperDansLeCorps("Hello", apres = 5_000) // nothing changed: no step
        repeat(3) { taperDansLeCorps(corps.text.dropLast(1)) }
        assertThat(corps.text).isEqualTo("He")
        annuler()
        assertThat(corps.text).isEqualTo("Hello")
    }

    @Test
    fun `redo does again what was undone, and a new change drops it`() {
        frapper("Hello")
        annuler()
        assertThat(historique.peutRetablir).isTrue()
        retablir()
        assertThat(corps.text).isEqualTo("Hello")
        assertThat(corps.selection).isEqualTo(TextRange(5))

        annuler()
        frapper("Bye")
        assertThat(historique.peutRetablir).isFalse()
        assertThat(retablir()).isNull()
    }

    @Test
    fun `a change in the middle is undone where it was`() {
        taperDansLeCorps("Hello world")
        val milieu = TextFieldValue("Hello big world", TextRange(9))
        historique.noter(Champ.CORPS, corps, milieu, instant + 5_000)
        corps = milieu
        annuler()
        assertThat(corps.text).isEqualTo("Hello world")
    }

    @Test
    fun `the title and the body share one history, each step back in its own field`() {
        frapper("Body")
        val nouveauTitre = TextFieldValue("Title", TextRange(5))
        historique.noter(Champ.TITRE, titre, nouveauTitre, instant + 5_000)
        titre = nouveauTitre

        annuler()
        assertThat(titre.text).isEmpty()
        assertThat(corps.text).isEqualTo("Body")
        annuler()
        assertThat(corps.text).isEmpty()
    }

    /** 🔴 A change the history never saw: undoing would remove the wrong characters — it forgets instead. */
    @Test
    fun `out of step, nothing is applied and the history is forgotten`() {
        frapper("Hello")
        corps = TextFieldValue("Something else entirely")
        assertThat(annuler()).isNull()
        assertThat(corps.text).isEqualTo("Something else entirely")
        assertThat(historique.peutAnnuler).isFalse()
    }

    @Test
    fun `forgetting leaves nothing to undo or redo`() {
        frapper("Hello")
        annuler()
        frapper("Hi")
        historique.oublier()
        assertThat(historique.peutAnnuler).isFalse()
        assertThat(historique.peutRetablir).isFalse()
    }

    @Test
    fun `the oldest steps go past the limit`() {
        val court = HistoriqueDEcriture(maximum = 2)
        var valeur = TextFieldValue()
        listOf("a", "a b", "a b c").forEachIndexed { i, texte ->
            val nouveau = TextFieldValue(texte, TextRange(texte.length))
            court.noter(Champ.CORPS, valeur, nouveau, i * 10_000L)
            valeur = nouveau
        }
        assertThat(court.annuler(TextFieldValue(), valeur)?.valeur?.text).isEqualTo("a b")
        assertThat(court.annuler(TextFieldValue(), TextFieldValue("a b"))?.valeur?.text).isEqualTo("a")
        assertThat(court.peutAnnuler).isFalse()
    }

    @Test
    fun `a selection moved alone is not a step`() {
        frapper("Hello")
        historique.noter(Champ.CORPS, corps, corps.copy(selection = TextRange(0)), instant + 5_000)
        annuler()
        assertThat(corps.text).isEmpty()
    }

    // ── The keyboard shortcuts of the body field ────────────────────────────────────────────────────

    @Test
    fun `Ctrl+Z undoes, Ctrl+Shift+Z and Ctrl+Y redo, nothing else does`() {
        assertThat(gesteDHistorique(KeyEvent.KEYCODE_Z, ctrl = true, shift = false)).isEqualTo(GesteDHistorique.ANNULER)
        assertThat(gesteDHistorique(KeyEvent.KEYCODE_Z, ctrl = true, shift = true)).isEqualTo(GesteDHistorique.RETABLIR)
        assertThat(
            gesteDHistorique(KeyEvent.KEYCODE_Y, ctrl = true, shift = false),
        ).isEqualTo(GesteDHistorique.RETABLIR)
        assertThat(gesteDHistorique(KeyEvent.KEYCODE_Z, ctrl = false, shift = false)).isNull()
        assertThat(gesteDHistorique(KeyEvent.KEYCODE_C, ctrl = true, shift = false)).isNull()
        assertThat(gesteDHistorique(KeyEvent.KEYCODE_Y, ctrl = true, shift = true)).isNull()
    }
}
