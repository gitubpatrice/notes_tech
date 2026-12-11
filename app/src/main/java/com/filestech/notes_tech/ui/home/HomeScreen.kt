package com.filestech.notes_tech.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EnhancedEncryption
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.filestech.notes_tech.R
import com.filestech.notes_tech.domain.model.Note
import com.filestech.notes_tech.domain.model.NoteColor
import com.filestech.notes_tech.domain.model.NoteSortMode
import com.filestech.notes_tech.ui.common.EmptyState
import com.filestech.notes_tech.ui.common.displayName
import com.filestech.notes_tech.ui.common.libelleDeTri
import com.filestech.notes_tech.ui.common.nom
import com.filestech.notes_tech.ui.common.rememberDayFormatter
import com.filestech.notes_tech.ui.common.rememberFolderDisplayName
import com.filestech.notes_tech.ui.editor.FeuilleDeCouleur
import com.filestech.notes_tech.ui.etiquettes.FeuilleDuFiltreDEtiquette
import com.filestech.notes_tech.ui.etiquettes.PuceDuFiltreDEtiquette
import com.filestech.notes_tech.ui.secure.SecureWindowGuard
import com.filestech.notes_tech.ui.theme.CouleursDeNote
import com.filestech.notes_tech.ui.theme.Formes
import com.filestech.notes_tech.ui.theme.SemanticColors
import java.time.Instant
import java.time.ZoneId

/**
 * L'écran d'accueil : la liste des notes, filtrée par dossier ou par recherche.
 *
 * Portage de `ui/screens/home_screen.dart`. Le composable est **sans état** — tout vient de
 * [HomeUiState] et repart par les fonctions passées en argument. C'est ce qui rend la liste
 * testable sans base, sans Hilt et sans appareil.
 */
