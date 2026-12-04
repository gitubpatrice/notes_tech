package com.filestech.notes_tech.ui.theme

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Les couleurs sémantiques que Material 3 ne nomme pas.
 *
 * Portage de `core/a11y.dart`. Elles existent parce qu'aucun rôle de `ColorScheme` ne veut dire
 * « favori » ni « c'est validé » : `primary` dit « c'est l'action principale », ce qui n'est pas la
 * même chose et se confond avec le reste de la barre.
 */
object SemanticColors {

    /**
     * L'ambre de l'étoile des favoris.
     *
     * ⚠️ **Deux teintes, et le choix ne se fait pas sur le thème mais sur le FOND RÉEL.**
     *
     * La version Flutter bascule sur `brightness == dark`. Ça marche tant que la surface suit le
     * thème — ce qui cesse d'être vrai sous Material You, où `surface` dérive du fond d'écran de
     * l'utilisateur. Un thème déclaré clair peut y porter une surface sombre, et l'ambre foncée
     * posée dessus tombe alors sous le seuil de contraste.
     *
     * On décide donc sur la **luminance de la surface effective**, pas sur l'étiquette du thème.
     * C'est la même leçon que celle notée pour SMS Tech : aucune couleur de premier plan fixée à
     * l'avance ne garantit un rapport de contraste sur un fond inconnu.
     */
    val favoriteIcon: Color
        @Composable @ReadOnlyComposable
        get() = favoriteIconOn(MaterialTheme.colorScheme)

    /** Voir [favoriteIcon]. Extraite pour être testable sans composition. */
    fun favoriteIconOn(scheme: ColorScheme): Color =
        if (scheme.surface.luminance() < DARK_SURFACE_THRESHOLD) AMBER_200 else DEEP_ORANGE_900

    /**
     * Le vert de la coche de validation, dans la barre de l'éditeur.
     *
     * 🔴 **Relevé par Patrice sur le S9 le 2026-08-16 : « on la voit pas bien ».** Elle héritait de
     * `onSurfaceVariant`, la teinte des icônes ordinaires — donc la coche qui dit « c'est
     * enregistré, vous pouvez partir » avait exactement le même poids visuel que le micro et le
     * lien, qui ne disent rien de tel.
     *
     * ⚠️ **Ce n'est pas `primary`.** Ce rôle veut dire « l'action principale de cet écran » et il
     * sert déjà ailleurs ; le réemployer ici rendrait la coche indistincte de ce qui l'entoure sous
     * un thème Material You où `primary` dérive du fond d'écran. Il faut une couleur qui veuille
     * dire **validé**, et rien d'autre.
     *
     * ⚠️ La bascule se fait sur la **luminance de la surface réelle**, pour la raison exposée en
     * [favoriteIcon] : sous Material You, un thème déclaré clair peut porter une surface sombre.
     *
     * 🔧 Sa proposition alternative — remplacer la coche par un bouton libellé « Enregistrer » — a
     * été écartée, et c'est **mesuré** : un bouton libellé dans cette barre porte le compte à cinq
     * actions et écrase le titre **à zéro pixel**. C'est le défaut qu'il avait lui-même signalé le
     * matin même. Cf. `NoteEditorScreen.kt` et `04-PIEGES.md` §63.
     */
    val validationIcon: Color
        @Composable @ReadOnlyComposable
        get() = validationIconOn(MaterialTheme.colorScheme)

    /** Voir [validationIcon]. Extraite pour être testable sans composition. */
    fun validationIconOn(scheme: ColorScheme): Color =
        if (scheme.surface.luminance() < DARK_SURFACE_THRESHOLD) GREEN_300 else GREEN_800

    /** Material amber 200 — claire, pour un fond sombre. Mesurée à 12,9:1 sur la surface sombre. */
    /**
     * Le bleu du damier Files Tech.
     *
     * ⚠️ Déclaré AVANT [messageBackground] qui le lit : dans un `object`, les propriétés
     * s'initialisent dans l'ordre du fichier. Les autres teintes d'ici y échappent parce qu'elles
     * ne sont lues que depuis des fonctions.
     */
    private val BLEU_DAMIER = Color(0xFF0B60C5)

    /**
     * Le fond des messages de validation — **le bleu du damier Files Tech**.
     *
     * 🔴 **Écart ASSUMÉ avec la version publiée**, demandé le 2026-08-20 après essai sur
     * appareil. La 2.0.4 laisse Material poser `inverseSurface`, ce qui donne un bandeau **noir à
     * texte blanc** : correct, mais anonyme. Le damier, lui, est déjà la signature de
     * l'application — il est dans l'icône, dans le démarrage, et depuis ce jour à gauche du titre.
     *
     * ⚠️ **Cette teinte ne dépend PAS du thème**, contrairement à [favoriteIcon] et
     * [validationIcon]. Ce n'est pas un oubli : ces deux-là se posent sur une surface **inconnue**
     * (Material You la dérive du fond d'écran), alors qu'ici la couleur EST le fond. Le seul
     * contraste à tenir est celui du texte posé dessus, et il ne varie pas.
     *
     * Valeur relevée sur `background-apps-damier_500px.png` : le damier ne compte que deux teintes,
     * `#CA331F` et `#0B60C5`. Le bleu est retenu — le rouge dit l'erreur partout ailleurs dans
     * l'application, l'employer pour une confirmation serait un contresens.
     */
    val messageBackground: Color = BLEU_DAMIER

