package com.filestech.notes_tech.ui.raccourcis

import android.content.Context
import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.filestech.notes_tech.R
import com.filestech.notes_tech.ui.depot.DepotActivity
import com.filestech.notes_tech.ui.raccourcis.RaccourciActivity.Companion.ACTION_DICTEE
import com.filestech.notes_tech.ui.raccourcis.RaccourciActivity.Companion.ACTION_NOUVELLE_NOTE

/**
 * The three quick actions: the launcher shortcuts ([publierLesRaccourcis], D-041) and, since 3.7.0, the
 * buttons of the home-screen widget ([WidgetDesActions], D-062). One list, so that the two never differ in
 * label, icon or target.
 *
 * ⚠️ [id] names a published shortcut, and a shortcut pinned to the home screen is found again by it:
 * never change one (`RaccourcisTest` holds them).
 *
 * The blind drop (D-042) opens its own activity directly: nothing to carry out after an unlock.
 */
internal enum class ActionRapide(
    val id: String,
    @StringRes val court: Int,
    @StringRes val long: Int,
    @DrawableRes val icone: Int,
) {
    NOUVELLE_NOTE(
        id = "nouvelle_note",
        court = R.string.shortcut_new_note,
        long = R.string.shortcut_new_note_long,
        icone = R.drawable.ic_raccourci_note,
    ),
    DICTEE(
        id = "dictee",
        court = R.string.shortcut_dictation,
        long = R.string.shortcut_dictation_long,
        icone = R.drawable.ic_raccourci_dictee,
    ),
    DEPOT(
        id = "depot",
        court = R.string.depot_title,
        long = R.string.depot_title,
        icone = R.drawable.ic_raccourci_depot,
    ),
    ;

    /** Where it leads: an activity of this app that is NOT exported — see [RaccourciActivity]. */
    fun intention(context: Context): Intent = when (this) {
        NOUVELLE_NOTE -> Intent(context, RaccourciActivity::class.java).setAction(ACTION_NOUVELLE_NOTE)
        DICTEE -> Intent(context, RaccourciActivity::class.java).setAction(ACTION_DICTEE)
        DEPOT -> Intent(context, DepotActivity::class.java).setAction(ACTION_DEPOT)
    }
}

/** A shortcut's intent must carry an action; the drop's activity reads none. */
private const val ACTION_DEPOT = "com.filestech.notes_tech.action.DEPOT"
