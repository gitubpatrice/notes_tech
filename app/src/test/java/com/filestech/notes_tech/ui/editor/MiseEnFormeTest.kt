package com.filestech.notes_tech.ui.editor

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

/**
 * D-058 (3.7.0): the formatting bar. Written as [ListesDeMarkdownTest] is — the text the user sees, `|` the
 * cursor, `«` and `»` the ends of a selection —, so that an offset wrong by one fails with the text it made.
 */
@DisplayName("Barre de mise en forme")
class MiseEnFormeTest {

    @Nested
    @DisplayName("Gras et italique sur une sélection")
    inner class Selection {

        @Test
        fun `the selection is wrapped, and stays on the same text`() {
            assertThat(gras("un «mot» ici")).isEqualTo("un **«mot»** ici")
            assertThat(italique("un «mot» ici")).isEqualTo("un *«mot»* ici")
        }

        @Test
        fun `a second press unwraps it, the marks outside the selection or in it`() {
            assertThat(gras("un **«mot»** ici")).isEqualTo("un «mot» ici")
            assertThat(gras("un «**mot**» ici")).isEqualTo("un «mot» ici")
            assertThat(italique("un *«mot»* ici")).isEqualTo("un «mot» ici")
        }

        @Test
        fun `the spaces at its ends stay out of the marks`() {
            // `** mot **` is no emphasis in CommonMark.
            assertThat(gras("un« mot »ici")).isEqualTo("un« **mot** »ici")
        }

        @Test
        fun `spaces alone are left as they are`() {
            assertThat(gras("un« »mot")).isEqualTo("un« »mot")
        }

        @Test
        fun `line by line, after each line's marker or heading`() {
            assertThat(gras("«- un\n- deux»")).isEqualTo("«- **un**\n- **deux»**")
            assertThat(gras("«- [ ] lait»")).isEqualTo("«- [ ] **lait»**")
            assertThat(gras("# «Titre»")).isEqualTo("# **«Titre»**")
            // The blank line left out; the selection stays inside the marks, as on one line.
            assertThat(gras("«un\n\ndeux»")).isEqualTo("**«un**\n\n**deux»**")
        }

        @Test
        fun `italic inside a word is written with a star, which CommonMark reads there`() {
            assertThat(italique("m«ot»")).isEqualTo("m*«ot»*")
            assertThat(gras("m«ot»")).isEqualTo("m**«ot»**")
        }

        @Test
        fun `bold and italic stack, and each comes off alone`() {
            val grasEtItalique = italique(gras("«mot»"))
            assertThat(grasEtItalique).isEqualTo("***«mot»***")
            assertThat(gras(grasEtItalique)).isEqualTo("*«mot»*")
            assertThat(italique(grasEtItalique)).isEqualTo("**«mot»**")
        }

        @Test
        fun `marks the user typed are read too`() {
            assertThat(italique("_«mot»_")).isEqualTo("«mot»")
            assertThat(gras("__«mot»__")).isEqualTo("«mot»")
            // Bold around an italic of underscores: found past that layer.
            assertThat(gras("**_«mot»_**")).isEqualTo("_«mot»_")
            assertThat(gras("_**«mot»**_")).isEqualTo("_«mot»_")
        }

        @Test
        fun `bold is not italic, nor italic bold`() {
            assertThat(italique("**«mot»**")).isEqualTo("***«mot»***")
            assertThat(gras("*«mot»*")).isEqualTo("***«mot»***")
        }

        @Test
        fun `lines already wrapped and lines not, the others are wrapped and none undone`() {
            assertThat(gras("«**un**\ndeux»")).isEqualTo("«**un**\n**deux»**")
        }
    }

