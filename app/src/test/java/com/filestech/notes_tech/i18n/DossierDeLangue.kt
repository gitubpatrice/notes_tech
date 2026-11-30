package com.filestech.notes_tech.i18n

/**
 * A language tag of `LocalePreference.LANGUES` as Android names its resource folders and AGP its
 * `localeFilters`: "pt-BR" → "pt-rBR" (`values-pt-rBR`, `raw-pt-rBR`); a tag without a region is unchanged.
 * Shared by the tests that look for a language's files, so that none builds "raw-pt-BR" (3.6.0).
 */
internal fun dossierDeLangue(langue: String): String = langue.replace(Regex("-([A-Z]{2})$"), "-r$1")
