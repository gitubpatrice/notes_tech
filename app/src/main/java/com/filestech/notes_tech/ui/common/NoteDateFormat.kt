package com.filestech.notes_tech.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Le format de date des listes de notes.
 *
 * Portage de `ui/widgets/note_card.dart:38-47` : `dd MMM yyyy · HH:mm` en français,
 * `MMM d, yyyy · HH:mm` en anglais. Les deux motifs sont **relevés**, pas choisis — un format
 * différent serait un écart visible sur chaque ligne de chaque liste.
 *
 * ⚠️ **`HH` et jamais `hh`.** `hh` est l'heure sur douze sans indicateur : 21 h s'y affiche « 09:00 »
 * et devient indiscernable de 9 h du matin. Les deux lettres se ressemblent, le défaut ne se voit
 * pas avant 13 h, et un test écrit le matin passe.
 *
 * ⚠️ Le formateur est **mémoïsé sur la locale**. En construire un par ligne de liste alloue un objet
 * lourd à chaque recomposition, sur le chemin le plus chaud de l'application.
 */
@Composable
fun rememberNoteDateFormatter(): (Instant) -> String = rememberFormateur(jourSeul = false)

/** The day alone, as the lists write it without its time: a template's title (3.7.0, D-059). */
@Composable
fun rememberDayFormatter(): (Instant) -> String = rememberFormateur(jourSeul = true)

@Composable
private fun rememberFormateur(jourSeul: Boolean): (Instant) -> String {
    val configuration = LocalConfiguration.current
    val locale = ConfigurationCompat.firstLocale(configuration)
    return remember(locale, jourSeul) {
        // `format(Instant)` exige un fuseau : sans `withZone`, la mise en forme lève au premier
        // appel parce qu'un instant ne porte aucune notion de date locale.
        val formateur = formateurDeDate(locale, jourSeul).withZone(ZoneId.systemDefault())
        ({ instant: Instant -> formateur.format(instant) })
    }
}

/**
 * The formatter for [locale]: its language's pattern, or English for a language the app does not
 * speak — as the screens fall back to `values/`, and as notes_tech 2.0.9 does.
 *
 * ⚠️ It used to choose "English, or else French": a German screen got French-shaped dates, and a
 * Portuguese phone — English screens, the app speaking no Portuguese — French-shaped dates with
 * Portuguese months (found while adding German, Spanish and Italian, 2026-09-25).
 *
 * @param jourSeul the pattern's day, without ` · ` and the time after it.
 */
internal fun formateurDeDate(locale: Locale, jourSeul: Boolean = false): DateTimeFormatter {
    val cle = cleDeLangue(locale, MOTIFS_DE_DATE)
    val parlee = if (cle != null) locale else Locale.ENGLISH
    val motif = MOTIFS_DE_DATE.getValue(cle ?: "en")
    return DateTimeFormatter.ofPattern(if (jourSeul) motif.substringBefore(SEPARATEUR_DE_L_HEURE) else motif, parlee)
}

private const val SEPARATEUR_DE_L_HEURE = " · "

/**
 * The key of [motifs] that [locale] speaks, or null: its full tag, then its language alone, then any key
 * of the same language — "de-AT" → "de", "nl-BE" → "nl", "pt-PT" → "pt-BR".
 *
 * The last step follows Android's own choice of resources (7.0 and later): a phone in European
 * Portuguese, with no `values-pt`, is shown `values-pt-rBR` — Portuguese screens, so Portuguese dates.
 * A first version sent it to English, and so put English dates under Portuguese screens (i18n audit of
 * 3.6.0).
 */
internal fun cleDeLangue(locale: Locale, motifs: Map<String, String>): String? =
    locale.toLanguageTag().takeIf { it in motifs }
        ?: locale.language.takeIf { it in motifs }
        ?: motifs.keys.firstOrNull { Locale.forLanguageTag(it).language == locale.language }

/**
 * One pattern per language of the app (`LocalePreference.LANGUES`, checked by a test). French and
 * English are 2.0.9's; the others keep its order — day, month, year, 24-hour time.
 */
internal val MOTIFS_DE_DATE = mapOf(
    "fr" to "dd MMM yyyy · HH:mm",
    "en" to "MMM d, yyyy · HH:mm",
    "de" to "d. MMM yyyy · HH:mm",
    "es" to "d MMM yyyy · HH:mm",
    "it" to "d MMM yyyy · HH:mm",
    "pt-BR" to "d MMM yyyy · HH:mm",
    "nl" to "d MMM yyyy · HH:mm",
    "pl" to "d MMM yyyy · HH:mm",
)

/**
 * `Configuration.locales` n'existe qu'à partir de l'API 24 — le plancher exact du projet — mais
 * `getLocales()` y renvoie une liste possiblement vide sur certains appareils. Le repli sur
 * [Locale.getDefault] évite un `IndexOutOfBounds` sur un chemin d'affichage.
 */
internal object ConfigurationCompat {
    fun firstLocale(configuration: android.content.res.Configuration): Locale =
        configuration.locales.takeIf { !it.isEmpty }?.get(0) ?: Locale.getDefault()
}
