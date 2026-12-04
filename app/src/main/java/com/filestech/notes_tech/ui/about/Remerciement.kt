package com.filestech.notes_tech.ui.about

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.filestech.notes_tech.R
import com.filestech.notes_tech.ui.theme.SemanticColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * D-050 (3.5.0, Patrice, 2026-11-17): the thanks at the bottom of "About", framed in light grey and
 * opened by folded hands — taken from SMS Tech (`c7d6d36a`, `AboutScreen.kt` there), so that the two apps
 * say it the same way.
 *
 * - No contributor's name: nobody agreed to appear in the app, and a list of names would never be up to
 *   date (the same choice as SMS Tech, written next to `about_thanks_body`).
 * - The folded hands are the emoji U+1F64F (Unicode 6.0, on every Android version the app runs on): the
 *   Material icons have none. Decorative — a screen reader reads the text only.
 * - The frame follows the theme (`outlineVariant`: light grey in light, discreet in dark), like the
 *   dividers of this screen.
 *
 * - The hands: white with a grey outline (Patrice, 2026-11-17) — no longer SMS Tech's single dark tint,
 *   which looked heavy. Same emoji, same frame, same sentence.
 * - The hands in GOLD since 2026-12-04 (Patrice: « remplace le gris par la couleur or », then « les mains
 *   couleur OR pas blanche »): the fill brought to [SemanticColors.thanksGold], one gold per surface, its
 *   inner lines a darker gold; the outline and the line between the hands nearly black, so the shape
 *   stays sharp. The same drawing as SMS Tech's thanks.
 */
@Composable
internal fun Remerciement(modifier: Modifier = Modifier) {
    val forme = RoundedCornerShape(16.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant, shape = forme)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        // An emoji keeps its colours whatever the text colour. So two layers: its silhouette nearly black,
        // drawn around itself, then the emoji brought to gold, its shading kept as lighter and darker
        // golds. (Until 2026-12-04: a white fill and a grey outline.)
        val or = SemanticColors.thanksGold
        val contour = lerp(or, Color.Black, ASSOMBRISSEMENT_DU_CONTOUR)
        Text(
            text = MAINS_JOINTES,
            fontSize = 22.sp,
            modifier = Modifier
                .clearAndSetSemantics {}
                .drawWithCache {
                    val epaisseur = EPAISSEUR_DU_CONTOUR.toPx()
                    val zone = Rect(-epaisseur, -epaisseur, size.width + epaisseur, size.height + epaisseur)
                    val pinceauDuContour = Paint().apply { colorFilter = ColorFilter.tint(contour, BlendMode.SrcIn) }
                    val teinteDuFond = ColorFilter.colorMatrix(versLaTeinte(or, PLANCHER))
                    val pinceauDuFond = Paint().apply { colorFilter = teinteDuFond }
                    val pinceauDuMasque = Paint().apply { blendMode = BlendMode.DstIn }
                    val milieu = size.width / 2
                    val decalages = (0 until DIRECTIONS).map { i ->
                        val angle = 2 * PI * i / DIRECTIONS
                        Offset((cos(angle) * epaisseur).toFloat(), (sin(angle) * epaisseur).toFloat())
                    }
                    onDrawWithContent {
                        drawIntoCanvas { canvas ->
                            decalages.forEach { decalage ->
                                canvas.saveLayer(zone, pinceauDuContour)
                                translate(decalage.x, decalage.y) { this@onDrawWithContent.drawContent() }
                                canvas.restore()
                            }
                            canvas.saveLayer(zone, pinceauDuFond)
                            drawContent()
                            canvas.restore()
                            // The seam between the two hands (Patrice, 2026-11-18), faded with the other inner
                            // lines: a nearly black line down the middle, kept to the emoji's own shape
                            // (`DstIn`). Every emoji font draws 🙏 symmetric, its hands meeting at the centre.
                            canvas.saveLayer(zone, Paint())
                            drawLine(contour, Offset(milieu, 0f), Offset(milieu, size.height), SEPARATION.toPx())
                            canvas.saveLayer(zone, pinceauDuMasque)
                            drawContent()
                            canvas.restore()
                            canvas.restore()
                        }
                    }
                },
        )
        Spacer(Modifier.size(6.dp))
        Text(
            text = stringResource(R.string.about_thanks_body),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Folded hands, U+1F64F (source in UTF-8). */
private const val MAINS_JOINTES = "🙏"

/** The outline's thickness, and the directions it is drawn in around the emoji. */
private val EPAISSEUR_DU_CONTOUR = 1.5.dp
private const val DIRECTIONS = 12

/**
 * How much darker than the hands' gold the outline and the seam are: 0 the same gold, 1 black. Nearly black
 * (Patrice, 2026-12-04: « met le contour presque noir plutôt que or foncé »), a hint of the gold kept.
 */
private const val ASSOMBRISSEMENT_DU_CONTOUR = 0.85f

/** The width of the line between the two hands, in the outline's gold. */
private val SEPARATION = 1.dp

/** The darkest share of the gold the fill keeps — its inner lines: 0 would keep black, 1 a flat gold. */
private const val PLANCHER = 0.65f

/**
 * A matrix that brings an image to [teinte] and keeps its shading: each pixel takes its luminance (the
 * weights of `ColorMatrix.setToSaturation(0)`), squeezed into [[plancher], 1], times the tint — light parts
 * the tint itself, dark lines a darker shade of it. White as the tint gives a white emoji with faint grey
 * lines (the 3.5.0 hands). The alpha is kept, so the shape stays the emoji's.
 *
 * ⚠️ The offset column is in 0-255 units, as Android's `ColorMatrix` reads it (Compose hands the values
 * over unchanged).
 */
internal fun versLaTeinte(teinte: Color, plancher: Float): ColorMatrix {
    val etendue = 1f - plancher
    val valeurs = FloatArray(COLONNES * LIGNES)
    val canaux = floatArrayOf(teinte.red, teinte.green, teinte.blue)
    for (ligne in 0 until LIGNE_ALPHA) {
        val canal = canaux[ligne]
        valeurs[ligne * COLONNES] = LUM_R * etendue * canal
        valeurs[ligne * COLONNES + 1] = LUM_G * etendue * canal
        valeurs[ligne * COLONNES + 2] = LUM_B * etendue * canal
        valeurs[ligne * COLONNES + COLONNE_DECALAGE] = plancher * MAX_8_BITS * canal
    }
    // Row A: the input's alpha, unchanged.
    valeurs[LIGNE_ALPHA * COLONNES + LIGNE_ALPHA] = 1f
    return ColorMatrix(valeurs)
}

// Android's luminance weights (`ColorMatrix.setSaturation(0)`), and the shape of a 4 × 5 colour matrix.
private const val LUM_R = 0.213f
private const val LUM_G = 0.715f
private const val LUM_B = 0.072f
private const val LIGNES = 4
private const val COLONNES = 5
private const val LIGNE_ALPHA = 3
private const val COLONNE_DECALAGE = 4
private const val MAX_8_BITS = 255f
