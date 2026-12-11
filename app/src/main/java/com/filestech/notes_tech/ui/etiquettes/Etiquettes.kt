package com.filestech.notes_tech.ui.etiquettes

import com.filestech.notes_tech.domain.importation.LecteurMarkdown
import com.filestech.notes_tech.domain.model.Note
import java.text.Collator
import java.util.Locale

/**
 * **D-061 (3.7.0): the rules of a note's tags** — what a typed tag becomes, and what a list shows of them.
 * Pure, tested on the JVM (`EtiquettesTest`).
 *
 * - Stored comma-joined, unescaped (`TagCodec`, the format the published app wrote): a comma typed SEPARATES
 *   tags — "work, home" adds two —, as the import splits them.
 * - A leading `#` is dropped (`#work` is how many write a tag); spaces, tabs and line breaks inside fold to
 *   one space; at most [LecteurMarkdown.ETIQUETTE_MAX] characters, [LecteurMarkdown.ETIQUETTES_MAX] tags a
 *   note — the import's bounds.
 * - Told apart without case: "Work" is not added beside "work". The tags a note already has are never
 *   rewritten — an imported note may carry both, and keeps them.
 * - **Never on a vault note**: its tags would stay outside the vault's envelope, readable without its
 *   secret. The editor offers none there; and a sealed note's card hides its tags (2026-09-13), so no list
 *   shows, suggests, nor filters by, those it carries from before — an import ([visibles]).
 */
internal object Etiquettes {

    /**
     * [actuelles] with the tags typed in [saisie] — none, one, or several separated by commas — after them,
     * in the order typed. A tag the note has, whatever its case, is not added again.
     */
    fun ajouter(actuelles: List<String>, saisie: String): List<String> {
        val deja = actuelles.mapTo(HashSet()) { it.lowercase() }
        val nouvelles = saisie.split(',')
            .mapNotNull(::nettoyer)
            .distinctBy { it.lowercase() }
            .filter { it.lowercase() !in deja }
        return actuelles + nouvelles.take((LecteurMarkdown.ETIQUETTES_MAX - actuelles.size).coerceAtLeast(0))
    }

    fun retirer(actuelles: List<String>, etiquette: String): List<String> = actuelles.filterNot { it == etiquette }

    /** A typed tag as it is kept — `null` when nothing is left of it. */
    fun nettoyer(brute: String): String? = brute
        .replace(ESPACES, " ")
        .trim()
        .trimStart('#')
        .trim()
        .take(LecteurMarkdown.ETIQUETTE_MAX)
        .let { if (it.lastOrNull()?.isHighSurrogate() == true) it.dropLast(1) else it }
        .trim()
        .takeIf { it.isNotEmpty() }

    /** The tags [note] shows in a list: none for a sealed note, whose card hides them. */
    fun visibles(note: Note): List<String> = if (note.isLocked) emptyList() else note.tags

    /** Every tag [notes] show, once each whatever its case, in alphabetical order ([distinctes]). */
    fun enUsage(notes: List<Note>): List<String> = distinctes(notes.flatMap(::visibles))

    /**
     * [etiquettes] once each whatever its case — the first met kept as written —, in alphabetical order:
     * accents with their letter ("école" before "zèbre"), case aside.
     */
    fun distinctes(etiquettes: List<String>): List<String> {
        val ordre = Collator.getInstance(Locale.ROOT)
        return etiquettes.distinctBy { it.lowercase() }.sortedWith { a, b -> ordre.compare(a, b) }
    }

    /**
     * The tags of [enUsage] the note has not — once something is typed, those containing its last piece
     * (after its last comma) —, at most [SUGGESTIONS_MAX].
     */
    fun suggestions(enUsage: List<String>, actuelles: List<String>, saisie: String): List<String> {
        val deja = actuelles.mapTo(HashSet()) { it.lowercase() }
        val cherchee = nettoyer(saisie.substringAfterLast(','))
        return enUsage
            .filter { it.lowercase() !in deja && (cherchee == null || it.contains(cherchee, ignoreCase = true)) }
            .take(SUGGESTIONS_MAX)
    }

    /**
     * What [saisie] becomes when [etiquette] is tapped among the suggestions: it stands for the piece being
     * typed; the pieces before it, already separated by commas, are added with it.
     */
    fun completer(saisie: String, etiquette: String): String = saisie.substringBeforeLast(',', "") + "," + etiquette

    const val SUGGESTIONS_MAX = 20

    /** Spaces, tabs, line breaks and other control characters, folded to one space. */
    private val ESPACES = Regex("[\\s\\p{Cc}]+")
}

/** The notes showing [filtre] among their tags (D-061), whatever its case — every note for `null`. */
internal fun List<Note>.delEtiquette(filtre: String?): List<Note> = if (filtre == null) {
    this
} else {
    filter { note -> Etiquettes.visibles(note).any { it.equals(filtre, ignoreCase = true) } }
}