    /**
     * Le texte des messages de validation.
     *
     * Blanc sur [messageBackground] : **6,1:1**, au-dessus du seuil AA de 4,5:1 pour du texte.
     * Vérifié par `SemanticColorsTest`, pas supposé — un fond de marque n'est pas un fond choisi
     * pour sa lisibilité, et rien ne garantit d'avance qu'il en porte.
     */
    val messageForeground: Color = Color.White

    /**
     * The app's main buttons — "New note", "Edit", "New folder", "Check for updates" — on the blue of
     * the checkerboard, with white text (Patrice, 2026-10-10). The same pair as the messages: one blue
     * for the signature of the app, defined once.
     *
     * Fixed in both themes, like the logo. White on it: 6.0:1 (AA 4.5, `SemanticColorsTest`). The
     * button against the screen's background: 5.65:1 light, 3.15:1 dark (WCAG 1.4.11 asks 3). On the
     * drawer's dark surface it is 2.88:1 — there the white label, at 6:1, is what identifies it.
     */
    val primaryButton: Color = BLEU_DAMIER

    /** The text and icon of [primaryButton]. */
    val onPrimaryButton: Color = Color.White

    /**
     * The gold of the folded hands at the bottom of "About" (Patrice, 2026-12-04: « remplace le gris par la
     * couleur or », « les mains couleur OR pas blanche »): the hands are filled with it, their outline and
     * the line between them nearly black (the gold pushed 85 % towards black).
     *
     * Decorative: the hands carry no state, so no contrast threshold binds them. The switch on the real
     * surface, as for [favoriteIcon], keeps the gold a gold on both: a bright goldenrod on a light surface,
     * where a light gold would melt into the background, and a lighter gold on a dark one, where dark
     * goldenrod would turn brown.
     */
    val thanksGold: Color
        @Composable @ReadOnlyComposable
        get() = thanksGoldOn(MaterialTheme.colorScheme)

    /** See [thanksGold]. Extracted to be testable without composition. */
    fun thanksGoldOn(scheme: ColorScheme): Color =
        if (scheme.surface.luminance() < DARK_SURFACE_THRESHOLD) GOLD_ON_DARK else GOLD_ON_LIGHT

    private val AMBER_200 = Color(0xFFFFCC80)

    /**
     * Material **deep orange 900** — la teinte foncée, pour un fond clair.
     *
     * 🔴 **C'était `amber 700` (`#FB8C00`), et il échouait : 2,25:1 mesuré** sur la surface claire,
     * pour un seuil de 3:1 (WCAG 2.1, 1.4.11, éléments non textuels). L'étoile porte un **état** —
     * favori ou non — donc elle doit être perceptible, pas seulement jolie.
     *
     * ⚠️ Le défaut a été trouvé par le test écrit pour la coche verte, pas par un audit
     * d'accessibilité : la couleur était en place depuis le portage de `core/a11y.dart`, transposée
     * fidèlement, et **la version Flutter porte donc le même défaut**. Transposer fidèlement un
     * défaut le reconduit — c'est le sens inverse de la vérification, `04-PIEGES.md`.
     *
     * ⚠️ Cette teinte reste **insuffisante pour du texte** (4,5:1). Elle n'habille qu'une icône ; ne
     * pas la réemployer pour un libellé sans remesurer.
     */
    private val DEEP_ORANGE_900 = Color(0xFFE65100)

    /** Material green 300 — claire, pour un fond sombre. */
    private val GREEN_300 = Color(0xFF81C784)

    /** Material green 800 — foncée, pour un fond clair. */
    private val GREEN_800 = Color(0xFF2E7D32)

    /** Goldenrod, for a light surface — brightened on 2026-12-04 (« éclairci »): dark goldenrod #B8860B read as bronze. */
    private val GOLD_ON_LIGHT = Color(0xFFDAA520)

    /** A light metallic gold, for a dark surface. */
    private val GOLD_ON_DARK = Color(0xFFE0B84A)

    /**
     * Seuil de bascule. `0.5` serait le milieu arithmétique ; `0.35` place la frontière là où la
     * perception bascule réellement, la luminance relative n'étant pas linéaire.
     *
     * Internal since 3.1.0: the notes' colours (`CouleursDeNote`) switch on the same threshold, so that
     * a card and the star drawn on it never disagree on whether the surface is dark.
     */
    internal const val DARK_SURFACE_THRESHOLD = 0.35f
}

/**
 * The colours of every filled button of the app that is not destructive ([SemanticColors.primaryButton]):
 * one blue across the app (Patrice, 2026-10-10: "que toute l'appli soit harmonisée"). The destructive
 * ones — erasing after a forgotten PIN, confirming the panic mode — keep the theme's `error` red: there
 * the colour says the danger. Disabled, a button keeps Material's grey, as before.
 */
@Composable
fun couleursDeBoutonPrincipal(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = SemanticColors.primaryButton,
    contentColor = SemanticColors.onPrimaryButton,
)
