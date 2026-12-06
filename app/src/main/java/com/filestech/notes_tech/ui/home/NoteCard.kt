package com.filestech.notes_tech.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.filestech.notes_tech.R
import com.filestech.notes_tech.domain.model.Note
import com.filestech.notes_tech.domain.model.NoteColor
import com.filestech.notes_tech.domain.model.NoteExcerpt
import com.filestech.notes_tech.ui.common.VieAffichee
import com.filestech.notes_tech.ui.common.enPhraseSuivante
import com.filestech.notes_tech.ui.common.nom
import com.filestech.notes_tech.ui.common.rememberNoteDateFormatter
import com.filestech.notes_tech.ui.common.vieAffichee
import com.filestech.notes_tech.ui.theme.CouleursDeNote
import com.filestech.notes_tech.ui.theme.SemanticColors

/**
 * Une note dans une liste.
 *
 * Portage de `ui/widgets/note_card.dart`.
 *
 * ## 🔴 Ce que cette carte tait quand la note est verrouillée
 *
 * **Le titre, l'extrait ET les étiquettes.** Les trois, et pas seulement les deux premiers : une
 * carte qui annonce « Note verrouillée » puis affiche `#médical #avocat #divorce` juste en dessous
 * n'a rien protégé. Le défaut a existé dans l'application publiée — le titre et l'extrait étaient
 * masqués, les étiquettes non — et a été relevé par une relecture externe.
 *
 * ⚠️ **Limite connue, à ne pas confondre avec ce masquage** : le chiffrement d'une note vide bien
 * `title` et `content`, mais **pas** `tags`, qui restent en clair dans la colonne. Ce qui est fermé
 * ici, c'est la fuite par l'**affichage**. Les faire entrer dans l'enveloppe demanderait un format
 * v3 et ferait perdre les étiquettes des notes déjà chiffrées. L'index plein texte, lui, les masque
 * déjà par ses déclencheurs.
 *
 * ## 🔴 [onClick] est NULLABLE, et ce n'est pas une commodité d'appel
 *
 * Une carte de **corbeille** ne s'ouvre pas : la note est en attente de destruction, et
 * `trash_screen.dart` la rend en `ListTile` **sans `onTap`**. Le portage passait ici une lambda
 * vide, ce qui n'est pas la même chose du tout : `clickable` pose alors une action `OnClick` dans
 * l'arbre de sémantique et un effet d'encre sous le doigt. Un lecteur d'écran annonçait donc
 * « double-touchez pour activer » sur une carte inerte, et le doigt recevait un retour visuel pour
 * un geste sans effet. Cf. `04-PIEGES.md` §74.
 *
 * `null` retire le modificateur — donc l'action, donc l'annonce.
 *
 * ## [onLongClick]: the selection (3.3.0; the note's actions sheet in 3.1.0)
 *
 * On the SAME node as the click, for the reason given below for the click: an action set on a child
 * does not reach the merged node, and TalkBack would never offer it. `onLongClickLabel` is what it
 * reads ("double-tap and hold to select"); without it the gesture exists only for those who see. A
 * card that cannot be opened (trash) takes no long press either: its actions are its own buttons.
 *
 * ## [selectionnee]: the card in a list that is selecting (3.3.0)
 *
 * `null` outside a selection. `true` / `false` while the list selects: the caller then routes the
 * tap to the selection, and the card says which way it goes — drawn (a tick and a border in the
 * theme's primary colour) and to TalkBack (`selected`, and "Select" / "Deselect" as the action's
 * label). ⚠️ The selected border replaces the red one of a locked note while it is selected; the
 * padlock in the title row stays, so "locked" is still said.
 */