    @Nested
    @DisplayName("Gras et italique au curseur")
    inner class Curseur {

        @Test
        fun `inside a word, the word`() {
            assertThat(gras("un m|ot ici")).isEqualTo("un **m|ot** ici")
            assertThat(italique("un m|ot ici")).isEqualTo("un *m|ot* ici")
        }

        @Test
        fun `at the end of a word just typed, the word, and the cursor goes on after it`() {
            assertThat(gras("mot| suivant")).isEqualTo("**mot**| suivant")
            assertThat(gras("|mot")).isEqualTo("|**mot**")
        }

        @Test
        fun `touching the marks around a word, the word comes out of them`() {
            assertThat(gras("**mot**| suivant")).isEqualTo("mot| suivant")
            assertThat(gras("|**mot**")).isEqualTo("|mot")
            assertThat(gras("**m|ot**")).isEqualTo("m|ot")
        }

        @Test
        fun `with no word, an empty pair to type in, which a second press takes back`() {
            assertThat(gras("un |")).isEqualTo("un **|**")
            assertThat(gras("un **|**")).isEqualTo("un |")
            assertThat(italique("|")).isEqualTo("*|*")
            assertThat(italique("*|*")).isEqualTo("|")
        }

        @Test
        fun `right before the marks it is writing in, the cursor leaves them, the text unchanged`() {
            assertThat(gras("un **gras|**")).isEqualTo("un **gras**|")
            assertThat(gras("**deux mots|** et")).isEqualTo("**deux mots**| et")
            assertThat(italique("un *penché|*")).isEqualTo("un *penché*|")
            // Not italic marks: italic wraps the word, inside the bold.
            assertThat(italique("un **gras|**")).isEqualTo("un ***gras*|**")
        }

        @Test
        fun `in a line's marker, from where its text starts`() {
            assertThat(gras("|- lait")).isEqualTo("- |**lait**")
            assertThat(gras("1|. lait")).isEqualTo("1. |**lait**")
        }
    }

    @Nested
    @DisplayName("Titres")
    inner class Titres {

        @Test
        fun `one press, then the next levels, then plain again`() {
            assertThat(titre("Ti|tre")).isEqualTo("# Ti|tre")
            assertThat(titre("# Ti|tre")).isEqualTo("## Ti|tre")
            assertThat(titre("## Ti|tre")).isEqualTo("### Ti|tre")
            assertThat(titre("### Ti|tre")).isEqualTo("Ti|tre")
            assertThat(titre("#### Ti|tre")).isEqualTo("Ti|tre")
        }

        @Test
        fun `a blank line gets the marker, the cursor after it`() {
            assertThat(titre("|")).isEqualTo("# |")
        }

        @Test
        fun `after a list marker or a quote`() {
            assertThat(titre("- Ti|tre")).isEqualTo("- # Ti|tre")
            assertThat(titre("> Ti|tre")).isEqualTo("> # Ti|tre")
        }

        @Test
        fun `the first line decides the level of all`() {
            assertThat(titre("«# a\nb»")).isEqualTo("## «a\n## b»")
        }

        @Test
        fun `a hashtag is not a heading`() {
            assertThat(titre("#tag|")).isEqualTo("# #tag|")
        }
    }

    @Nested
    @DisplayName("Listes")
    inner class Listes {

        @Test
        fun `a bullet is added, or taken off`() {
            assertThat(liste("la|it")).isEqualTo("- la|it")
            assertThat(liste("- la|it")).isEqualTo("la|it")
            assertThat(liste("> |")).isEqualTo("> - |")
        }

        @Test
        fun `on a selection, to the lines with none, until all have one`() {
            assertThat(liste("«a\nb»")).isEqualTo("«- a\n- b»")
            assertThat(liste("«- a\nb»")).isEqualTo("«- a\n- b»")
            assertThat(liste("«1. [x] a\n- b»")).isEqualTo("«a\nb»")
        }

        @Test
        fun `the checklist button is the menu's rule`() {
            assertThat(appliquer(GesteDeMiseEnForme.CASE, "Lai|t")).isEqualTo("- [ ] Lai|t")
        }
    }

    private fun gras(texte: String) = appliquer(GesteDeMiseEnForme.GRAS, texte)

    private fun italique(texte: String) = appliquer(GesteDeMiseEnForme.ITALIQUE, texte)

    private fun titre(texte: String) = appliquer(GesteDeMiseEnForme.TITRE, texte)

    private fun liste(texte: String) = appliquer(GesteDeMiseEnForme.LISTE, texte)

    private fun appliquer(geste: GesteDeMiseEnForme, texte: String): String =
        rendu(MiseEnForme.appliquer(geste, valeur(texte)))

    /** `|` is the cursor; `«` and `»` the ends of a selection. */
    private fun valeur(texte: String): TextFieldValue {
        val curseur = texte.indexOf('|')
        if (curseur >= 0) return TextFieldValue(texte.removeRange(curseur, curseur + 1), TextRange(curseur))
        val debut = texte.indexOf('«')
        val fin = texte.indexOf('»') - 1
        return TextFieldValue(texte.replace("«", "").replace("»", ""), TextRange(debut, fin))
    }

    private fun rendu(valeur: TextFieldValue): String {
        val selection = valeur.selection
        if (selection.collapsed) {
            return StringBuilder(valeur.text).insert(selection.start, '|').toString()
        }
        return StringBuilder(valeur.text).insert(selection.max, '»').insert(selection.min, '«').toString()
    }
}
