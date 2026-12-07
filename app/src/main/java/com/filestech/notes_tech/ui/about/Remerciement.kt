package com.filestech.notes_tech.ui.about

import androidx.compose.foundation.Image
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.filestech.notes_tech.R

/**
 * D-050 (3.5.0, Patrice, 2026-11-17): the thanks at the bottom of "About", framed in light grey and
 * opened by folded hands — taken from SMS Tech (`c7d6d36a`, `AboutScreen.kt` there), so that the two apps
 * say it the same way.
 *
 * - No contributor's name: nobody agreed to appear in the app, and a list of names would never be up to
 *   date (the same choice as SMS Tech, written next to `about_thanks_body`).
 * - The folded hands are a picture, Patrice's: natural hands with blue checked cuffs on a blue lotus
 *   (2026-12-07), the same in SMS Tech, Agenda Tech and on files-tech.com, after gold hands on that lotus
 *   (2026-12-06) and gold hands before a golden heart (2026-12-05), themselves in place of the 🙏 emoji,
 *   white then gold, that a colour matrix tinted and an outline drawn around it framed (2026-11-17 to 12-04).
 *   Transparent around it, it sits on a light surface as on a dark one. 200 × 174 px in `drawable-nodpi`, five
 *   times the 40 dp width it is shown at: sharp up to xxxhdpi (4×). Wider than tall, it is fitted into a 40 dp
 *   square (`ContentScale.Fit`, `Image`'s default), which leaves 2.6 dp above and below. Decorative — no
 *   content description, a screen reader reads the text only.
 * - The frame follows the theme (`outlineVariant`: light grey in light, discreet in dark), like the
 *   dividers of this screen.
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
        Image(
            painter = painterResource(R.drawable.mains_jointes),
            contentDescription = null,
            modifier = Modifier.size(40.dp).testTag(TAG_MAINS_JOINTES),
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

/** The folded hands, for the test that checks a screen reader does not read them. */
internal const val TAG_MAINS_JOINTES = "mains_jointes"