@Composable
fun HomeScreen(
    state: HomeUiState,
    onQueryChange: (String) -> Unit,
    onSortSelected: (NoteSortMode) -> Unit,
    onOpenNote: (Note) -> Unit,
    /**
     * A long press on a card, or a tap while the list selects (3.3.0): selects the note, or deselects
     * it. 3.1.0's long press opened the note's actions; they are the selection's now ([actionsDeSelection]).
     */
    onSelectionnerNote: (Note) -> Unit,
    /** Every note the selection may take is selected: "Select all" leaves the menu. */
    toutEstSelectionne: Boolean,
    actionsDeSelection: ActionsDeSelection,
    /** "New note": `null` for an empty one — the button —, a template's note otherwise (3.7.0, D-059). */
    onNewNote: (NoteDeModele?) -> Unit,
    onOpenDrawer: () -> Unit,
    /** Back in the archive: the list shown before it (3.5.0 — until then, Back left the app). */
    onQuitterLArchive: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    /** The ⋮ menu's "Open a sealed note" (3.4.0, D-044): the system picker. */
    onOpenSealedNote: () -> Unit,
    onDismissVaultLostBanner: () -> Unit,
    modifier: Modifier = Modifier,
    /** The colour and tag filters (3.7.0, D-053, D-061). */
    filtres: FiltresDeLaListe = FiltresDeLaListe(),
) {
    // Lu une fois : le bouton flottant s'en sert DEUX fois — comme nom accessible et comme libellé
    // visible. Deux appels à `stringResource` diraient la même chose, mais laisseraient croire que
    // les deux valeurs peuvent différer, alors que c'est justement ce qu'il ne faut pas.
    val nomDeLaNouvelleNote = stringResource(R.string.home_new_note)

    // The badge names come from a raw `id → stored name` map: a default inbox name is translated
    // here, at display time, in the language the user chose (notes_tech 2.0.9 parity).
    val nomDuDossier = rememberFolderDisplayName()

    // A vault's titles in clear on screen (D-055): no capture, no thumbnail in the recents — as the vault
    // note's own editor (3-axis audit, 2026-12-06, M2). Released as soon as the list shows none.
    SecureWindowGuard(active = state.titresDeCoffre.isNotEmpty())

    // The archive's months, recomputed only when the list or its order changes. Not while searching the
    // archive (D-051): the results come by relevance, and months over them would repeat and jumble.
    // The colour filter (D-053), applied again here against `coffresOuverts` — the sessions' own flow, always
    // current — on top of the view model's: its state is cached while nobody collects it, and a vault closed
    // meanwhile must not leave its note in a colour's list for the first frame back (`deLaCouleur`).
    val notes = remember(state.notes, state.filtreCouleur, state.coffresOuverts) {
        state.notes.deLaCouleur(state.filtreCouleur, state.coffresOuverts)
    }
    var filtreOuvert by remember { mutableStateOf(false) }
    var filtreDEtiquetteOuvert by remember { mutableStateOf(false) }
    var modelesOuverts by remember { mutableStateOf(false) }
    val enMois = state.archive && state.query.isBlank()
    val lignesDeLArchive = remember(notes, state.sort, enMois) {
        if (enMois) lignesDeLArchive(notes, state.sort, ZoneId.systemDefault()) else emptyList()
    }
    val nomDuMois = rememberFormateurDeMois()
    val carte: @Composable (Note) -> Unit = { note ->
        NoteCard(
            note = note,
            // While the list selects, a tap selects; otherwise it opens the note.
            onClick = { if (state.enSelection) onSelectionnerNote(note) else onOpenNote(note) },
            onLongClick = { onSelectionnerNote(note) },
            selectionnee = if (state.enSelection) note.id in state.selection else null,
            couleur = note.couleurVisible(state.coffresOuverts),
            // D-055: against the vaults open right now, as the colour — never a title of a vault closed.
            titreDeCoffre = state.titresDeCoffre[note.id]?.takeIf { note.folderId in state.coffresOuverts },
            folderName = if (state.showFolderBadge) {
                state.folderNamesById[note.folderId]?.let { nomDuDossier(note.folderId, it) }
            } else {
                null
            },
        )
    }

    // Back leaves the selection first, as in every app that selects — not the app.
    BackHandler(enabled = state.enSelection, onBack = actionsDeSelection.onFermer)
    // 🔴 Then the archive, back to the list shown before it (3.5.0, Patrice on the S9: "dès que je fais retour
    // l'appli se ferme"). The archive reads as a screen of its own; Back left the app from it since 3.3.0.
    // Not while selecting: the selection goes first. The open drawer goes before both (`HomeRoute`).
    BackHandler(enabled = state.archive && !state.enSelection, onBack = onQuitterLArchive)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            if (state.enSelection) {
                BarreDeSelection(
                    selection = state.notesSelectionnees,
                    archive = state.archive,
                    toutEstSelectionne = toutEstSelectionne,
                    actions = actionsDeSelection,
                )
            } else {
                BarreDeLaListe(
                    state,
                    onOpenDrawer,
                    onSortSelected,
                    onOpenSearch,
                    onOpenSettings,
                    onOpenAbout,
                    onOpenSealedNote,
                    onOuvrirLeFiltre = { filtreOuvert = true },
                    onOuvrirLeFiltreDEtiquette = { filtreDEtiquetteOuvert = true },
                    onOuvrirLesModeles = { modelesOuverts = true },
                )
            }
        },
        floatingActionButton = {
            // 🔴🔴 **Le nom accessible est posé sur le BOUTON, pas sur son texte ni sur son icône.**
            //
            // `ExtendedFloatingActionButton` de material3 1.4.0 enveloppe son emplacement `text`
            // dans un `clearAndSetSemantics` : le libellé est **dessiné** (261 × 60 px mesurés) et
            // **absent de l'arbre de sémantique fusionné**, celui que lit un lecteur d'écran.
            // Mesuré sur le S9 le 2026-08-17 : arbre fusionné **0 nœud** portant « Nouvelle note »,
            // arbre non fusionné **1**, sous un nœud `ClearAndSetSemantics = true`. Le bouton
            // s'annonçait donc « bouton », sans nom — là où l'application publiée porte un `label`
            // **et** un `tooltip` (`home_screen.dart:391-396`). C'est une régression de parité.
            //
            // ⚠️ Nommer l'**icône** marchait aussi, et c'était la première correction. Deux
            // relectures externes ont convergé pour la refuser : le libellé appartient à l'action,
            // pas au pictogramme. Une icône nommée devient une source de libellé **de plus** — donc
            // une annonce en double le jour où material3 cesse d'effacer le slot `text`, et un arrêt
            // de focus parasite si son `mergeDescendants` change. Ici la propriété est sur la racine
            // du composant : elle survit aux deux, et au mode réduit où le texte n'est plus composé.
            //
            // Cf. `AccueilTest`, qui exige **exactement un** « Nouvelle note » sur ce nœud — c'est
            // l'assertion qui verra la double annonce si elle apparaît. Et `04-PIEGES.md` §71.
            // Not in the archive, where a note created would not show (it is not archived), nor while
            // selecting, where the bar's gestures are the screen's (3.3.0).
            if (state.archive || state.enSelection) return@Scaffold
            ExtendedFloatingActionButton(
                onClick = { onNewNote(null) },
                shape = Formes.bouton,
                containerColor = SemanticColors.primaryButton,
                contentColor = SemanticColors.onPrimaryButton,
                modifier = Modifier.semantics { contentDescription = nomDeLaNouvelleNote },
                icon = { Icon(Icons.Outlined.EditNote, contentDescription = null) },
                text = { Text(nomDeLaNouvelleNote) },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.vaultLostCount > 0) {
                BanniereBrouillonsPerdus(state.vaultLostCount, onDismissVaultLostBanner)
            }
            // Each list searches what it shows: here the notes that are not archived (D-036), in the archive
            // the archived ones alone (D-051, 3.5.0, issue #72) — and the field says which.
            val indication = if (state.archive) R.string.home_search_archive_hint else R.string.home_search_hint
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                label = { Text(stringResource(indication)) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.search_clear),
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 4.dp),
            )
            state.filtreCouleur?.let { couleur -> PuceDuFiltre(couleur, onRetirer = { filtres.couleur(null) }) }
            state.filtreEtiquette?.let { etiquette -> PuceDuFiltreDEtiquette(etiquette) { filtres.etiquette(null) } }

            when {
                state.loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }

                state.failed -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text(
                        text = stringResource(R.string.home_load_error),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(24.dp),
                    )
                }

                notes.isEmpty() -> ListeVide(state, { onNewNote(null) }, filtres)

                else -> LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 12.dp,
                        top = 4.dp,
                        end = 12.dp,
                        // Assez de marge basse pour que la dernière note ne finisse pas sous le
                        // bouton flottant, où elle serait invisible et intouchable.
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // `key = { it.id }` stabilise l'identité des éléments entre recompositions.
                    // Sans clé, un changement de filtre réassocie les états par position, et les
                    // cartes se réutilisent pour la mauvaise note.
                    // The archive is cut into months (3.3.0); the other lists, and its search, are not.
                    if (enMois) {
                        items(lignesDeLArchive, key = { it.cle }) { ligne ->
                            when (ligne) {
                                is LigneDeLArchive.Mois -> IntertitreDeMois(nomDuMois(ligne.mois))
                                is LigneDeLArchive.Carte -> carte(ligne.note)
                            }
                        }
                    } else {
                        items(notes, key = { it.id }) { note -> carte(note) }
                    }
                }
            }
        }
    }

    if (filtreOuvert) {
        FeuilleDeCouleur(
            actuelle = state.filtreCouleur,
            dansUnCoffre = false,
            onChoisir = { couleur ->
                filtreOuvert = false
                filtres.couleur(couleur)
            },
            onDismiss = { filtreOuvert = false },
            titre = R.string.home_filter_color,
            libelleNeutre = R.string.home_filter_color_all,
        )
    }

    if (filtreDEtiquetteOuvert) {
        FeuilleDuFiltreDEtiquette(
            etiquettes = state.etiquettes,
            actuelle = state.filtreEtiquette,
            onChoisir = { etiquette ->
                filtreDEtiquetteOuvert = false
                filtres.etiquette(etiquette)
            },
            onDismiss = { filtreDEtiquetteOuvert = false },
        )
    }

    if (modelesOuverts) {
        val ressources = LocalResources.current
        val jour = rememberDayFormatter()
        FeuilleDesModeles(
            onChoisir = { modele ->
                modelesOuverts = false
                onNewNote(modele.ecrire(ressources::getString, jour(Instant.now())))
            },
            onDismiss = { modelesOuverts = false },
        )
    }
}

