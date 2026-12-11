package com.filestech.notes_tech.ui.raccourcis

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.annotation.VisibleForTesting
import com.filestech.notes_tech.R
import com.filestech.notes_tech.ui.common.avecLaLangueChoisie

/**
 * The home-screen widget (D-062, 3.7.0): the three quick actions of the launcher shortcuts — new note,
 * dictate, quick drop ([ActionRapide]) — one tap from the home screen.
 *
 * 🔴 **Actions, never a note.** A widget is drawn by the launcher, outside the app: whatever it showed
 * would escape the app lock, the panic code and the protected window. It shows three icons and three
 * labels, nothing read from the notes — so nothing in it has to follow them.
 *
 * - Its buttons start the shortcuts' activities, which are NOT exported: a pending intent is sent as the
 *   app that made it. Explicit and immutable: the launcher can send them, not change them. Started as a
 *   shortcut is, in a task of their own ([lancement]).
 * - **Home screen only** (`widgetCategory`, `res/xml/widget_actions_info.xml`), never the lock screen: the
 *   quick drop's tile asks for the phone to be unlocked first; on the home screen, it already is.
 * - **No periodic update** (`updatePeriodMillis` 0). Only its labels' language can change: they are
 *   redrawn by [rafraichirLesWidgets] when `MainActivity` starts, where a language chosen in the app takes
 *   effect. Its colours follow the phone's dark theme, as the launcher draws it.
 */
class WidgetDesActions : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetManager.updateAppWidget(appWidgetIds, context.vuesDuWidget())
    }
}

/** Redraws the widgets placed, if any: their labels in the language chosen in the app. */
internal fun Context.rafraichirLesWidgets() {
    // No widget service on this device (some have none): nothing placed, nothing to redraw.
    val gestionnaire = AppWidgetManager.getInstance(this) ?: return
    val ids = gestionnaire.getAppWidgetIds(ComponentName(this, WidgetDesActions::class.java))
    if (ids.isNotEmpty()) gestionnaire.updateAppWidget(ids, vuesDuWidget())
}

@VisibleForTesting
internal fun Context.vuesDuWidget(): RemoteViews {
    val textes = avecLaLangueChoisie()
    val vues = RemoteViews(packageName, R.layout.widget_actions)
    BOUTONS.forEach { (action, bouton, libelle) ->
        vues.setTextViewText(libelle, textes.getString(action.court))
        val ouverture = PendingIntent.getActivity(this, action.ordinal, lancement(action), DRAPEAUX)
        vues.setOnClickPendingIntent(bouton, ouverture)
    }
    return vues
}

/** As the launcher starts a shortcut: in a new task, cleared — `ShortcutInfo.getIntent`'s flags. */
@VisibleForTesting
internal fun Context.lancement(action: ActionRapide): Intent =
    action.intention(this).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)

/** Each action, its button and the button's label, in `res/layout/widget_actions.xml`. */
private val BOUTONS = listOf(
    Triple(ActionRapide.NOUVELLE_NOTE, R.id.widget_nouvelle_note, R.id.widget_nouvelle_note_libelle),
    Triple(ActionRapide.DICTEE, R.id.widget_dictee, R.id.widget_dictee_libelle),
    Triple(ActionRapide.DEPOT, R.id.widget_depot, R.id.widget_depot_libelle),
)

@VisibleForTesting
internal const val DRAPEAUX = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
