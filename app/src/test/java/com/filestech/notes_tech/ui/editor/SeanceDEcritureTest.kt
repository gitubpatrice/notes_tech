package com.filestech.notes_tech.ui.editor

import com.filestech.notes_tech.ui.editor.SeanceDEcriture.Etat
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant

/** D-057 (3.7.0): what a writing session leaves in the versions — and what a restore keeps first. */
@DisplayName("Séance d'écriture")
class SeanceDEcritureTest {

    private val seance = SeanceDEcriture()

    private fun etat(texte: String, secondes: Long = 0) = Etat("Title", texte, Instant.ofEpochSecond(secondes))

    @Test
    fun `nothing loaded, nothing recorded`() {
        assertThat(seance.clore(etat("A"))).isNull()
        assertThat(seance.avantRestauration(etat("A"))).isEmpty()
    }

    @Test
    fun `a session that changed nothing records nothing`() {
        seance.commencer(etat("A", 1))
        assertThat(seance.clore(etat("A", 9))).isNull()
    }

    @Test
    fun `a session that changed the text records the text it started from`() {
        seance.commencer(etat("A", 1))
        assertThat(seance.clore(etat("B", 9))).isEqualTo(etat("A", 1))
    }

    @Test
    fun `the next session starts from where the last one ended`() {
        seance.commencer(etat("A", 1))
        seance.clore(etat("B", 9))
        // Leaving twice — the screen closed, then the app stopped — records once.
        assertThat(seance.clore(etat("B", 10))).isNull()
        assertThat(seance.clore(etat("C", 20))).isEqualTo(etat("B", 9))
    }

    @Test
    fun `a title changed alone is a change`() {
        seance.commencer(etat("A", 1))
        assertThat(seance.clore(Etat("Other", "A", Instant.ofEpochSecond(9)))).isEqualTo(etat("A", 1))
    }

    @Test
    fun `a restore after writing keeps the session's start, then the current text`() {
        seance.commencer(etat("A", 1))
        assertThat(seance.avantRestauration(etat("B", 9))).containsExactly(etat("A", 1), etat("B", 9)).inOrder()
    }

    @Test
    fun `a restore without writing keeps the current text once`() {
        seance.commencer(etat("A", 1))
        assertThat(seance.avantRestauration(etat("A", 9))).containsExactly(etat("A", 1))
    }

    @Test
    fun `a restore whose recording failed leaves the session as it was`() {
        seance.commencer(etat("A", 1))
        seance.avantRestauration(etat("B", 9))
        // Not restored: the session's end still records where it started.
        assertThat(seance.clore(etat("B", 10))).isEqualTo(etat("A", 1))
    }

    @Test
    fun `a restore after writing over a restored version keeps the current text only`() {
        seance.commencer(etat("A", 1))
        seance.apresRestauration(etat("V", 0))
        assertThat(seance.avantRestauration(etat("W", 9))).containsExactly(etat("W", 9))
    }

    @Test
    fun `the version restored is not recorded again at the session's end`() {
        seance.commencer(etat("A", 1))
        seance.avantRestauration(etat("A", 9))
        seance.apresRestauration(etat("V", 0))
        assertThat(seance.clore(etat("V", 30))).isNull()
        // Written over afterwards: the version is among the versions already — nothing to record.
        assertThat(seance.clore(etat("W", 40))).isNull()
        // And the session after that records W, which is nowhere else.
        assertThat(seance.clore(etat("X", 50))).isEqualTo(etat("W", 40))
    }

    @Test
    fun `two restores in a row record nothing in between`() {
        seance.commencer(etat("A", 1))
        seance.avantRestauration(etat("A", 9))
        seance.apresRestauration(etat("V", 0))
        assertThat(seance.avantRestauration(etat("V", 12))).isEmpty()
    }

    @Test
    fun `forgotten, the session records nothing`() {
        seance.commencer(etat("A", 1))
        seance.oublier()
        assertThat(seance.clore(etat("B", 9))).isNull()
    }
}