/**
 * The colour filter on (3.7.0, D-053): its colour, and a tap removes it. Shown above the list so that no
 * note looks gone — the reason a filter kept across folders is acceptable.
 */
@Composable
private fun PuceDuFiltre(couleur: NoteColor, onRetirer: () -> Unit) {
    val teinte = CouleursDeNote.teinte(couleur, MaterialTheme.colorScheme)
    InputChip(
        selected = true,
        onClick = onRetirer,
        label = { Text(stringResource(R.string.home_filter_active, stringResource(couleur.nom()))) },
        leadingIcon = {
            Box(
                Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(teinte.fond)
                    .border(1.dp, teinte.bord, CircleShape),
            )
        },
        trailingIcon = {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.home_filter_clear),
                modifier = Modifier.size(18.dp),
            )
        },
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
    )
}

/** A filter that keeps no note: what it is ([filtre]), and a button that removes it. */
@Composable
private fun ListeVideDuFiltre(titre: String, filtre: String, retirer: String, onRetirer: () -> Unit) {
    EmptyState(
        icon = Icons.Outlined.FilterAltOff,
        title = titre,
        subtitle = filtre,
        action = {
            TextButton(onClick = onRetirer, shape = Formes.bouton) {
                Text(retirer)
            }
        },
    )
}

