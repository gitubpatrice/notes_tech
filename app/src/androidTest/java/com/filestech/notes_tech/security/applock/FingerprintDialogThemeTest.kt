package com.filestech.notes_tech.security.applock

import android.view.ContextThemeWrapper
import androidx.appcompat.app.AlertDialog
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.filestech.notes_tech.R
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The theme of the activities must be able to show the fingerprint dialog of androidx.biometric.
 *
 * Where the system has no such dialog (Android 7 and 8, and some phones above), the library shows its own:
 * an AppCompat one, which refuses any theme that is not AppCompat. Ours is not, so in 3.7.0 turning the
 * fingerprint unlock on closed the app (seen on Android 8, 2026-12-19). The dialog is built here the way
 * the library builds it, which fails on every version of Android and not only where the library needs it.
 */
@RunWith(AndroidJUnit4::class)
class FingerprintDialogThemeTest {

    @Test
    fun the_activity_theme_can_show_the_library_s_own_dialog() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        var refusal: Throwable? = null

        instrumentation.runOnMainSync {
            val activity = ContextThemeWrapper(instrumentation.targetContext, R.style.Theme_NotesTech)
            // Dialog.create() builds the content, which is where the theme is checked, and opens no window.
            refusal = runCatching {
                AlertDialog.Builder(activity).setMessage("fingerprint").create().create()
            }.exceptionOrNull()
        }

        assertThat(refusal).isNull()
    }
}
