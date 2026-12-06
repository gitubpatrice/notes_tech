package com.filestech.notes_tech.ui.editor

import com.filestech.notes_tech.data.repository.VersionsDeNotes.VersionLisible
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant

/** D-057 (3.7.0): what a version's row shows in the list. */
@DisplayName("Première ligne d'une version")
class PremiereLigneDeVersionTest {

    private fun version(titre: String, contenu: String) = VersionLisible("v", Instant.EPOCH, titre, contenu)

    @Test
    fun `the title, when there is one`() {
        assertThat(premiereLigne(version("Groceries", "milk"))).isEqualTo("Groceries")
    }

    @Test
    fun `otherwise the first line of the text that is not blank, trimmed`() {
        assertThat(premiereLigne(version(" ", "\n  \n  milk, eggs  \nbread"))).isEqualTo("milk, eggs")
    }

    @Test
    fun `nothing for a text all blank`() {
        assertThat(premiereLigne(version("", " \n "))).isEmpty()
    }
}
