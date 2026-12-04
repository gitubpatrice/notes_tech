package com.filestech.notes_tech.ui.about

import androidx.compose.ui.graphics.Color
import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

/**
 * The folded hands' fill brought to a tint (D-050, 3.5.0, white; gold since 2026-12-04, Patrice: « les mains
 * couleur OR pas blanche »), their shading kept as lighter and darker shades of it. The matrix is applied
 * here by hand, as Android applies it: R' = m0·R + m1·G + m2·B + m3·A + m4, components and offset in 0-255.
 */
class VersLaTeinteTest {

    private val plancher = 0.45f
    private val or = Color(0xFFB8860B)

    private fun applique(teinte: Color, couleur: FloatArray, plancher: Float = this.plancher): FloatArray {
        val m = versLaTeinte(teinte, plancher).values
        val en255 = FloatArray(4) { couleur[it] * 255f }
        return FloatArray(4) { ligne ->
            (0 until 4).sumOf { colonne -> (m[ligne * 5 + colonne] * en255[colonne]).toDouble() }.toFloat() +
                m[ligne * 5 + 4]
        }.map { it / 255f }.toFloatArray()
    }

    @Test
    fun `white becomes the tint itself`() {
        val r = applique(or, floatArrayOf(1f, 1f, 1f, 1f))
        assertThat(r[0]).isWithin(EPS).of(or.red)
        assertThat(r[1]).isWithin(EPS).of(or.green)
        assertThat(r[2]).isWithin(EPS).of(or.blue)
    }

    @Test
    fun `black becomes the floor's share of the tint — a darker gold, never black`() {
        val r = applique(or, floatArrayOf(0f, 0f, 0f, 1f))
        assertThat(r[0]).isWithin(EPS).of(or.red * plancher)
        assertThat(r[1]).isWithin(EPS).of(or.green * plancher)
        assertThat(r[2]).isWithin(EPS).of(or.blue * plancher)
    }

    @Test
    fun `every pixel takes the tint's hue, and lighter stays lighter`() {
        val rouge = applique(or, floatArrayOf(1f, 0f, 0f, 1f))
        // Same proportions as the gold: the emoji's own colours are gone.
        assertThat(rouge[1] / rouge[0]).isWithin(EPS).of(or.green / or.red)
        assertThat(rouge[2] / rouge[0]).isWithin(EPS).of(or.blue / or.red)
        val jaune = applique(or, floatArrayOf(1f, 0.85f, 0.3f, 1f))
        val orange = applique(or, floatArrayOf(0.9f, 0.5f, 0.1f, 1f))
        assertThat(jaune[0]).isGreaterThan(orange[0])
    }

    @Test
    fun `white as the tint gives the 3_5_0 hands — white with faint grey lines`() {
        val blanc = applique(Color.White, floatArrayOf(1f, 1f, 1f, 1f), plancher = 0.72f)
        for (i in 0 until 3) assertThat(blanc[i]).isWithin(EPS).of(1f)
        val trait = applique(Color.White, floatArrayOf(0f, 0f, 0f, 1f), plancher = 0.72f)
        for (i in 0 until 3) assertThat(trait[i]).isWithin(EPS).of(0.72f)
    }

    @Test
    fun `alpha is kept as it is`() {
        assertThat(applique(or, floatArrayOf(1f, 0.3f, 0.2f, 0.35f))[3]).isWithin(EPS).of(0.35f)
    }

    private companion object {
        const val EPS = 1e-3f
    }
}