@Composable
private fun ListeVide(state: HomeUiState, onNewNote: () -> Unit, filtres: FiltresDeLaListe) {
    // A filter that keeps nothing says so, and offers to remove itself: the tag's (D-061), then the colour's
    // (D-053) — both on, the list may stay empty once the tag's is removed, and then says the colour's.
    if (state.filtreEtiquette != null) {
        ListeVideDuFiltre(
            titre = stringResource(R.string.home_filter_tag_empty),
            filtre = stringResource(R.string.home_filter_tag_active, state.filtreEtiquette),
            retirer = stringResource(R.string.home_filter_tag_clear),
            onRetirer = { filtres.etiquette(null) },
        )
        return
    }
    if (state.filtreCouleur != null) {
        ListeVideDuFiltre(
            titre = stringResource(R.string.home_filter_empty),
            filtre = stringResource(R.string.home_filter_active, stringResource(state.filtreCouleur.nom())),
            retirer = stringResource(R.string.home_filter_clear),
            onRetirer = { filtres.couleur(null) },
        )
        return
    }
    val enRecherche = state.query.isNotEmpty()
    // A search with no result says so, in the archive too (D-051): not "the archive is empty".
    if (state.archive && !enRecherche) {
        EmptyState(
            icon = Icons.Outlined.Archive,
            title = stringResource(R.string.archive_empty_title),
            subtitle = stringResource(R.string.archive_empty_subtitle),
        )
        return
    }
    EmptyState(
        icon = if (enRecherche) Icons.Outlined.SearchOff else Icons.Outlined.NoteAlt,
        title = when {
            enRecherche -> stringResource(R.string.search_empty)
            state.currentFolder != null -> stringResource(R.string.home_no_notes_in)
            else -> stringResource(R.string.home_no_notes)
        },
        subtitle = if (enRecherche) {
            stringResource(R.string.search_try_other)
        } else {
            stringResource(R.string.home_start_writing)
        },
        action = if (enRecherche) {
            null
        } else {
            {
                // Le bouton flottant existe déjà, mais il reste peu visible au premier lancement
                // et sur tablette. Un appel à l'action dans l'état vide est ce qui fait créer la
                // première note.
                TextButton(onClick = onNewNote, shape = Formes.bouton) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Text(
                        text = stringResource(R.string.home_new_note),
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        },
    )
}

/**
 * La bannière des modifications perdues parce qu'un coffre s'est verrouillé pendant une sauvegarde.
 *
 * ⚠️ C'est le seul signalement d'une **perte de données silencieuse** : l'utilisateur a tapé,
 * l'écran s'est comporté normalement, et le texte n'existe nulle part. Sans cette bannière, il ne
 * l'apprendrait qu'en rouvrant la note.
 */
@Composable
private fun BanniereBrouillonsPerdus(count: Int, onDismiss: () -> Unit) {
    val couleurs = MaterialTheme.colorScheme
    Surface(color = couleurs.errorContainer, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 10.dp, end = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = couleurs.onErrorContainer,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = pluralStringResource(R.plurals.home_vault_lost_banner, count, count),
                style = MaterialTheme.typography.bodySmall,
                color = couleurs.onErrorContainer,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onDismiss, shape = Formes.bouton) {
                Text(text = stringResource(R.string.common_ok), color = couleurs.onErrorContainer)
            }
        }
    }
}

