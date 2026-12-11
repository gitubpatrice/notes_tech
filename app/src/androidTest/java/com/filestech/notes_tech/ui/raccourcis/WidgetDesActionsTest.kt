package com.filestech.notes_tech.ui.raccourcis

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.filestech.notes_tech.R
import com.filestech.notes_tech.ui.common.avecLaLangueChoisie
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The home-screen widget (D-062, 3.7.0): what the launcher is told of it, and what its buttons lead to.
 * Nothing of a note is in it — there is no way to give it one: [vuesDuWidget] takes none.
 */
@RunWith(AndroidJUnit4::class)
class WidgetDesActionsTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val fournisseur = ComponentName(context, WidgetDesActions::class.java)

    @Test
    fun the_launcher_finds_the_widget_for_the_home_screen_only_and_never_updated_by_a_timer() {
        // Found although its receiver is not exported: the widget service is the system, not an app.
        val info = AppWidgetManager.getInstance(context)
            .getInstalledProvidersForPackage(context.packageName, null)
            .single { it.provider == fournisseur }

        assertThat(info.widgetCategory).isEqualTo(AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN)
        assertThat(info.updatePeriodMillis).isEqualTo(0)
        assertThat(context.packageManager.getReceiverInfo(fournisseur, 0).exported).isFalse()
    }

    @Test
    fun each_button_shows_its_shortcut_s_label_and_opens_its_activity_which_no_other_app_can() {
        val vues = context.vuesDuWidget()
        lateinit var widget: View
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            widget = vues.apply(context, FrameLayout(context))
        }
        val textes = context.avecLaLangueChoisie()
        val boutons = listOf(
            Triple(ActionRapide.NOUVELLE_NOTE, R.id.widget_nouvelle_note, R.id.widget_nouvelle_note_libelle),
            Triple(ActionRapide.DICTEE, R.id.widget_dictee, R.id.widget_dictee_libelle),
            Triple(ActionRapide.DEPOT, R.id.widget_depot, R.id.widget_depot_libelle),
        )

        boutons.forEach { (action, bouton, libelle) ->
            assertThat(widget.findViewById<TextView>(libelle).text.toString()).isEqualTo(textes.getString(action.court))
            assertThat(widget.findViewById<View>(bouton).hasOnClickListeners()).isTrue()
            // The pending intent the button holds is the one built for this action: it exists already.
            val existant = PendingIntent.getActivity(
                context,
                action.ordinal,
                context.lancement(action),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            assertThat(existant).isNotNull()
            val cible = checkNotNull(action.intention(context).component)
            assertThat(cible.packageName).isEqualTo(context.packageName)
            assertThat(context.packageManager.getActivityInfo(cible, 0).exported).isFalse()
        }
    }

    @Test
    fun the_new_note_and_dictation_buttons_ask_what_the_shortcuts_ask() {
        val nouvelle = ActionRapide.NOUVELLE_NOTE.intention(context).action
        assertThat(RaccourciActivity.raccourciDe(nouvelle)).isEqualTo(Raccourci.NOUVELLE_NOTE)
        assertThat(RaccourciActivity.raccourciDe(ActionRapide.DICTEE.intention(context).action))
            .isEqualTo(Raccourci.DICTEE)
    }
}
