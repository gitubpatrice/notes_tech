package com.filestech.notes_tech.ui.secure

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.AndroidClipboard
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.nativeClipboardManager
import kotlinx.coroutines.CancellationException
import timber.log.Timber

/**
 * 🔴 **Around the text fields of a vault note** — security audit of 2026-09-26, F1 and F4.
 *
 * - **F1 — the selection toolbar's Copy and Cut** wrote a plain clip: no sensitive mark, no clearing,
 *   while the menu's Copy of the same screen goes through `SensitiveClipboard` (marked, cleared after
 *   60 s, purged by the panic). The fields' clipboard is replaced: what they put in it goes the
 *   menu's way. Paste is untouched.
 * - **F4 — the keyboard learned what was typed**: Compose 1.11 sets no
 *   `IME_FLAG_NO_PERSONALIZED_LEARNING`, and exposes no option for it. The request that opens the
 *   keyboard is intercepted and the flag added. It is a request to the keyboard, which a keyboard may
 *   ignore — the phrase field of the vault sheets, a password field, is the stronger case.
 *
 * ⚠️ **Always composed, and acting only while [actif]**: a wrapper added once the note is known to
 * be in a vault would change the structure of the composition, and the fields under it would lose
 * their state — scroll, focus, selection — at the very moment the note finishes loading.
 *
 * @param deposer writes a text with the protections of the menu's Copy.
 * @param surEchec called when [deposer] failed, with the text. ⚠️ **Compose's Cut has already removed
 *   that text from the field** — `TextFieldSelectionManager.cut` calls `cutWithResult()` BEFORE
 *   `setClipEntry` (bytecode of foundation 1.11.3, checked on 2026-09-26 after an external review).
 *   Letting the failure propagate would not bring the text back and would bring the app down;
 *   keeping it quiet lost the text. The owner of the field restores it, and says the copy failed.
 *   Never a fallback to a plain clip: that is the leak this class closes.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SaisieDeCoffre(
    actif: Boolean,
    deposer: suspend (String) -> Unit,
    surEchec: (String) -> Unit,
    contenu: @Composable () -> Unit,
) {
    val estActif by rememberUpdatedState(actif)
    val deposerCourant by rememberUpdatedState(deposer)
    val surEchecCourant by rememberUpdatedState(surEchec)
    val natif = LocalClipboard.current
    val pressePapiers = remember(natif) {
        PressePapiersDeCoffre(natif, { estActif }, { deposerCourant(it) }, { surEchecCourant(it) })
    }
    val copie: suspend (String) -> Boolean = remember(natif) {
        { texte -> copierDepuisUnChamp(texte, estActif, natif, { deposerCourant(it) }, { surEchecCourant(it) }) }
    }
    CompositionLocalProvider(
        LocalClipboard provides pressePapiers,
        LocalSaisieProtegee provides actif,
        LocalCopieDeSaisie provides copie,
    ) {
        // A vault note asks it whatever the setting of D-040 says.
        InterceptPlatformTextInput(
            interceptor = { requete, suivant ->
                suivant.startInputMethod(if (estActif) sansApprentissage(requete) else requete)
            },
            content = contenu,
        )
    }
}

/**
 * Whether the NATIVE text fields under [SaisieDeCoffre] must protect what they hold (3.2.0): the
 * interceptor and the clipboard above reach Compose's fields only, and the note's body is an
 * `EditText` — see `ChampDuCorps`, which applies the same two protections itself.
 */
internal val LocalSaisieProtegee = compositionLocalOf { false }

/**
 * How a native text field under [SaisieDeCoffre] writes its Copy and Cut — see [copierDepuisUnChamp].
 * `null` outside it.
 */
internal val LocalCopieDeSaisie = staticCompositionLocalOf<(suspend (String) -> Boolean)?> { null }

