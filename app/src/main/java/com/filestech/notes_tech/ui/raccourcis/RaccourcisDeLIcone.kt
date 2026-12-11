package com.filestech.notes_tech.ui.raccourcis

import android.content.Context
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import timber.log.Timber

/**
 * The launcher shortcuts — a long press on the app's icon (D-041, 3.4.0).
 *
 * **Published by the code, not declared in XML**: a static shortcut names its package in its intent,
 * and Notes Tech is built under more than one application id (the release, the development builds). The
 * code builds the intent for the package it runs as. Published from `MainActivity`'s `onCreate`, with its
 * context: the labels follow the language chosen in the app, and an app in the foreground is never
 * rate-limited by the shortcut service.
 *
 * Each shortcut targets an activity of this app that is NOT exported — see [RaccourciActivity]. Their
 * labels, icons and targets are those of the home-screen widget's buttons, since 3.7.0: [ActionRapide].
 */
internal fun Context.publierLesRaccourcis() {
    val raccourcis = ActionRapide.entries.map { action ->
        ShortcutInfoCompat.Builder(this, action.id)
            .setShortLabel(getString(action.court))
            .setLongLabel(getString(action.long))
            .setIcon(IconCompat.createWithResource(this, action.icone))
            .setIntent(action.intention(this))
            .build()
    }
    try {
        if (!ShortcutManagerCompat.setDynamicShortcuts(this, raccourcis)) Timber.w("raccourcis refuses (limite)")
    } catch (e: IllegalStateException) {
        // The user is locked out of the profile (direct boot), or the service refused: no shortcut, no harm.
        Timber.w(e, "raccourcis non publies")
    } catch (e: IllegalArgumentException) {
        Timber.w(e, "raccourcis non publies")
    }
}
