package com.filestech.notes_tech.data.sauvegarde

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import java.util.Locale

/**
 * The name offered to the picker (3.8.0): Nextcloud's provider hands back the document that already
 * has the name, so two backups of one day must not share it.
 */
class NomDeSauvegardeTest {

    @Test
    fun `the name holds the date and the time, to the second`() {
        assertThat(SauvegardeChiffree.nomPropose(LocalDateTime.of(2026, 12, 22, 9, 5, 7)))
            .isEqualTo("notes-tech-2026-12-22-090507.ntbackup")
    }

    @Test
    fun `two backups of one day get two names, in the order they were made`() {
        val matin = SauvegardeChiffree.nomPropose(LocalDateTime.of(2026, 12, 22, 9, 5, 7))
        val soir = SauvegardeChiffree.nomPropose(LocalDateTime.of(2026, 12, 22, 21, 0, 0))

        assertThat(matin).isNotEqualTo(soir)
        // A folder sorted by name lists them by date: the hour is on 24, padded.
        assertThat(matin).isLessThan(soir)
    }

    @Test
    fun `the digits stay Latin whatever the phone's language`() {
        val avant = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("ar-EG-u-nu-arab"))
            assertThat(SauvegardeChiffree.nomPropose(LocalDateTime.of(2026, 12, 22, 9, 5, 7)))
                .isEqualTo("notes-tech-2026-12-22-090507.ntbackup")
        } finally {
            Locale.setDefault(avant)
        }
    }
}
