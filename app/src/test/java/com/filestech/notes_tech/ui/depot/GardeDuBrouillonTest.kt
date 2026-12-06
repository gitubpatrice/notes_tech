package com.filestech.notes_tech.ui.depot

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/** Audit 2026-12-06, P-1: a draft not dropped is forgotten when the phone is left, kept for a moment away. */
@DisplayName("Garde du brouillon du dépôt")
class GardeDuBrouillonTest {

    private val garde = GardeDuBrouillon(delaiMs = 60_000L)

    @Test
    fun `the first start of the screen forgets nothing`() {
        assertThat(garde.revient(maintenant = 5_000L)).isFalse()
    }

    @Test
    fun `the screen turned off forgets at once`() {
        assertThat(garde.quitte(maintenant = 1_000L, ecranAllume = false)).isTrue()
    }

    @Test
    fun `a moment in another app keeps the draft`() {
        assertThat(garde.quitte(maintenant = 1_000L, ecranAllume = true)).isFalse()
        assertThat(garde.revient(maintenant = 1_000L + 60_000L)).isFalse()
    }

    @Test
    fun `longer than the delay away forgets before the screen shows`() {
        garde.quitte(maintenant = 1_000L, ecranAllume = true)
        assertThat(garde.revient(maintenant = 1_000L + 60_001L)).isTrue()
    }

    @Test
    fun `each absence is measured from its own leaving`() {
        garde.quitte(maintenant = 0L, ecranAllume = true)
        assertThat(garde.revient(maintenant = 50_000L)).isFalse()
        garde.quitte(maintenant = 100_000L, ecranAllume = true)
        assertThat(garde.revient(maintenant = 150_000L)).isFalse()
        // Back once already: a second start without leaving again forgets nothing.
        assertThat(garde.revient(maintenant = 500_000L)).isFalse()
    }
}