/**
 * 🔴 **[SaisieDeCoffre]'s protection, carried into another window** — security audit of 2026-12-06, P-5.
 *
 * A `ModalBottomSheet` or a `Dialog` is a window of its own. Its composition inherits the locals of the
 * one that opened it — except those its root provides again, and `LocalClipboard` is one of them (ui
 * 1.12.1, `ProvideCommonCompositionLocals`: a `provides`, not a `providesDefault`): Copy or Cut in a
 * field of a sheet opened from a vault note wrote a plain clip, neither marked nor cleared.
 *
 * Read with [protectionDeSaisie] OUTSIDE the window, given back with [DansLaFenetre] INSIDE its
 * content. Outside any [SaisieDeCoffre] it gives back the system's clipboard, as the window's own would.
 * The keyboard's interceptor is not provided again by the root: it reaches the window as it is.
 */
@Stable
internal class ProtectionDeSaisie(
    private val pressePapiers: Clipboard,
    private val protegee: Boolean,
    private val copie: (suspend (String) -> Boolean)?,
) {
    @Composable
    fun DansLaFenetre(contenu: @Composable () -> Unit) = CompositionLocalProvider(
        LocalClipboard provides pressePapiers,
        LocalSaisieProtegee provides protegee,
        LocalCopieDeSaisie provides copie,
        content = contenu,
    )
}

/** What [SaisieDeCoffre] put in place here — see [ProtectionDeSaisie]. */
@Composable
internal fun protectionDeSaisie(): ProtectionDeSaisie =
    ProtectionDeSaisie(LocalClipboard.current, LocalSaisieProtegee.current, LocalCopieDeSaisie.current)

/**
 * Writes [texte], copied from a field, to the clipboard: through [deposer] — the menu's protections —
 * when [protegee], as a plain clip otherwise. `true` once written; `false` when refused, after
 * [surEchec] was told, so that a Cut removes nothing.
 *
 * A plain clip can be refused too: a long selection exceeds what one Binder transaction carries, about
 * 1 MB — 500 000 characters, which a note can hold — and the clipboard throws.
 * ⚠️ Never a fallback to a plain clip when [protegee]: that is the leak [SaisieDeCoffre] closes.
 */
internal suspend fun copierDepuisUnChamp(
    texte: String,
    protegee: Boolean,
    natif: Clipboard,
    deposer: suspend (String) -> Unit,
    surEchec: (String) -> Unit,
): Boolean = try {
    if (protegee) deposer(texte) else natif.setClipEntry(ClipEntry(ClipData.newPlainText(null, texte)))
    true
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Timber.w(e, "copie depuis un champ refusee")
    surEchec(texte)
    false
}

/**
 * The clipboard of a vault note's fields: a text written goes through [deposer]; the rest is native.
 *
 * 🔴🔴 **An [AndroidClipboard], not a bare [Clipboard] — 3.1.0 closed the app on every long press in
 * the editor** (issue #36, 2026-10-27; measured on the published APK, 2026-10-29). Foundation 1.12
 * asks, before showing the selection toolbar, whether the clipboard holds a text, through the
 * `nativeClipboardManager` extension — which throws on anything but an [AndroidClipboard]. 1.11 read
 * `Clipboard.nativeClipboard`, which this class overrode, and the BOM 2026.09 of 3.1.0 changed it in
 * silence. Since this clipboard sits under EVERY note (see [SaisieDeCoffre]), no note could be
 * pasted into, copied from or selected with the toolbar.
 */
internal class PressePapiersDeCoffre(
    private val natif: Clipboard,
    private val actif: () -> Boolean,
    private val deposer: suspend (String) -> Unit,
    private val surEchec: (String) -> Unit,
) : AndroidClipboard {

    override val clipboardManager: ClipboardManager get() = natif.nativeClipboardManager

    override suspend fun getClipEntry(): ClipEntry? = natif.getClipEntry()

    override suspend fun setClipEntry(clipEntry: ClipEntry?) {
        val texte = clipEntry?.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
        if (!actif() || texte == null) return natif.setClipEntry(clipEntry)
        try {
            deposer(texte)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // ⚠️ No fallback to the plain clip — see [SaisieDeCoffre]'s `surEchec`.
            Timber.w(e, "copie depuis une note de coffre refusee")
            surEchec(texte)
        }
    }
}