@Composable
private fun MenuDeTri(ouvert: Boolean, actif: NoteSortMode, onDismiss: () -> Unit, onSelect: (NoteSortMode) -> Unit) {
    DropdownMenu(expanded = ouvert, onDismissRequest = onDismiss) {
        for (mode in NoteSortMode.entries) {
            DropdownMenuItem(
                text = { Text(stringResource(libelleDeTri(mode))) },
                leadingIcon = {
                    RadioButton(selected = mode == actif, onClick = null)
                },
                onClick = { onSelect(mode) },
            )
        }
    }
}

/**
 * Le libellé d'un mode de tri.
 *
 * ⚠️ `when` **exhaustif** et non une table : ajouter un mode sans lui donner de libellé doit échouer
 * à la compilation. Une table aurait rendu un menu avec une entrée vide.
 *
 * ## ✅ Six modes, six libellés DISTINCTS — corrigé des deux côtés
 *
 * L'application publiée fait correspondre `createdDesc` au libellé de `updatedDesc` et `createdAsc`
 * à celui de `updatedAsc` : son menu affiche « Plus récent d'abord » **deux fois** et « Plus ancien
 * d'abord » deux fois, sur six lignes. Rien n'y distingue un tri par date de modification d'un tri
 * par date de création, et la position du bouton radio est le seul indice de ce qu'on a choisi.
 *
 * Ce portage l'avait **reproduit**, la parité étant le critère de sortie de la phase 8. Patrice a
 * tranché le 2026-08-14 : corriger. Les deux clés existantes ont changé de **valeur** plutôt que
 * d'être doublées par deux nouvelles — « Plus récent d'abord » à côté de « Créée — plus récente
 * d'abord » aurait laissé deviner que la première parle de modification.
 *
 * ⚠️ Corrigé **aussi dans `notes_tech`** (commit `24bc67e`), sans quoi les deux versions
 * divergeraient à la comparaison de la phase 8. Cf. `docs/05-PARITE.md`.
 */

/**
 * The list's own top bar: the drawer, the title — the app, a folder, or the archive (3.3.0) —, the sort,
 * the search screen and the ⋮ menu. Out of [HomeScreen] since 3.3.0, when the selection got its own
 * bar ([BarreDeSelection]) in its place.
 */
