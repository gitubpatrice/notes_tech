package com.filestech.notes_tech.ui.common

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale

/**
 * The date of the note lists, per language (`formateurDeDate`).
 *
 * The JVM's month abbreviations are not Android's, so the SHAPE is checked, not the month: the day
 * with or without its zero, the German dot, the 24-hour time — and English for a language the app
 * does not speak, as its screens fall back to English. Before, anything but English got French.
 */
class FormatDesDatesTest {

    @Test
    @DisplayName("chaque langue de l'application a la forme de date de sa langue")
    fun chaque_langue_a_sa_forme() {
        assertThat(date(Locale.FRENCH)).startsWith("05 ")
        assertThat(date(Locale.ENGLISH)).endsWith(" 5, 2026 · 19:30")
        assertThat(date(Locale.GERMAN)).startsWith("5. ")
        assertThat(date(Locale.forLanguageTag("es"))).startsWith("5 ")
        assertThat(date(Locale.ITALIAN)).startsWith("5 ")
        assertThat(date(Locale.forLanguageTag("pt-BR"))).startsWith("5 set")
        assertThat(date(Locale.forLanguageTag("nl"))).startsWith("5 sep")
        assertThat(date(Locale.forLanguageTag("pl"))).startsWith("5 wrz")
        val autres = listOf("fr", "de", "es", "it", "pt-BR", "nl", "pl").map(Locale::forLanguageTag)
        for (langue in autres) {
            assertWithMessage(langue.toLanguageTag()).that(date(langue)).endsWith(" 2026 · 19:30")
        }
    }

    /** Dutch from Belgium is Dutch: the language matches, as for German above. */
    @Test
    @DisplayName("le neerlandais de Belgique garde la forme neerlandaise")
    fun le_neerlandais_de_belgique() {
        assertThat(date(Locale.forLanguageTag("nl-BE"))).isEqualTo(date(Locale.forLanguageTag("nl")))
    }

    /** A region does not change the language: Swiss German is German. */
    @Test
    @DisplayName("une region garde la forme de sa langue")
    fun une_region_garde_sa_langue() {
        assertThat(date(Locale.forLanguageTag("de-CH"))).startsWith("5. ")
    }

    /**
     * A phone in European Portuguese: Android shows it `values-pt-rBR`, there being no `values-pt`, so its
     * dates are Portuguese too — not English ones under Portuguese screens, as a first version of 3.6.0 did.
     */
    @Test
    @DisplayName("le portugais du Portugal prend la forme portugaise, comme ses ecrans")
    fun le_portugais_du_portugal_parle_portugais() {
        assertThat(date(Locale.forLanguageTag("pt-PT"))).startsWith("5 set")
        assertThat(date(Locale.forLanguageTag("pt"))).startsWith("5 set")
    }

    /** Japanese, which the app does not speak: English screens, English dates. */
    @Test
    @DisplayName("une langue que l'application ne parle pas retombe sur l'anglais, comme les ecrans")
    fun une_langue_inconnue_retombe_sur_l_anglais() {
        assertThat(date(Locale.forLanguageTag("ja"))).isEqualTo(date(Locale.ENGLISH))
    }

    /** D-059 (3.7.0): a template's title takes the day as the lists write it, without the time. */
    @Test
    @DisplayName("le jour seul est la date des listes sans son heure")
    fun le_jour_seul() {
        for (langue in listOf("en", "fr", "de", "es", "it", "pt-BR", "nl", "pl", "ja").map(Locale::forLanguageTag)) {
            val jour = formateurDeDate(langue, jourSeul = true).withZone(ZoneOffset.UTC).format(INSTANT)
            assertWithMessage(langue.toLanguageTag()).that(date(langue)).isEqualTo("$jour · 19:30")
        }
    }

    private fun date(locale: Locale): String = formateurDeDate(locale).withZone(ZoneOffset.UTC).format(INSTANT)

    private companion object {
        /** The 5th: a day of one digit tells "d" from "dd". 19:30: a 12-hour clock would say 07:30. */
        val INSTANT: Instant = Instant.parse("2026-09-05T19:30:00Z")
    }
}
