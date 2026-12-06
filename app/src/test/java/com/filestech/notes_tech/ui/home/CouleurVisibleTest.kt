package com.filestech.notes_tech.ui.home

import com.filestech.notes_tech.domain.model.EncryptedBody
import com.filestech.notes_tech.domain.model.Note
import com.filestech.notes_tech.domain.model.NoteColor
import com.filestech.notes_tech.security.vault.MalformedVaultDataException
import com.filestech.notes_tech.security.vault.VaultSessionClosedException
import com.filestech.notes_tech.security.vault.WrongSecretException
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant

/**
 * Option A (Patrice, 2026-10-10): a sealed note shows its colour only while its vault is open. Its card
 * hides its title, excerpt and tags; a colour shown with the vault closed would say what they hide.
 */
@DisplayName("Couleur visible dans une liste")
class CouleurVisibleTest {

    @Test
    fun `an ordinary note shows its colour, vault or not`() {
        assertThat(note(scellee = false).couleurVisible(emptySet())).isEqualTo(NoteColor.GREEN)
    }

    @Test
    fun `a sealed note hides its colour while its vault is closed`() {
        assertThat(note(scellee = true).couleurVisible(emptySet())).isNull()
        assertThat(note(scellee = true).couleurVisible(setOf("un-autre-coffre"))).isNull()
    }

    @Test
    fun `a sealed note shows its colour while its vault is open`() {
        assertThat(note(scellee = true).couleurVisible(setOf(COFFRE))).isEqualTo(NoteColor.GREEN)
    }

    @Test
    fun `no colour stays no colour`() {
        assertThat(note(scellee = false, couleur = null).couleurVisible(setOf(COFFRE))).isNull()
    }

    // ── The colour filter (3.7.0, D-053) ────────────────────────────────────────────────────────────

    @Test
    fun `no filter keeps every note`() {
        val notes = listOf(note(scellee = false), note(scellee = true, id = "n2"), note(false, null, "n3"))
        assertThat(notes.deLaCouleur(null, emptySet())).isEqualTo(notes)
    }

    @Test
    fun `a filter keeps the notes of its colour, and only them`() {
        val verte = note(scellee = false)
        val bleue = note(scellee = false, couleur = NoteColor.BLUE, id = "n2")
        val sansCouleur = note(scellee = false, couleur = null, id = "n3")
        assertThat(listOf(verte, bleue, sansCouleur).deLaCouleur(NoteColor.GREEN, emptySet())).containsExactly(verte)
    }

    /** The filter must not say what the card hides: a closed vault's green note is not listed under green. */
    @Test
    fun `a closed vault's note is never listed under its colour, an open one's is`() {
        val scellee = note(scellee = true)
        assertThat(listOf(scellee).deLaCouleur(NoteColor.GREEN, emptySet())).isEmpty()
        assertThat(listOf(scellee).deLaCouleur(NoteColor.GREEN, setOf(COFFRE))).containsExactly(scellee)
    }

    // ── The titles of an open vault (3.7.0, D-055) ──────────────────────────────────────────────────

    @Test
    fun `only the sealed notes of an OPEN vault get their title`() = runTest {
        val ouverte = note(scellee = true, id = "ouverte")
        val fermee = note(scellee = true, id = "fermee").copy(folderId = "un-autre-coffre")
        val claire = note(scellee = false, id = "claire")
        val titres = titresAMontrer(listOf(ouverte, fermee, claire), setOf(COFFRE)) { "Titre de ${it.id}" }
        assertThat(titres).containsExactly("ouverte", "Titre de ouverte")
    }

    @Test
    fun `a vault closed meanwhile, or an empty title, keeps the note locked`() = runTest {
        val fermeeEntreTemps = note(scellee = true, id = "a")
        val sansTitre = note(scellee = true, id = "b")
        val titres = titresAMontrer(listOf(fermeeEntreTemps, sansTitre), setOf(COFFRE)) {
            if (it.id == "a") throw VaultSessionClosedException(COFFRE) else " "
        }
        assertThat(titres).isEmpty()
    }

    /**
     * 3-axis audit, 2026-12-06, H1: a blob that does not open comes as a `VaultException` — wrong tag, or
     * damaged — never as a `GeneralSecurityException`. One such note stays locked; the others keep their title.
     */
    @Test
    fun `a blob that does not open keeps that note locked, not the whole list`() = runTest {
        val abimee = note(scellee = true, id = "abimee")
        val tronquee = note(scellee = true, id = "tronquee")
        val saine = note(scellee = true, id = "saine")
        val titres = titresAMontrer(listOf(abimee, tronquee, saine), setOf(COFFRE)) {
            when (it.id) {
                "abimee" -> throw WrongSecretException()
                "tronquee" -> throw MalformedVaultDataException("blob trop court")
                else -> "Titre sain"
            }
        }
        assertThat(titres).containsExactly("saine", "Titre sain")
    }

    @Test
    fun `no open vault, nothing to decrypt`() = runTest {
        var appels = 0
        titresAMontrer(listOf(note(scellee = true)), emptySet()) {
            appels++
            "x"
        }
        assertThat(appels).isEqualTo(0)
    }

    private fun note(scellee: Boolean, couleur: NoteColor? = NoteColor.GREEN, id: String = "n1") = Note(
        id = id,
        title = if (scellee) "" else "Titre",
        content = if (scellee) "" else "corps",
        folderId = COFFRE,
        tags = emptyList(),
        pinned = false,
        favorite = false,
        archived = false,
        trashedAt = null,
        createdAt = INSTANT,
        updatedAt = INSTANT,
        encrypted = if (scellee) EncryptedBody(ByteArray(32)) else null,
        encVersion = if (scellee) 2 else 1,
        color = couleur,
    )

    private companion object {
        const val COFFRE = "coffre"
        val INSTANT: Instant = Instant.ofEpochMilli(1_760_000_000_000L)
    }
}