@Composable
fun NoteCard(
    note: Note,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    folderName: String? = null,
    onLongClick: (() -> Unit)? = null,
    /**
     * The colour to draw (3.1.0) — decided by the caller with `couleurVisible`, never read from [note]
     * here: whether a vault note may show its colour depends on its vault being open, which the card
     * cannot know.
     */
    couleur: NoteColor? = null,
    selectionnee: Boolean? = null,
    /**
     * A sealed note's title, to show in place of "Locked note" (3.7.0, D-055) — given by the caller only
     * while the setting asks for it and the vault is open. The padlock stays, the excerpt and tags too hidden.
     */
    titreDeCoffre: String? = null,
) {
    val verrouillee = note.isLocked
    val couleurs = MaterialTheme.colorScheme
    val formate = rememberNoteDateFormatter()
    val extrait = remember(note.id, note.content, verrouillee) { NoteExcerpt.of(note) }

    val titreAffiche = titreAffiche(note, titreDeCoffre)

    // Un seul nœud d'accessibilité pour toute la carte : un balayage de lecteur d'écran doit lire
    // « titre, date, dossier » d'un coup, pas égrener quatre éléments dont trois sont du contexte.
    //
    // 🔴🔴 **Ce nœud doit porter le clic AUSSI, et il ne le portait pas.** La sémantique était posée
    // sur le `Surface` et le `clickable` sur la `Column` fille : mesuré le 2026-08-17 sur le S9, le
    // nœud fusionné ne portait **aucune** action `OnClick` — les actions d'un descendant ne remontent
    // pas à la fusion, contrairement au texte. La carte s'annonçait donc comme du **texte**, sans
    // dire qu'on peut l'ouvrir, sur l'accueil comme dans la recherche. Le geste marchait quand même,
    // parce qu'un double-appui de lecteur d'écran envoie un toucher au centre du nœud, qui atteint la
    // fille cliquable : *ce que le code fait n'est pas ce que l'utilisateur entend*. Cf. §74.
    //
    // Les deux vivent donc sur le **même** nœud, celui de la `Column`. Le `Surface` reste purement
    // visuel — y déplacer le `clickable` sortirait l'effet d'encre de son propre découpage arrondi.
    //
    // 🔴 **Les étiquettes en font partie, et elles n'y étaient pas.** Un nœud fusionné qui porte une
    // `contentDescription` explicite **remplace** la lecture de ses enfants : tout ce qui n'est pas
    // dans cette chaîne n'existe pas pour un lecteur d'écran. `#urgent` était donc affiché à qui voit
    // et tu à qui écoute — mesuré sur le S9, le nœud fusionné ne portait **aucune** propriété `Text`.
    // Relevé par une relecture externe (Gemini, 2026-08-17) ; le défaut préexistait au correctif de
    // §74, il n'en découle pas.
    //
    // ⚠️ **`!verrouillee` comme partout ailleurs ici.** Annoncer les étiquettes d'une note de coffre
    // rouvrirait exactement la fuite que cette carte ferme : « Note verrouillée, #médical, #divorce »
    // n'a rien protégé. La garde suit la branche visuelle, ligne pour ligne.
    val teinte = couleur?.let { CouleursDeNote.teinte(it, couleurs) }
    val nomDeCouleur = couleur?.let { stringResource(it.nom()) }
    // D-043 (3.4.0): what is left of the note's lifetime — not a secret, shown on a locked vault note too.
    val vie = vieAffichee(note.expiresAt, note.readOnce)
    val description = buildString {
        append(titreAffiche)
        if (!verrouillee && extrait.isNotEmpty()) append(". ").append(extrait)
        append(". ").append(formate(note.updatedAt))
        folderName?.let { append(". ").append(it) }
        // Said as it is shown: a colour drawn on the card is a colour TalkBack names.
        nomDeCouleur?.let { append(". ").append(it) }
        append(vie.enPhraseSuivante())
        if (!verrouillee && note.tags.isNotEmpty()) {
            append(". ").append(note.tags.joinToString(" ") { "#$it" })
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = teinte?.fond ?: couleurs.surfaceContainerLow,
        border = when {
            selectionnee == true -> BorderStroke(2.5.dp, couleurs.primary)
            // Le liseré rouge d'une note verrouillée est le même signal que le cadenas du tiroir :
            // deux repères pour la même chose, l'un lisible de loin, l'autre à la lecture.
            // ⚠️ It wins over a colour (a vault note's, shown while its vault is open): "locked"
            // is the signal that must never be lost.
            verrouillee -> BorderStroke(1.dp, couleurs.error.copy(alpha = 0.4f))
            // The colour's border is stronger than the plain one: it is what tells notes apart.
            teinte != null -> BorderStroke(1.5.dp, teinte.bord)
            else -> BorderStroke(1.dp, couleurs.outlineVariant)
        },
    ) {
        Column(
            modifier = Modifier
                // ⚠️ `Role.Button` : sans lui TalkBack dit la description puis « double-touchez pour
                // activer », sans jamais nommer **ce que c'est**. Relevé par la même relecture.
                .then(
                    when {
                        onClick != null && onLongClick != null -> Modifier.combinedClickable(
                            role = Role.Button,
                            // In a selection the tap selects: said so, instead of TalkBack's "activate".
                            onClickLabel = when (selectionnee) {
                                null -> null
                                true -> stringResource(R.string.note_deselect)
                                false -> stringResource(R.string.note_select)
                            },
                            onLongClickLabel = stringResource(
                                if (selectionnee == true) R.string.note_deselect else R.string.note_select,
                            ),
                            onLongClick = onLongClick,
                            onClick = onClick,
                        )
                        onClick != null -> Modifier.clickable(role = Role.Button, onClick = onClick)
                        else -> Modifier
                    },
                )
                .semantics(mergeDescendants = true) {
                    contentDescription = description
                    if (selectionnee != null) selected = selectionnee
                }
                .padding(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selectionnee == true) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = couleurs.primary,
                        modifier = Modifier.padding(end = 6.dp).size(18.dp),
                    )
                }
                if (verrouillee) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = couleurs.error,
                        modifier = Modifier.size(14.dp).padding(end = 0.dp),
                    )
                }
                if (note.pinned && !verrouillee) {
                    Icon(
                        imageVector = Icons.Filled.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                }
                Text(
                    text = titreAffiche,
                    style = MaterialTheme.typography.titleMedium,
                    fontStyle = if (verrouillee) FontStyle.Italic else null,
                    color = if (verrouillee) couleurs.onSurfaceVariant else couleurs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = if (verrouillee || (note.pinned && !verrouillee)) 6.dp else 0.dp),
                )
                if (note.favorite && !verrouillee) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = SemanticColors.favoriteIcon,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            if (!verrouillee && extrait.isNotEmpty()) {
                Text(
                    text = extrait,
                    style = MaterialTheme.typography.bodySmall,
                    color = couleurs.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = formate(note.updatedAt),
                    style = MaterialTheme.typography.labelMedium,
                    color = couleurs.onSurfaceVariant,
                )
                BadgeDeDureeDeVie(vie)
                if (folderName != null) FolderChip(folderName)
                if (!verrouillee && note.tags.isNotEmpty()) {
                    Text(
                        text = note.tags.joinToString(" ") { "#$it" },
                        style = MaterialTheme.typography.labelMedium,
                        color = couleurs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/**
 * The title a list shows for [note]: "Locked note" for a sealed one — never its title, which the
 * column holds empty anyway for `enc_v` 2 — and "Untitled" for an empty one. One rule, so no list can
 * disagree with another on what a vault note reveals.
 */
@Composable
internal fun titreAffiche(note: Note, titreDeCoffre: String? = null): String = when {
    note.isLocked && titreDeCoffre != null -> titreDeCoffre
    note.isLocked -> stringResource(R.string.note_card_locked)
    note.title.isEmpty() -> stringResource(R.string.note_untitled)
    else -> note.title
}

/** D-043: the hourglass and what is left — "5 h", "after reading". Read by TalkBack in the card's description. */
@Composable
private fun BadgeDeDureeDeVie(vie: VieAffichee?) {
    val texte = vie?.court ?: return
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(
            imageVector = Icons.Outlined.Timer,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = texte,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** La puce discrète qui dit d'où vient une note, en vue non filtrée. */
@Composable
private fun FolderChip(label: String, modifier: Modifier = Modifier) {
    val couleurs = MaterialTheme.colorScheme
    // A white chip with a grey border (Patrice, 2026-10-10), not the grey fill it had: it reads the same
    // on a plain card and on a coloured one. `background` is white in the light theme and the screen's
    // own dark in the dark one, where a white chip would glare; the folder name keeps its contrast on
    // both (onSurfaceVariant: 5.4:1 on white, 6.1:1 on the dark background).
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = couleurs.background,
        border = BorderStroke(1.dp, couleurs.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Folder,
                contentDescription = null,
                tint = couleurs.onSurfaceVariant,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontSize = 11.sp,
                color = couleurs.onSurfaceVariant,
                modifier = Modifier.widthIn(max = 120.dp),
            )
        }
    }
}
