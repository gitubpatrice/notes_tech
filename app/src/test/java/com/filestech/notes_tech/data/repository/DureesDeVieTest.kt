package com.filestech.notes_tech.data.repository

import com.filestech.notes_tech.data.local.DatabaseProvider
import com.filestech.notes_tech.data.local.NotesDatabase
import com.filestech.notes_tech.data.local.dao.NoteVersionDao
import com.filestech.notes_tech.data.local.dao.NoteWriteDao
import com.filestech.notes_tech.data.local.purgerLeJournal
import com.filestech.notes_tech.domain.model.DureeDeVie
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

/** What a lifetime writes (D-043, 3.4.0) — the purge itself runs on a real base in `MigrationVersDixTest`. */
@DisplayName("Durées de vie")
class DureesDeVieTest {

    private val maintenant = Instant.parse("2026-11-09T20:00:00Z")
    private val ecriture = mockk<NoteWriteDao>()
    private val versions = mockk<NoteVersionDao>()
    private lateinit var base: NotesDatabase
    private lateinit var durees: DureesDeVie

    @BeforeEach
    fun setUp() {
        base = mockk {
            every { noteWriteDao() } returns ecriture
            every { noteVersionDao() } returns versions
        }
        coEvery { versions.deleteForNote(any()) } returns 0
        // The checkpoint itself runs on a real base (`EffacementDansLaBaseTest`): here, whether it is asked.
        mockkStatic("com.filestech.notes_tech.data.local.JournalDeLaBaseKt")
        coEvery { base.purgerLeJournal() } returns true
        val bases = mockk<DatabaseProvider> { coEvery { get() } returns base }
        coEvery { ecriture.updateLifetime(any(), any(), any()) } returns 1
        coEvery { ecriture.deleteExpired(any()) } returns 2
        durees = DureesDeVie(bases, Clock.fixed(maintenant, ZoneOffset.UTC))
    }

    @Test
    fun `a duration counts from now, without the reading flag`() = runTest {
        assertThat(durees.poser("n", DureeDeVie.UNE_HEURE)).isTrue()
        durees.poser("n", DureeDeVie.TRENTE_JOURS)

        coVerify { ecriture.updateLifetime("n", maintenant.plus(Duration.ofHours(1)).toEpochMilli(), false) }
        coVerify { ecriture.updateLifetime("n", maintenant.plus(Duration.ofDays(30)).toEpochMilli(), false) }
    }

    @Test
    fun `after reading has no date, only its flag`() = runTest {
        durees.poser("n", DureeDeVie.APRES_LECTURE)

        coVerify { ecriture.updateLifetime("n", null, true) }
    }

    /** D-057 (3.7.0): what is to vanish keeps no copy — a lifetime set erases the earlier versions. */
    @Test
    fun `a lifetime set erases the note's versions, and cleans the base of them`() = runTest {
        coEvery { versions.deleteForNote("n") } returns 3

        durees.poser("n", DureeDeVie.APRES_LECTURE)

        coVerify(exactly = 1) { versions.deleteForNote("n") }
        coVerify(exactly = 1) { base.purgerLeJournal() }
    }

    @Test
    fun `none keeps the versions`() = runTest {
        durees.poser("n", null)

        coVerify(exactly = 0) { versions.deleteForNote(any()) }
    }

    @Test
    fun `none clears both`() = runTest {
        durees.poser("n", null)

        coVerify { ecriture.updateLifetime("n", null, false) }
    }

    @Test
    fun `the purge erases what is over at now, and says how many`() = runTest {
        assertThat(durees.purger()).isEqualTo(2)

        coVerify { ecriture.deleteExpired(maintenant.toEpochMilli()) }
        // Audit 2026-12-06, P-3: the erased rows' old images leave the base's files too.
        coVerify(exactly = 1) { base.purgerLeJournal() }
    }

    @Test
    fun `nothing erased, no checkpoint`() = runTest {
        coEvery { ecriture.deleteExpired(any()) } returns 0

        assertThat(durees.purger()).isEqualTo(0)
        coVerify(exactly = 0) { base.purgerLeJournal() }
    }

    @Test
    fun `an unknown note is not written`() = runTest {
        coEvery { ecriture.updateLifetime("absente", any(), any()) } returns 0

        assertThat(durees.poser("absente", DureeDeVie.UN_JOUR)).isFalse()
    }
}
