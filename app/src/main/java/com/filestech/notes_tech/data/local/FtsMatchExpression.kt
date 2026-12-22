package com.filestech.notes_tech.data.local

import com.filestech.notes_tech.core.text.DartTextSemantics

/**
 * Transforme une saisie utilisateur libre en expression `MATCH` valide pour FTS5.
 *
 * ## Portage **à l'identique** de `_buildFtsMatch` (`notes_tech/lib/data/db/notes_dao.dart:485`)
 *
 * Ce n'est pas une réécriture améliorée : c'est une transposition. Une recherche qui ne rend pas
 * les mêmes résultats que l'application publiée est une régression, même si l'algorithme retenu se
 * défend dans l'absolu.
 *
 * ### Ce que fait l'algorithme, et pourquoi
 *
 * 1. **Découpage sur les espaces uniquement.** Chaque terme reste entier, apostrophes et
 *    ponctuation comprises.
 * 2. **Chaque terme est mis entre guillemets**, guillemets internes doublés. FTS5 le traite alors
 *    comme une phrase littérale : `NEAR` cesse d'être un mot-clé, `-` un opérateur de négation, et
 *    une parenthèse déséquilibrée ne fait plus lever de `SQLiteException`.
 * 3. **Seul le DERNIER terme reçoit `*`**, et seulement s'il est entièrement alphanumérique. C'est
 *    celui que l'utilisateur est en train de taper ; les précédents sont des mots achevés.
 * 4. **Seul écart voulu (3.8.0, polonais)** : un terme alphanumérique qui contient `l` ou `ł` est
 *    cherché sous ses deux écritures, voir [spellingsWithLOrBarredL]. Une saisie sans ces lettres
 *    rend toujours l'expression de l'application Flutter.
 *
 * ### La faute que ce fichier a d'abord commise
 *
 * Une première version découpait sur **tout ce qui n'est ni lettre ni chiffre** et préfixait
 * **chaque** terme. `l'été` devenait alors `"l"* "été"*` : deux termes au lieu d'un, dont `"l"*`
 * qui rattrape presque toutes les notes d'un corpus français. Ce n'était pas une erreur visible —
 * c'était une recherche silencieusement fausse, et seulement en français.
 *
 * Relevé par l'audit `data-room` du 2026-08-13, par comparaison avec le vrai code Flutter. Ni la
 * relecture Gemini ni la relecture GPT ne pouvaient le voir : elles n'avaient pas la source
 * d'origine sous les yeux.
 *
 * Extrait de son DAO pour être testable sur la JVM — c'est la logique la plus piégeuse de la
 * couche, et la faire dépendre d'un appareil pour être vérifiée serait le mauvais arbitrage.
 */
internal object FtsMatchExpression {

    /**
     * ⚠️ **`\s` ne suffit pas** : en Java il ne couvre que l'ASCII (`[ \t\n\x0B\f\r]`), alors que
     * le `RegExp(r'\s+')` de Dart suit ECMAScript et englobe les espaces Unicode.
     *
     * La divergence n'est pas théorique en français : l'espace fine insécable **U+202F** est ce que
     * produisent les claviers et les correcteurs devant `: ; ! ?`, et elle voyage par copier-coller.
     * Avec `\s` seul, `réunion budget` resterait **un seul terme** côté Kotlin là où Flutter en
     * fait deux — deux applications qui ne rendent pas les mêmes résultats pour la même saisie.
     *
     * La définition vit désormais dans [DartTextSemantics], partagée avec la normalisation des
     * titres. Elle y était d'abord recopiée : deux exemplaires d'une même règle d'appariement, dont
     * l'un pouvait dériver sans que rien ne le signale.
     *
     * Relevé par la relecture des correctifs (GPT-5.2, 2026-08-13), factorisé le lendemain.
     */
    private val WHITESPACE = DartTextSemantics.WHITESPACE

    /**
     * FTS5 n'accepte le suffixe `*` que derrière un terme alphanumérique.
     *
     * `\p{L}` et `\p{N}` sont les catégories Unicode : « été » et « 2025 » passent, « C++ » et
     * « l'été » non — ceux-là sont cherchés sans préfixe, ce qui reste juste.
     */
    private val PREFIXABLE = Regex("^[\\p{L}\\p{N}]+$")

    /**
     * Rend l'expression `MATCH`, ou `null` si la saisie ne contient aucun terme.
     *
     * `null` et non une chaîne vide : une chaîne vide passée à `MATCH` est elle-même une erreur de
     * syntaxe. Le type oblige donc l'appelant à court-circuiter la requête, au lieu de le lui
     * rappeler.
     */
    fun from(rawInput: String): String? {
        val cleaned = rawInput.trim()
        if (cleaned.isEmpty()) return null

        val tokens = cleaned
            .split(WHITESPACE)
            .filter { it.isNotEmpty() }
            .map { it.replace("\"", "\"\"") }
        if (tokens.isEmpty()) return null

        val terms = tokens.mapIndexed { index, token ->
            val alphanumeric = PREFIXABLE.matches(token)
            val suffix = if (index == tokens.lastIndex && alphanumeric) "*" else ""
            val spellings = if (alphanumeric) spellingsWithLOrBarredL(token) else listOf(token)
            if (spellings.size == 1) {
                "\"$token\"$suffix"
            } else {
                spellings.joinToString(" OR ", prefix = "(", postfix = ")") { "\"$it\"$suffix" }
            }
        }
        // ⚠️ FTS5 reads a space as AND between two phrases only: `"a" ("b" OR "c")` is a syntax error,
        // `"a" AND ("b" OR "c")` is not. Same meaning, so a search without a group keeps its space.
        return terms.joinToString(if (terms.any { it.startsWith("(") }) " AND " else " ")
    }

    /**
     * Every spelling of [token] with each `l` written `ł` or the other way round, [token] itself first
     * (3.8.0, Polish).
     *
     * ⚠️ **`remove_diacritics 2` folds `ó`, `ź`, `ę`, `ż`, but not `ł`**: for Unicode, `ł` is a letter of
     * its own, not an `l` with an accent. "lodz" then missed "Łódź" and "zolw" missed "żółw", while
     * "ges" found "gęś" — and a phone without a Polish keyboard types `l`. Agenda folds `ł` the same way
     * (`SearchText.kt`). Changing the tokenizer is ruled out ([UnmanagedSchema]: the index would have to
     * be rebuilt in every user's database), so the query asks for both spellings instead.
     *
     * Letters and digits only, as the prefix rule: "l'été" stays the single phrase it was. Past
     * [MAX_LETTERS_L] such letters, the word is searched as typed — 2⁴ = 16 spellings at most, and a word
     * with more `l` in it is rare enough not to pay for the rest.
     */
    private fun spellingsWithLOrBarredL(token: String): List<String> {
        val positions = token.indices.filter { token[it] in L_OR_BARRED_L }
        if (positions.isEmpty() || positions.size > MAX_LETTERS_L) return listOf(token)
        return (0 until (1 shl positions.size)).map { mask ->
            val letters = token.toCharArray()
            positions.forEachIndexed { bit, at ->
                if (mask and (1 shl bit) != 0) letters[at] = otherSpelling(letters[at])
            }
            String(letters)
        }
    }

    /** `l` or `L` becomes `ł`, `ł` or `Ł` becomes `l`: the index ignores the case. */
    private fun otherSpelling(letter: Char): Char = if (letter == 'l' || letter == 'L') 'ł' else 'l'

    private const val L_OR_BARRED_L = "lLłŁ"
    private const val MAX_LETTERS_L = 4
}