@Composable
private fun BarreDeLaListe(
    state: HomeUiState,
    onOpenDrawer: () -> Unit,
    onSortSelected: (NoteSortMode) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenSealedNote: () -> Unit,
    onOuvrirLeFiltre: () -> Unit,
    onOuvrirLeFiltreDEtiquette: () -> Unit,
    onOuvrirLesModeles: () -> Unit,
) {
    var menuOuvert by remember { mutableStateOf(false) }
    var triOuvert by remember { mutableStateOf(false) }

    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onOpenDrawer) {
                Icon(
                    imageVector = Icons.Outlined.Sort,
                    contentDescription = stringResource(R.string.home_folders),
                )
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Signature Files Tech : le damier n'accompagne QUE le nom de
                // l'application. Quand un filtre est actif, le titre devient le nom du
                // dossier ; y laisser le logo reviendrait à dire que ce dossier EST
                // l'application. Même règle que la version Flutter publiée.
                //
                // ⚠️ `contentDescription = null` : l'image est **décorative**. Le texte
                // juste à côté porte déjà le nom, et un lecteur d'écran qui annoncerait
                // « logo Notes Tech, Notes Tech » le dirait deux fois.
                // The archive is no folder, but no more the app itself than a folder is (3.3.0).
                if (state.currentFolder == null && !state.archive) {
                    Image(
                        painter = painterResource(R.drawable.logo_damier),
                        contentDescription = null,
                        modifier = Modifier
                            // 22 dp et non 26 : la valeur de la version Flutter paraissait
                            // trop grande une fois rendue par Compose, jugee sur appareil
                            // le 2026-08-20. Ecart assume, et deliberement mesure a l'oeil :
                            // aucun test ne dit si un logo est trop gros.
                            .size(22.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Text(
                    // Le titre porte le nom du dossier quand un filtre est actif — c'est
                    // le seul endroit où l'utilisateur voit ce qu'il regarde.
                    text = when {
                        state.archive -> stringResource(R.string.archive_title)
                        else -> state.currentFolder?.displayName() ?: stringResource(R.string.app_title)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    // ⚠️ `fill = false` : le texte prend la place qu'il lui faut sans
                    // pousser le logo hors de la barre sur un nom de dossier long.
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .semantics { heading() },
                )
            }
        },
        actions = {
            IconButton(onClick = { triOuvert = true }) {
                Icon(
                    imageVector = Icons.Outlined.Sort,
                    contentDescription = stringResource(R.string.home_sort_mode),
                )
            }
            MenuDeTri(
                ouvert = triOuvert,
                actif = state.sort,
                onDismiss = { triOuvert = false },
                onSelect = {
                    triOuvert = false
                    onSortSelected(it)
                },
            )
            IconButton(onClick = onOpenSearch) {
                Icon(
                    imageVector = Icons.Outlined.TravelExplore,
                    contentDescription = stringResource(R.string.search_title),
                )
            }
            IconButton(onClick = { menuOuvert = true }) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    // 🔴 **Ce bouton ouvre un MENU, il ne va pas aux réglages.** Il portait
                    // `settings_title`, c'est-à-dire le nom d'**une** de ses deux entrées :
                    // un lecteur d'écran annonçait « Réglages, bouton », et l'activer
                    // donnait un menu. L'application publiée y met le `moreButtonTooltip`
                    // de la plateforme (`home_screen.dart:361`) ; Compose n'expose pas
                    // d'équivalent public, d'où cette chaîne. Cf. `04-PIEGES.md` §73.
                    contentDescription = stringResource(R.string.common_more_options),
                )
            }
            DropdownMenu(expanded = menuOuvert, onDismissRequest = { menuOuvert = false }) {
                // 3.7.0 (D-059): first, the other way to write a note — not in the archive, as the button,
                // where a note created would not show.
                if (!state.archive) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.home_new_from_template)) },
                        leadingIcon = { Icon(Icons.Outlined.PostAdd, contentDescription = null) },
                        onClick = {
                            menuOuvert = false
                            onOuvrirLesModeles()
                        },
                    )
                }
                // 3.7.0 (D-053): in the menu, not as an icon — the bar's icons already crush the title (Q1).
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.home_filter_color)) },
                    leadingIcon = { Icon(Icons.Outlined.FilterAlt, contentDescription = null) },
                    onClick = {
                        menuOuvert = false
                        onOuvrirLeFiltre()
                    },
                )
                // 3.7.0 (D-061): beside the colour's. Offered with no tag yet too: its sheet says where tags
                // are added.
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.home_filter_tag)) },
                    leadingIcon = { Icon(Icons.Outlined.Tag, contentDescription = null) },
                    onClick = {
                        menuOuvert = false
                        onOuvrirLeFiltreDEtiquette()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.settings_title)) },
                    leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                    onClick = {
                        menuOuvert = false
                        onOpenSettings()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.about_title)) },
                    leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                    onClick = {
                        menuOuvert = false
                        onOpenAbout()
                    },
                )
                // 3.4.0 (D-044): a sealed note saved on the phone — "Open with" is the other way in.
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.home_open_sealed)) },
                    leadingIcon = { Icon(Icons.Outlined.EnhancedEncryption, contentDescription = null) },
                    onClick = {
                        menuOuvert = false
                        onOpenSealedNote()
                    },
                )
            }
        },
    )
}

/**
 * A month's heading in the archive (3.3.0): a heading for TalkBack too, so that its users jump from
 * month to month as others scroll to them.
 */
@Composable
private fun IntertitreDeMois(texte: String) {
    Text(
        text = texte,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, top = 12.dp, bottom = 2.dp)
            .semantics { heading() },
    )
}
