package com.filestech.notes_tech.ui.editor

import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.filestech.notes_tech.R
import com.filestech.notes_tech.data.local.dao.NoteLinkRow
import com.filestech.notes_tech.data.repository.NotesRepository
import com.filestech.notes_tech.domain.markdown.LinkTarget
import com.filestech.notes_tech.domain.model.Folder
import com.filestech.notes_tech.domain.model.Note
import com.filestech.notes_tech.domain.model.VaultDescriptor
import com.filestech.notes_tech.domain.model.VaultMode
import com.filestech.notes_tech.ui.CHAMP_DE_SAISIE
import com.filestech.notes_tech.ui.actionnablesSansNom
import com.filestech.notes_tech.ui.actionsPerduesALaFusion
import com.filestech.notes_tech.ui.champsDeSaisieSansNom
import com.filestech.notes_tech.ui.theme.NotesTechTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

/**
 * **Ce que l'éditeur annonce, et ce qu'il montre selon son état.**
 *
 * Cinquième ligne d'écran de `docs/05-PARITE.md`, et la plus grosse du portage — l'écran où
 * l'utilisateur passe son temps, et le seul qui **écrit** des notes.
 *
 * `NoteEditorScreen` a été rendu **sans état** pour ce fichier, comme les quatre écrans précédents.
 * Ici ce ne sont pas une ou deux fenêtres rares qu'il rend atteignables mais **six états** qu'aucun
 * pilotage d'application n'obtient sans abîmer une vraie base : les quatre issues de chargement
 * (introuvable, dossier coffre disparu, contenu abîmé, coffre refermé pendant la frappe), l'échec
 * d'enregistrement, et sa raison nommée.
 *
 * ## 🔴🔴 Les deux défauts que cette ligne a trouvés
 *
 * 1. **Les deux zones de saisie n'avaient AUCUN nom accessible dès qu'elles portaient du texte.**
 *    Elles n'avaient qu'un `placeholder`, qui disparaît à la première lettre — de l'écran **et** de
 *    l'arbre de sémantique. Un lecteur d'écran annonçait deux champs anonymes sur une note ouverte.
 *    Sur une note **vide**, le placeholder est là et nomme le champ : c'est l'état sous lequel cet
 *    écran a toujours été relu, et l'état où le défaut n'existe pas. Le publié porte `labelText` sur
 *    les deux. `04-PIEGES.md` §80.
 * 2. **Le titre n'était pas plafonné à la saisie**, alors que le publié le plafonne à 200 caractères
 *    par un `LengthLimitingTextInputFormatter`. Au-delà, `saveEdits` refuse — **le titre et le corps
 *    ensemble**, puisque c'est un seul appel — donc plus rien ne s'enregistrait. §81.
 *
 * ⚠️ Aucun des deux n'était visible à la relecture, et **aucun des deux balayages existants ne
 * pouvait les voir** : `actionnablesSansNom` exclut délibérément les nœuds portant un `EditableText`,
 * et `actionsPerduesALaFusion` ne regarde que les actionnables. D'où le troisième instrument,
 * `champsDeSaisieSansNom`, et son témoin.
 */
@RunWith(AndroidJUnit4::class)
class EditeurTest {

    @get:Rule
    val regle = createAndroidComposeRule<ComponentActivity>()

    private val sorties = mutableListOf<Unit>()
    private val titres = mutableListOf<String>()
    private val contenus = mutableListOf<String>()
    private val curseurs = mutableListOf<TextRange>()
    private val dictees = mutableListOf<Unit>()
    private val insertionsDeLien = mutableListOf<Unit>()
    private val gestesDeMiseEnForme = mutableListOf<GesteDeMiseEnForme>()
    private val casesBasculees = mutableListOf<Int>()
    private val annulations = mutableListOf<Unit>()
    private val retablissements = mutableListOf<Unit>()
    private val epingles = mutableListOf<Boolean>()
    private val favoris = mutableListOf<Boolean>()
    private val infos = mutableListOf<Unit>()
    private val deplacements = mutableListOf<Unit>()
    private val archivages = mutableListOf<Boolean>()
    private val couleurs = mutableListOf<Unit>()
    private val etiquettes = mutableListOf<Unit>()
    private val exports = mutableListOf<Unit>()
    private val versionsOuvertes = mutableListOf<Unit>()
    private val duplications = mutableListOf<Unit>()
    private val impressions = mutableListOf<Unit>()
    private val copies = mutableListOf<Unit>()
    private val corbeilles = mutableListOf<Unit>()
    private val suppressions = mutableListOf<Unit>()
    private val notesOuvertes = mutableListOf<String>()
    private val fantomes = mutableListOf<String>()
    private val basculements = mutableListOf<Boolean>()
    private val liensDeLApercu = mutableListOf<LinkTarget>()

    private fun texte(id: Int): String = regle.activity.getString(id)

    private val etatCourant = mutableStateOf(EditorUiState())
    private val liensCourants = mutableStateOf(PanneauDeLiens())
    private val dicteeCourante = mutableStateOf(false)

    /** Held here, as the Route holds it: "Edit" and the tick really switch the screen. */
    private val lectureCourante = mutableStateOf(false)

    /** Held here too, as the Route holds `clavierALOuverture`: given once, then given back. */
    private val ecritureAOuverture = mutableStateOf(false)

    private var pose = false

    /** @param hauteurDeFenetre the screen laid out in a window this tall; the whole activity if `null`. */
    private fun poser(
        etat: EditorUiState,
        liens: PanneauDeLiens = PanneauDeLiens(),
        dicteeActive: Boolean = false,
        lecture: Boolean = false,
        hauteurDeFenetre: Dp? = null,
        ecrireALOuverture: Boolean = false,
    ) {
        if (pose) {
            regle.runOnIdle {
                etatCourant.value = etat
                liensCourants.value = liens
                dicteeCourante.value = dicteeActive
                lectureCourante.value = lecture
                ecritureAOuverture.value = ecrireALOuverture
            }
            regle.waitForIdle()
            return
        }
        etatCourant.value = etat
        liensCourants.value = liens
        dicteeCourante.value = dicteeActive
        lectureCourante.value = lecture
        ecritureAOuverture.value = ecrireALOuverture
        pose = true
        regle.setContent {
            NotesTechTheme {
                Box(if (hauteurDeFenetre == null) Modifier else Modifier.height(hauteurDeFenetre)) {
                    NoteEditorScreen(
                        state = etatCourant.value,
                        liens = liensCourants.value,
                        messages = remember { SnackbarHostState() },
                        dicteeActive = dicteeCourante.value,
                        onQuitter = { sorties += Unit },
                        onTitreChange = { titres += it.text },
                        onContenuChange = {
                            contenus += it.text
                            curseurs += it.selection
                        },
                        gestes = GestesDEcriture(
                            dicter = { dictees += Unit },
                            insererUnLien = { insertionsDeLien += Unit },
                            mettreEnForme = { gestesDeMiseEnForme += it },
                            basculerCase = { casesBasculees += it },
                            annuler = { annulations += Unit },
                            retablir = { retablissements += Unit },
                        ),
                        onEpingler = { epingles += it },
                        onFavori = { favoris += it },
                        onInfos = { infos += Unit },
                        onDeplacer = { deplacements += Unit },
                        onArchiver = { archivages += it },
                        feuilles = FeuillesDeLaFiche(
                            couleur = { couleurs += Unit },
                            etiquettes = { etiquettes += Unit },
                            dureeDeVie = {},
                            partageScelle = {},
                            versions = { versionsOuvertes += Unit },
                            dupliquer = { duplications += Unit },
                            imprimer = { impressions += Unit },
                        ),
                        onExporter = { exports += Unit },
                        onCopier = { copies += Unit },
                        onCorbeille = { corbeilles += Unit },
                        onSupprimerDefinitivement = { suppressions += Unit },
                        onOuvrirNote = { notesOuvertes += it },
                        onLienFantome = { fantomes += it },
                        lecture = lectureCourante.value,
                        onModifier = {
                            basculements += false
                            lectureCourante.value = false
                        },
                        onTerminer = {
                            basculements += true
                            lectureCourante.value = true
                        },
                        onLienDeLApercu = { liensDeLApercu += it },
                        rechercheALOuverture = null,
                        ecrireALOuverture = ecritureAOuverture.value,
                        onEcritureOuverte = { ecritureAOuverture.value = false },
                    )
                }
            }
        }
        regle.waitForIdle()
    }

    // ------------------------------------------------------------------ les trois balayages

    /**
     * 🔴🔴 **Le défaut §80 lui-même : les deux champs de l'éditeur portent un nom, note remplie.**
     *
     * ⚠️ L'état posé est celui qui **discrimine** : une note qui a un titre et un corps. Sur une note
     * vide, le placeholder nomme le champ et cette assertion passerait avec le défaut **comme sans** —
     * exactement la faute d'assertion vacante relevée deux fois le 2026-08-17. Le témoin de
     * l'instrument, lui, pose les trois formes côte à côte ([com.filestech.notes_tech.ui.BalayageDAccessibiliteTest]).
     */
    @Test
    fun aucun_champ_de_saisie_de_l_editeur_n_est_sans_nom() {
        poser(noteChargee())

        assertThat(regle.champsDeSaisieSansNom()).isEmpty()
        // The body is an EditText since 3.2.0, which the sweep — Compose's semantics — does not see:
        // its name is read where TalkBack reads it, note filled.
        val nom = regle.runOnUiThread {
            checkNotNull(champDuCorpsDe(regle.activity)).createAccessibilityNodeInfo().hintText
        }
        assertThat(nom?.toString()).isEqualTo(texte(R.string.note_editor_content))
    }

    /** Le balayage §71, sur l'état qui porte le plus d'actionnables. */
    @Test
    fun aucun_element_actionnable_de_l_editeur_n_est_sans_nom() {
        poser(noteChargee(), liens = liensComplets())

        assertThat(regle.actionnablesSansNom()).isEmpty()
    }

    /**
     * Le même balayage, **menu de débordement ouvert** : six entrées de plus, dont deux dont le
     * libellé suit l'état de la note.
     */
    @Test
    fun aucun_element_actionnable_du_menu_de_debordement_n_est_sans_nom() {
        poser(noteChargee())

        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).performClick()
        regle.waitForIdle()

        assertThat(regle.actionnablesSansNom()).isEmpty()
    }

    /** Le filet de régression de §74 : aucune action perdue au nœud fusionné qui l'annonce. */
    @Test
    fun aucune_action_de_l_editeur_n_est_perdue_a_la_fusion() {
        poser(noteChargee(), liens = liensComplets())

        assertThat(regle.actionsPerduesALaFusion()).isEmpty()
    }

    // ------------------------------------------------- §81, le plafond du titre à la saisie

    /**
     * 🔴 **Coller un paragraphe dans le titre ne peut plus bloquer tous les enregistrements.**
     *
     * Le plafond est celui du dépôt, [NotesRepository.TITLE_MAX_LENGTH], et le publié l'applique au
     * champ (`LengthLimitingTextInputFormatter`). Sans lui, `saveEdits` refusait **le titre et le
     * corps ensemble** à chaque tentative, et le texte tapé ensuite n'était écrit nulle part.
     *
     * ⚠️ Le témoin est dans le même test : une saisie **sous** la limite doit remonter **intacte**.
     * Sans lui, l'assertion passerait sur un champ qui refuserait tout.
     */
    @Test
    fun un_titre_colle_au_dela_de_la_limite_est_plafonne_et_une_saisie_courte_passe_intacte() {
        poser(noteChargee(titre = ""))

        champDuTitre().performTextInput("x".repeat(NotesRepository.TITLE_MAX_LENGTH + 100))
        assertThat(titres.last()).hasLength(NotesRepository.TITLE_MAX_LENGTH)

        // Le témoin : sous la limite, rien n'est touché.
        champDuTitre().performTextInput("court")
        assertThat(titres.last()).isEqualTo("court")
    }

    /**
     * 🔴🔴 **Tout sélectionner puis coller sur un titre EXISTANT : le geste passe, tronqué.**
     *
     * Le test précédent part d'un champ **vide** — et un champ vide passe n'importe quelle garde qui
     * regarde le texte en place. C'est ce qui a masqué, le temps d'une relecture, une règle qui
     * **refusait tout remplacement** débordant : écraser un titre par un autre ne faisait plus rien,
     * en silence, alors que le même collage dans un champ vierge fonctionnait.
     *
     * ⚠️ Relevé par une relecture externe (Gemini Pro, 2026-08-17) sur le correctif d'une **autre**
     * relecture. *Le choix des données initiales d'un test peut désarmer la garde qu'il croit
     * mesurer.*
     */
    @Test
    fun ecraser_un_titre_existant_par_un_collage_trop_long_le_tronque_au_lieu_de_l_ignorer() {
        poser(noteChargee(titre = "A".repeat(150)))

        champDuTitre().performTextReplacement("x".repeat(NotesRepository.TITLE_MAX_LENGTH + 100))

        assertThat(titres.last()).hasLength(NotesRepository.TITLE_MAX_LENGTH)
        assertThat(titres.last()).doesNotContain("A")
    }

    /**
     * **Un titre déjà plus long que la limite n'est pas FIGÉ : le raccourcir passe.**
     *
     * C'est le seul chemin qui débloque l'enregistrement d'une note dont le titre hérité dépasse, et
     * une garde de saisie mal écrite le fermerait — un champ qui refuse tout est aussi bloquant qu'un
     * champ qui tronque.
     *
     * ## ⚠️⚠️ Ce que ce test NE mesure pas, et pourquoi — mesuré, pas supposé
     *
     * L'autre moitié de la règle — *ce qui ferait grandir un titre déjà au plafond est refusé* — n'est
     * **pas mesurable ici**, et deux gestes l'ont établi sur le S9, sur un titre de 250 caractères :
     *
     * | Geste | Candidat remonté au rappel |
     * |---|---|
     * | `performTextInput("x")` | **250** caractères — `x` + 249 des 250 anciens |
     * | `performTextInput("x" × 300)` | **250** caractères, tous des `x` |
     *
     * Dans ce harnais — un champ **contrôlé** dont l'état n'est jamais réécrit, puisque le rappel se
     * contente d'enregistrer ce qu'il reçoit — le candidat n'excède **jamais** la longueur du texte en
     * place. Aucune saisie ne peut donc produire la croissance que la garde refuse : le test serait
     * **vacant**, et il passerait avec la garde comme sans.
     *
     * 🔧 D'où la table de cas JVM, [PlafondDuTitreTest], qui exerce la règle **là où les longueurs se
     * choisissent**. C'est la leçon §76 sous une autre forme : deux niveaux de test, parce qu'un seul
     * aurait été vacant — et la raison est ici une **mesure**, pas une précaution de principe.
     */
    @Test
    fun un_titre_deja_trop_long_peut_toujours_etre_raccourci() {
        poser(noteChargee(titre = "A".repeat(NotesRepository.TITLE_MAX_LENGTH + 50)))

        champDuTitre().performTextClearance()

        assertThat(titres.last()).isEmpty()
    }

    // ---------------------------------------------------------- les issues de chargement

    /**
     * Pendant le chargement, un indicateur **nommé** — et aucun champ de saisie.
     *
     * ⚠️ L'assertion négative a son témoin juste après : la même note chargée montre bien ses champs.
     * Sans lui, elle passerait sur un écran qui n'en afficherait jamais.
     */
    @Test
    fun pendant_le_chargement_l_ecran_annonce_qu_il_charge_et_ne_montre_aucun_champ() {
        poser(EditorUiState(loading = true))

        regle.onNodeWithContentDescription(texte(R.string.common_loading)).assertIsDisplayed()
        assertThat(regle.onAllNodes(hasSetTextAction()).fetchSemanticsNodes()).isEmpty()
        champDuCorps().assertDoesNotExist()

        poser(noteChargee())
        // The title, a Compose field; the body, Android's own (3.2.0).
        assertThat(regle.onAllNodes(hasSetTextAction()).fetchSemanticsNodes()).hasSize(1)
        champDuCorps().assertExists()
    }

    /**
     * 🔴 **Une note qu'on n'a pas pu ouvrir ne propose AUCUNE action de barre.**
     *
     * Épingler, mettre en favori, insérer un lien ou « Terminé » dans un contenu jamais déchiffré n'a
     * aucun sens — c'est un relevé CONFIRMÉ par une relecture externe du 2026-08-15, et cette ligne
     * de parité est la première à le **mesurer**.
     *
     * ⚠️ Et la ligne d'état ne dit surtout pas « Enregistré » : `loadError` compte comme un échec pour
     * elle, sans quoi l'écran affichait une coche rassurante **par-dessus** un corps qui dit
     * « impossible d'ouvrir ». Deux récits concurrents, et le faux était le rassurant.
     *
     * Le témoin est la note chargée, qui porte bien les quatre actions.
     */
    @Test
    fun une_note_illisible_n_offre_aucune_action_et_ne_s_annonce_pas_enregistree() {
        poser(EditorUiState(loading = false, note = note("a"), loadError = R.string.note_editor_error_load_generic))

        regle.onNodeWithText(texte(R.string.note_editor_error_load_generic)).assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.note_editor_saved)).assertDoesNotExist()
        ACTIONS_DE_BARRE.forEach { regle.onNodeWithContentDescription(texte(it)).assertDoesNotExist() }

        // Le témoin : les quatre actions existent bien sur une note ouverte, et l'état s'y affiche.
        poser(noteChargee())
        regle.onNodeWithText(texte(R.string.note_editor_saved)).assertIsDisplayed()
        ACTIONS_DE_BARRE.forEach { regle.onNodeWithContentDescription(texte(it)).assertIsDisplayed() }
    }

    /**
     * Les quatre issues de chargement portent **quatre messages distincts**, et pas un seul.
     *
     * 🔴 C'était le défaut de la phase 5 : toutes tombaient sur « demander le secret », y compris un
     * coffre **auto-détruit** — on invitait donc à saisir un code pour des notes qui n'existent plus.
     */
    @Test
    fun chaque_issue_de_chargement_a_son_propre_message() {
        poser(EditorUiState(loading = false, notFound = true))
        regle.onNodeWithText(texte(R.string.note_editor_error_not_found)).assertIsDisplayed()

        poser(
            EditorUiState(
                loading = false,
                note = note("a"),
                loadError = R.string.note_editor_error_vault_folder_missing,
            ),
        )
        regle.onNodeWithText(texte(R.string.note_editor_error_vault_folder_missing)).assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.note_editor_error_not_found)).assertDoesNotExist()

        poser(EditorUiState(loading = false, note = note("a"), lockedVault = dossier()))
        regle.onNodeWithText(texte(R.string.note_card_locked)).assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.note_editor_error_vault_relocked_during_edit)).assertDoesNotExist()

        // Le coffre s'est refermé PENDANT la frappe : le même écran, plus la phrase qui dit ce qui
        // vient d'être perdu. C'est le témoin de l'assertion négative ci-dessus.
        poser(
            EditorUiState(
                loading = false,
                note = note("a"),
                lockedVault = dossier(),
                lostToVaultLock = true,
            ),
        )
        regle.onNodeWithText(texte(R.string.note_editor_error_vault_relocked_during_edit)).assertIsDisplayed()
    }

    // ------------------------------------------------------ l'état de l'enregistrement

    /**
     * 🔴 **Rien du tout quand l'enregistrement a échoué** — ni « Enregistré », ni « Enregistrement… ».
     *
     * `saving` retombe à `false` sur un échec comme sur une réussite : la ligne affichait donc
     * « Enregistré », coche comprise, **au-dessus de la bannière rouge qui dit le contraire**.
     *
     * ⚠️ L'état qui discrimine est `saveFailed` **avec** `saving = false` — celui où les deux récits
     * se contredisent. Le témoin est le même état sans l'échec.
     */
    @Test
    fun un_echec_d_enregistrement_tait_la_ligne_d_etat_et_affiche_sa_banniere() {
        poser(noteChargee().copy(saveFailed = true))

        regle.onNodeWithText(texte(R.string.note_editor_saved)).assertDoesNotExist()
        regle.onNodeWithText(texte(R.string.note_editor_saving)).assertDoesNotExist()
        regle.onNodeWithText(texte(R.string.note_editor_error_save_failed)).assertIsDisplayed()

        // Le témoin : sans échec, la ligne d'état parle et la bannière disparaît.
        poser(noteChargee())
        regle.onNodeWithText(texte(R.string.note_editor_saved)).assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.note_editor_error_save_failed)).assertDoesNotExist()
    }

    /**
     * 🔴 **La raison REMPLACE le message générique**, elle ne s'y ajoute pas.
     *
     * Afficher les deux ferait lire « Échec de sauvegarde. Titre trop long » — la première moitié
     * n'apprend rien que la seconde ne dise mieux. Et `error_note_title_too_long` dit, elle, ce qu'il
     * faut faire pour débloquer un enregistrement qui échoue indéfiniment.
     */
    @Test
    fun la_raison_connue_d_un_echec_remplace_le_message_generique() {
        poser(noteChargee().copy(saveFailed = true, saveFailureReason = R.string.error_note_title_too_long))

        regle.onNodeWithText(texte(R.string.error_note_title_too_long)).assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.note_editor_error_save_failed)).assertDoesNotExist()
    }

    /** Pendant un enregistrement, la ligne le dit — et le nom du dossier reste affiché. */
    @Test
    fun pendant_un_enregistrement_la_ligne_le_dit_sans_effacer_le_nom_du_dossier() {
        poser(noteChargee().copy(saving = true))

        regle.onNodeWithText(texte(R.string.note_editor_saving)).assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.note_editor_saved)).assertDoesNotExist()
        regle.onNodeWithText(NOM_DU_DOSSIER).assertIsDisplayed()
        regle.onNode(INDICATEUR_D_ACTIVITE).assertIsDisplayed()
    }

    // --------------------------------------------------------------- les sorties et la barre

    /**
     * **Les deux sorties de la barre font le MÊME geste**, et c'est voulu : vider puis quitter.
     *
     * La flèche et la coche « Terminé » ne sont pas redondantes pour autant — le publié a ajouté la
     * seconde sur un retour utilisateur daté, parce que *sans bouton visible, on ne sait pas qu'on
     * peut quitter sans risque* quand l'enregistrement est automatique.
     */
    @Test
    fun the_arrow_leaves_and_the_tick_ends_the_writing_without_leaving() {
        poser(noteChargee())

        regle.onNodeWithContentDescription(texte(R.string.common_close)).performClick()
        assertThat(sorties).hasSize(1)

        // 3.1.0: the tick no longer leaves — it shows the note to be read.
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_done)).performClick()
        regle.waitForIdle()
        assertThat(sorties).hasSize(1)
        assertThat(basculements).containsExactly(true)
    }

    /**
     * ⚠️⚠️ **Le bouton micro est DÉSACTIVÉ pendant une dictée, et ça se mesure par
     * `assertIsNotEnabled`.**
     *
     * `IconButton(enabled = false)` **conserve** son action `OnClick` dans l'arbre de sémantique et
     * pose `Disabled` à côté : `assertDoesNotExist` serait vert sur un bouton toujours actif. C'est la
     * leçon §77, et c'est aussi ce qui fait que le balayage **voit** les actionnables désactivés — un
     * bouton grisé sans nom reste un bouton sans nom.
     */
    @Test
    fun le_bouton_micro_est_desactive_pendant_une_dictee_et_actif_sinon() {
        poser(noteChargee(), dicteeActive = true)

        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_dictate)).assertIsNotEnabled()
        assertThat(dictees).isEmpty()

        // Le témoin : hors dictée, le même bouton répond.
        poser(noteChargee(), dicteeActive = false)
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_dictate)).performClick()
        assertThat(dictees).hasSize(1)
    }

    /** Le bouton de lien ouvre l'autocomplétion — le geste d'écriture le plus fréquent de l'écran. */
    @Test
    fun le_bouton_de_lien_demande_l_autocompletion() {
        poser(noteChargee())

        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_insert_link)).performClick()

        assertThat(insertionsDeLien).hasSize(1)
    }

    /**
     * D-048 (3.5.0): "Checklist" is a writing entry of the ⋮ menu — there while writing, passed up; absent
     * while reading, where there is no cursor to put a box at. The witness of the absence is the same menu
     * open with its other entries.
     */
    @Test
    fun the_checklist_entry_is_in_the_menu_while_writing_only() {
        poser(noteChargee())
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).performClick()
        regle.onNodeWithText(texte(R.string.note_editor_menu_checklist)).performClick()
        assertThat(gestesDeMiseEnForme).containsExactly(GesteDeMiseEnForme.CASE)

        poser(noteChargee(corps = "A paragraph."), lecture = true)
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).performClick()
        regle.onNodeWithText(texte(R.string.note_editor_menu_find)).assertExists()
        regle.onNodeWithText(texte(R.string.note_editor_menu_checklist)).assertDoesNotExist()
    }

    /**
     * D-056 (3.7.0): Undo and Redo, in the bar under the note while writing — greyed when the history has
     * nothing, passed up when it has; absent while reading, where nothing is written.
     */
    @Test
    fun undo_and_redo_follow_the_history_while_writing_only() {
        val annuler = { regle.onNodeWithContentDescription(texte(R.string.common_undo)) }
        val retablir = { regle.onNodeWithContentDescription(texte(R.string.note_editor_redo)) }

        poser(noteChargee())
        annuler().assertIsNotEnabled()
        retablir().assertIsNotEnabled()

        poser(noteChargee().copy(peutAnnuler = true, peutRetablir = true))
        annuler().performClick()
        retablir().performClick()
        assertThat(annulations).hasSize(1)
        assertThat(retablissements).hasSize(1)

        poser(noteChargee(corps = "A paragraph.").copy(peutAnnuler = true), lecture = true)
        annuler().assertDoesNotExist()
        retablir().assertDoesNotExist()
    }

    /**
     * D-058 (3.7.0): the formatting buttons pass their gesture up — the checklist's is the menu entry's —;
     * greyed while the title is being written, as they write into the body; absent while reading.
     */
    @Test
    fun the_formatting_buttons_pass_their_gesture_up_and_rest_while_the_title_is_written() {
        val boutons = listOf(
            R.string.note_editor_format_bold to GesteDeMiseEnForme.GRAS,
            R.string.note_editor_format_italic to GesteDeMiseEnForme.ITALIQUE,
            R.string.note_editor_format_heading to GesteDeMiseEnForme.TITRE,
            R.string.note_editor_format_bullets to GesteDeMiseEnForme.LISTE,
            R.string.note_editor_menu_checklist to GesteDeMiseEnForme.CASE,
        )
        val bouton = { libelle: Int -> regle.onNodeWithContentDescription(texte(libelle)) }

        poser(noteChargee())
        boutons.forEach { (libelle, _) -> bouton(libelle).performScrollTo().performClick() }
        assertThat(gestesDeMiseEnForme).containsExactlyElementsIn(boutons.map { it.second }).inOrder()

        champDuTitre().performSemanticsAction(SemanticsActions.RequestFocus)
        boutons.forEach { (libelle, _) -> bouton(libelle).assertIsNotEnabled() }
        // Undo and Redo still follow the history: the title has one too.
        regle.onNodeWithContentDescription(texte(R.string.common_undo)).assertExists()

        poser(noteChargee(corps = "A paragraph."), lecture = true)
        boutons.forEach { (libelle, _) -> bouton(libelle).assertDoesNotExist() }
    }

    // ------------------------------------------------------------- le menu de débordement

    /**
     * 🔴 **Le libellé du menu suit l'état, et la valeur remontée est l'INVERSE de l'état.**
     *
     * Un menu qui propose « Épingler » sur une note déjà épinglée annonce l'inverse de ce qu'il va
     * faire. Et c'est l'écran qui calcule `!note.pinned` — là où la note est connue — pour qu'un seul
     * lecteur de ce champ décide.
     *
     * ⚠️ L'assertion porte sur la **valeur** `false`, pas sur le seul fait d'avoir été appelé : un
     * écran qui remonterait toujours `true` désépinglerait une note en croyant l'épingler, et un test
     * qui compte les appels ne verrait rien.
     */
    @Test
    fun sur_une_note_epinglee_le_menu_propose_de_desepingler_et_remonte_faux() {
        poser(noteChargee(epinglee = true))

        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).performClick()
        regle.onNodeWithText(texte(R.string.home_unpin)).assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.note_editor_tooltip_pin)).assertDoesNotExist()
        regle.onNodeWithText(texte(R.string.home_unpin)).performClick()

        assertThat(epingles).containsExactly(false)
    }

    /** Le témoin du précédent, sur une note qui n'est pas épinglée. */
    @Test
    fun sur_une_note_non_epinglee_le_menu_propose_d_epingler_et_remonte_vrai() {
        poser(noteChargee(epinglee = false))

        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).performClick()
        regle.onNodeWithText(texte(R.string.note_editor_tooltip_pin)).performClick()

        assertThat(epingles).containsExactly(true)
    }

    /**
     * Les quatre entrées restantes du menu remontent chacune à **son** rappel.
     *
     * ⚠️ Mesurer les quatre dans un seul test est délibéré : ce qui peut se tromper ici est un
     * **croisement** — l'export qui déclenche le déplacement — et un test par entrée ne le verrait
     * pas, chacun ne regardant que sa propre liste. Les quatre listes sont donc vérifiées ensemble.
     */
    @Test
    fun les_quatre_autres_entrees_du_menu_remontent_chacune_a_son_rappel() {
        poser(noteChargee())

        listOf(
            R.string.note_editor_menu_tags,
            R.string.note_versions,
            R.string.note_editor_menu_duplicate,
            R.string.note_editor_menu_move,
            R.string.note_editor_menu_export,
            R.string.note_editor_menu_print,
            R.string.note_editor_menu_copy_markdown,
            R.string.note_editor_menu_trash,
            R.string.trash_delete_forever,
        ).forEach { entree ->
            regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).performClick()
            // Scrolled to first: with the versions' entry (D-057), the menu may run past a small screen.
            regle.onNodeWithText(texte(entree)).performScrollTo().performClick()
            regle.waitForIdle()
        }

        assertThat(etiquettes).hasSize(1)
        assertThat(versionsOuvertes).hasSize(1)
        assertThat(duplications).hasSize(1)
        assertThat(deplacements).hasSize(1)
        assertThat(exports).hasSize(1)
        assertThat(impressions).hasSize(1)
        assertThat(copies).hasSize(1)
        assertThat(corbeilles).hasSize(1)
        assertThat(suppressions).hasSize(1)
    }

    /**
     * Audit 2026-12-06, P-2: a note with a lifetime offers no Export — its plain copy would outlive the
     * erasing (D-043). The previous test is the witness: the same entry on an ordinary note.
     */
    @Test
    fun a_note_with_a_lifetime_offers_no_export() {
        val etat = noteChargee()
        poser(etat.copy(note = etat.note?.copy(readOnce = true)))

        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).performClick()
        regle.onNodeWithText(texte(R.string.note_editor_menu_copy_markdown)).assertExists()
        regle.onNodeWithText(texte(R.string.note_editor_menu_export)).assertDoesNotExist()
        // D-057: nor any versions — it keeps none.
        regle.onNodeWithText(texte(R.string.note_versions)).assertDoesNotExist()
        // D-059: nor a copy — it would outlive what was asked of the note.
        regle.onNodeWithText(texte(R.string.note_editor_menu_duplicate)).assertDoesNotExist()
        // D-060: nor printed — a sheet of paper outlives any lifetime.
        regle.onNodeWithText(texte(R.string.note_editor_menu_print)).assertDoesNotExist()
    }

    /**
     * D-061: a vault note offers no Tags — they would stay in clear, outside the vault's envelope. The
     * witness first: the same note in an ordinary folder offers them.
     */
    @Test
    fun a_vault_note_offers_no_tags() {
        poser(noteChargee())
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).performClick()
        regle.onNodeWithText(texte(R.string.note_editor_menu_tags)).assertExists()
        regle.onNodeWithText(texte(R.string.note_editor_menu_color)).performClick()
        regle.waitForIdle()

        val etat = noteChargee()
        poser(etat.copy(folder = dossier().copy(vault = VaultDescriptor(VaultMode.PIN, failedAttempts = 0))))
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).performClick()
        regle.onNodeWithText(texte(R.string.note_editor_menu_color)).assertExists()
        regle.onNodeWithText(texte(R.string.note_editor_menu_tags)).assertDoesNotExist()
    }

    // ------------------------------------------------------------------ le panneau de liens

    /**
     * **Une note sans lien ne paie aucune place à l'écran pour l'annoncer.**
     *
     * ⚠️ Le témoin suit : la même note avec des liens montre bien ses deux sections. Sans lui,
     * l'assertion passerait sur un panneau qui n'apparaîtrait jamais — ce qui est exactement ce que la
     * valeur initiale de `stateIn` produit tant que la base n'a pas répondu, et c'est là le seul
     * comportement acceptable pour une **absence** de donnée : ne rien affirmer.
     */
    @Test
    fun une_note_sans_lien_n_affiche_aucune_section_de_liens() {
        poser(noteChargee(), liens = PanneauDeLiens())

        regle.onNodeWithText(texte(R.string.note_editor_backlinks), substring = true).assertDoesNotExist()

        poser(noteChargee(), liens = liensComplets())
        regle.onNodeWithText(texte(R.string.note_editor_backlinks), substring = true).assertIsDisplayed()
    }

    /**
     * Un lien **résolu** ouvre sa cible ; un lien **fantôme** propose de créer la note, et le dit.
     *
     * 🔴 La distinction n'est pas cosmétique : un lien fantôme désigne une note que l'utilisateur a
     * annoncée et pas encore écrite. La cacher perdrait l'intention ; l'ouvrir comme les autres
     * mènerait à rien. Sa description **dit ce que son libellé ne dit pas** — que cette note n'existe
     * pas encore.
     */
    @Test
    fun un_lien_resolu_ouvre_sa_cible_et_un_lien_fantome_propose_de_creer_la_note() {
        poser(noteChargee(), liens = liensComplets())

        regle.onNodeWithText(TITRE_CIBLE).performClick()
        assertThat(notesOuvertes).containsExactly("cible")

        regle.onNode(
            hasContentDescription(
                regle.activity.getString(R.string.note_editor_backlink_dangling, TITRE_FANTOME),
            ),
        ).performClick()
        assertThat(fantomes).containsExactly(TITRE_FANTOME)
    }

    /**
     * A linked note that could not be created says so. notes_tech 2.0.9 says "Vault creation failed"
     * there — of any note, in a vault or not — and the port had copied it (Patrice, 2026-09-25).
     */
    @Test
    fun a_linked_note_that_could_not_be_created_says_so() {
        val messages = SnackbarHostState()
        regle.setContent {
            NotesTechTheme {
                Scaffold(snackbarHost = { SnackbarHost(messages) }) { marges ->
                    Box(Modifier.padding(marges)) {
                        IssueDUneAction(
                            action = ActionDEditeur(
                                erreur = R.string.error_vault_locked,
                                origine = ActionDEditeur.OrigineDErreur.CREATION,
                            ),
                            contexte = LocalContext.current,
                            ressources = LocalResources.current,
                            titreDuSelecteur = "",
                            messages = messages,
                            portee = rememberCoroutineScope(),
                            onConsommer = {},
                            onBack = {},
                            onOuvrirNote = {},
                        )
                    }
                }
            }
        }
        val phrase = texte(R.string.error_vault_locked)
        val attendu = regle.activity.getString(R.string.note_editor_link_create_failed, phrase)

        regle.waitUntil(ATTENTE_DE_L_APERCU_MS) {
            regle.onAllNodesWithText(attendu).fetchSemanticsNodes().isNotEmpty()
        }
        regle.onNodeWithText(attendu).assertIsDisplayed()
        val ancienMessage = regle.activity.getString(R.string.home_vault_create_error, phrase)
        regle.onAllNodesWithText(ancienMessage).assertCountEquals(0)
    }

    /** Une note qui **mentionne** celle-ci s'ouvre depuis le panneau. */
    @Test
    fun une_mention_ouvre_la_note_qui_cite_celle_ci() {
        poser(noteChargee(), liens = liensComplets())

        // The panel is bounded and scrolls itself (2026-09-25): bring the mention into its view first,
        // as a finger would — a touch on a chip scrolled out of the panel lands elsewhere.
        regle.onNodeWithText(TITRE_MENTION).performScrollTo().performClick()

        assertThat(notesOuvertes).containsExactly("mention")
    }

    // ------------------------------------------- reading and writing (3.1.0; rendering D-024)

    @Test
    fun the_tick_shows_the_note_to_be_read_and_edit_writes_it_again() {
        poser(noteChargee(corps = "# Heading of the note\n\nA paragraph."))
        // The control: while writing the body is a field, and there is no rendering.
        champDuCorps().assertExists()
        regle.onNode(hasText("Heading of the note") and isHeading()).assertDoesNotExist()

        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_done)).performClick()
        attendre("Heading of the note")

        assertThat(basculements).containsExactly(true)
        champDuCorps().assertDoesNotExist()
        champDuTitre().assertDoesNotExist()
        regle.onNode(hasText("Heading of the note") and isHeading()).assertExists()

        regle.onNodeWithText(texte(R.string.note_editor_mode_edit)).performClick()
        regle.waitForIdle()
        assertThat(basculements).containsExactly(true, false).inOrder()
        // "Edit" means "write": the cursor is in the body — its own EditText since 3.2.0.
        regle.waitUntil(DELAI_DU_FOCUS_MS) {
            regle.runOnUiThread { champDuCorpsDe(regle.activity)?.hasFocus() } == true
        }
    }

    /**
     * 🔴 Issue #48 (3.3.0): a note that OPENS on the writing side — blank, or by the selection's "Edit" —
     * gets the cursor in its body, at the end, without a tap. The control first: the same blank note,
     * not asked to, leaves the focus where it was — so the assertion that follows does measure the ask.
     */
    @Test
    fun a_note_opened_to_be_written_gets_the_cursor_in_its_body_at_once() {
        poser(noteChargee(corps = ""))
        regle.waitForIdle()
        assertThat(regle.runOnUiThread { champDuCorpsDe(regle.activity)?.hasFocus() }).isFalse()

        poser(noteChargee(corps = "To be continued"), ecrireALOuverture = true)
        regle.waitUntil(DELAI_DU_FOCUS_MS) {
            regle.runOnUiThread { champDuCorpsDe(regle.activity)?.hasFocus() } == true
        }
        // At the END: "Edit" means "go on writing", as the reading's button does.
        assertThat(curseurs).contains(TextRange("To be continued".length))
        // Given back: a later recomposition does not bring the keyboard again.
        assertThat(ecritureAOuverture.value).isFalse()
    }

    /** The ⋮ menu's "Archive" (3.3.0) says what it will do, and gives the screen the value to write. */
    @Test
    fun the_menu_archives_a_note_and_unarchives_an_archived_one() {
        poser(noteChargee())
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).performClick()
        regle.onNodeWithText(texte(R.string.note_unarchive)).assertDoesNotExist()
        regle.onNodeWithText(texte(R.string.note_archive)).performClick()
        assertThat(archivages).containsExactly(true)

        poser(noteChargee(archivee = true))
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).performClick()
        regle.onNodeWithText(texte(R.string.note_archive)).assertDoesNotExist()
        regle.onNodeWithText(texte(R.string.note_unarchive)).performClick()
        assertThat(archivages).containsExactly(true, false).inOrder()
    }

    /**
     * Reading shows the title as a heading, no field — so no cursor and no keyboard —, keeps the ⋮
     * menu, and drops the writing tools: tick, microphone, link.
     */
    @Test
    fun reading_keeps_the_menu_and_drops_the_writing_tools() {
        poser(noteChargee(corps = "A paragraph."), lecture = true)

        regle.onNode(hasText(TITRE_DE_LA_NOTE) and isHeading()).assertExists()
        regle.onAllNodes(hasSetTextAction()).assertCountEquals(0)
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_done)).assertDoesNotExist()
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_dictate)).assertDoesNotExist()
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_insert_link)).assertDoesNotExist()
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_more)).assertExists()
        regle.onNodeWithText(texte(R.string.note_editor_mode_edit)).assertExists()
    }

    @Test
    fun reading_a_note_without_a_title_says_untitled() {
        poser(noteChargee(titre = "", corps = "A paragraph."), lecture = true)

        regle.onNode(hasText(texte(R.string.note_untitled)) and isHeading()).assertExists()
    }

    @Test
    fun the_preview_of_a_blank_note_says_there_is_nothing_to_show() {
        poser(noteChargee(corps = " \n\t\n "), lecture = true)

        attendre(texte(R.string.note_editor_preview_empty))
    }

    /**
     * 🔴 **Lazy: a long note lays out what is on screen.** Discriminating: in a scrolling column the
     * last paragraph would EXIST in the tree — composed, just not displayed — where a lazy list does
     * not compose it until it is scrolled to.
     */
    @Test
    fun a_long_note_is_previewed_lazily() {
        val corps = (0 until PARAGRAPHES_D_UNE_LONGUE_NOTE).joinToString("\n\n") { "Paragraph $it" }
        poser(noteChargee(corps = corps), lecture = true)
        attendre("Paragraph 0")
        val dernier = "Paragraph ${PARAGRAPHES_D_UNE_LONGUE_NOTE - 1}"

        regle.onNodeWithText(dernier).assertDoesNotExist()

        regle.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(dernier))
        regle.onNodeWithText(dernier).assertIsDisplayed()
    }

    /**
     * 🔴 "Edit" stays on screen at the end of a long note. Until 3.1.0 it was the Edit / Preview switch,
     * whose header scrolled with the note at first, so that leaving the preview meant scrolling back to
     * the top; it is now a floating button, which must stay reachable wherever the reading is.
     */
    @Test
    fun the_edit_button_stays_on_screen_at_the_end_of_a_long_note() {
        val corps = (0 until PARAGRAPHES_D_UNE_LONGUE_NOTE).joinToString("\n\n") { "Paragraph $it" }
        poser(noteChargee(corps = corps), lecture = true)
        attendre("Paragraph 0")
        val dernier = "Paragraph ${PARAGRAPHES_D_UNE_LONGUE_NOTE - 1}"
        regle.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(dernier))

        regle.onNodeWithText(texte(R.string.note_editor_mode_edit)).assertIsDisplayed().performClick()
        regle.waitForIdle()

        assertThat(basculements).containsExactly(false)
        champDuCorps().assertExists()
    }

    /**
     * The preview comes back where it was left, after a trip to Edit with nothing typed (GPT-5.6
     * review, 2026-09-25): its list state lives above the branch, and its reading survives the trip.
     * Discriminating: a preview read again starts from one "reading" item, and its list falls back to
     * the top — where the far paragraph is not even composed.
     */
    @Test
    fun the_preview_comes_back_where_it_was_left_after_a_trip_to_edit() {
        val corps = (0 until PARAGRAPHES_D_UNE_LONGUE_NOTE).joinToString("\n\n") { "Paragraph $it" }
        poser(noteChargee(corps = corps), lecture = true)
        attendre("Paragraph 0")
        regle.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(PARAGRAPHE_DU_MILIEU))
        regle.onNodeWithText(PARAGRAPHE_DU_MILIEU).assertIsDisplayed()

        regle.onNodeWithText(texte(R.string.note_editor_mode_edit)).performClick()
        regle.waitForIdle()
        champDuCorps().assertExists()
        regle.onNodeWithContentDescription(texte(R.string.note_editor_tooltip_done)).performClick()
        regle.waitForIdle()

        regle.onNodeWithText(PARAGRAPHE_DU_MILIEU).assertIsDisplayed()
        regle.onNodeWithText("Paragraph 0").assertDoesNotExist()
    }

    /**
     * 🔴🔴 **A note too tall for one measure opens in Edit mode.** Its field, measured whole inside a
     * scrolling column, asked Compose for Constraints it cannot represent next to a phone's width —
     * "Can't represent a width of 1080 and height of 360096", measured on the S9 with 5 000 lines
     * (2026-09-25): every opening of such a note crashed the app. The field now fills the space left
     * and scrolls itself, as in 2.0.9.
     */
    @Test
    fun a_note_too_tall_for_one_measure_opens_in_edit_mode() {
        val corps = (0 until LIGNES_D_UNE_TRES_LONGUE_NOTE).joinToString("\n") { "Line $it" }

        poser(noteChargee(corps = corps))

        champDuCorps().assertIsDisplayed()
        champDuTitre().assertIsDisplayed()
    }

    /**
     * 🔴 **A long body scrolls under the finger, all the way** (3.2.0). The editor's own column took
     * every vertical drag on the native field: the field received ACTION_CANCEL 40 to 90 px into each
     * gesture (logged on the S24, 2026-10-30), the text stopped mid-gesture and never flung —
     * "ça rame, ça bloque même". Through Compose's pointer input, as a finger: a test handing the
     * events to the field itself could not see it.
     */
    @Test
    fun a_long_body_scrolls_under_the_finger_all_the_way() {
        poser(noteChargee(corps = (0 until LIGNES_D_UNE_TRES_LONGUE_NOTE).joinToString("\n") { "Line $it" }))
        val hauteur = champDuCorps().fetchSemanticsNode().size.height

        champDuCorps().performTouchInput { swipeUp(startY = bottom - 2f, endY = top + 2f, durationMillis = 200) }
        SystemClock.sleep(DUREE_D_UN_ELAN_MS)
        regle.waitForIdle()

        val defilement = regle.runOnUiThread { checkNotNull(champDuCorpsDe(regle.activity)).scrollY }
        assertThat(defilement).isGreaterThan(hauteur / 2)
    }

    /**
     * 🔴 **In a short window, the body keeps room to type and the editor scrolls** (Gemini review,
     * 2026-09-25). With 2.0.9's layout alone, the header took all the height the keyboard left in
     * landscape: on the S9 the body field was 40 dp tall, and 0 dp with the keyboard up. A short
     * window stands for both, with no keyboard or rotation to wait for. Discriminating: with the body
     * filling only what the header and the panel leave, it gets nothing here.
     */
    @Test
    fun in_a_short_window_the_body_keeps_room_to_type_and_the_editor_scrolls() {
        poser(noteChargee(), liens = liensComplets(), hauteurDeFenetre = FENETRE_COURTE)

        // Its size, not its bounds: the bounds are clipped to what is scrolled into view.
        val hauteurDuCorps = champDuCorps().fetchSemanticsNode().size.height
        assertThat(hauteurDuCorps).isAtLeast(with(regle.density) { HAUTEUR_MINIMALE_DU_CORPS.roundToPx() })
        // What no longer fits, the links panel, is reached by scrolling the editor to its end — the
        // column holding the body, not the panel's own scroll, which `performScrollTo` would pick.
        regle.onNode(hasScrollAction() and hasAnyDescendant(hasTestTag(TAG_DU_CHAMP_DU_CORPS)))
            .performSemanticsAction(SemanticsActions.ScrollBy) { defiler -> defiler(0f, DEFILEMENT_JUSQU_AU_BOUT) }
        regle.onNodeWithText(TITRE_MENTION).performScrollTo().assertIsDisplayed()
    }

    /**
     * The three sweeps on the editor while READING, on a note with a heading, a task list and a table —
     * no link: the links' own finding is measured, with the real accessibility tree, in
     * `ApercuMarkdownTest`. It caught the "Edit" button without a name (3.1.0, see the button).
     */
    @Test
    fun the_editor_while_reading_has_no_field_and_no_unnamed_actionable() {
        poser(noteChargee(corps = "# A heading\n\n- [ ] a task\n\n| a | b |\n|---|---|\n| 1 | 2 |"), lecture = true)
        attendre("A heading")

        // No field while reading — not even the title, now a heading: no cursor, so no keyboard.
        assertThat(regle.onAllNodes(CHAMP_DE_SAISIE).fetchSemanticsNodes()).isEmpty()
        assertThat(regle.champsDeSaisieSansNom()).isEmpty()
        assertThat(regle.actionnablesSansNom()).isEmpty()
        assertThat(regle.actionsPerduesALaFusion()).isEmpty()
    }

    // ------------------------------------------------------------------------- outillage

    private fun champDuTitre() = regle.onNode(hasSetTextAction() and hasText(texte(R.string.note_editor_title)))

    /** The body field (3.2.0): Android's own EditText, in a Compose node carrying this tag. */
    private fun champDuCorps() = regle.onNodeWithTag(TAG_DU_CHAMP_DU_CORPS)

    /** The preview is read off the main thread: wait for [texteAttendu] to be composed. */
    private fun attendre(texteAttendu: String) {
        regle.waitUntil(ATTENTE_DE_L_APERCU_MS) {
            regle.onAllNodesWithText(texteAttendu).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun noteChargee(
        titre: String = TITRE_DE_LA_NOTE,
        epinglee: Boolean = false,
        corps: String = CORPS_DE_LA_NOTE,
        archivee: Boolean = false,
    ) = EditorUiState(
        loading = false,
        titre = TextFieldValue(titre),
        content = TextFieldValue(corps),
        note = note("a").copy(pinned = epinglee, archived = archivee),
        folder = dossier(),
        originalTitle = titre,
        originalContent = corps,
    )

    private fun liensComplets() = PanneauDeLiens(
        sortants = listOf(
            NoteLinkRow(
                sourceId = "a",
                targetId = "cible",
                targetTitle = TITRE_CIBLE,
                targetTitleNorm = TITRE_CIBLE.lowercase(),
                position = 0,
            ),
            NoteLinkRow(
                sourceId = "a",
                targetId = null,
                targetTitle = TITRE_FANTOME,
                targetTitleNorm = TITRE_FANTOME.lowercase(),
                position = 20,
            ),
        ),
        mentions = listOf(note("mention", TITRE_MENTION)),
    )

    private fun note(id: String, titre: String = TITRE_DE_LA_NOTE): Note = Note(
        id = id,
        title = titre,
        content = CORPS_DE_LA_NOTE,
        folderId = "dossier-de-test",
        tags = emptyList(),
        pinned = false,
        favorite = false,
        archived = false,
        trashedAt = null,
        createdAt = Instant.ofEpochMilli(HORODATAGE),
        updatedAt = Instant.ofEpochMilli(HORODATAGE),
        encrypted = null,
        encVersion = 1,
    )

    /**
     * ⚠️ **Sans coffre, même pour l'état `lockedVault`** : l'écran ne lit de ce dossier que le fait
     * qu'il existe — la branche verrouillée n'affiche ni son nom ni son descripteur. Fabriquer un
     * `VaultDescriptor` de test ferait croire que l'écran en dépend.
     */
    private fun dossier(): Folder = Folder(
        id = "dossier-de-test",
        name = NOM_DU_DOSSIER,
        parentId = null,
        color = null,
        icon = null,
        createdAt = Instant.ofEpochMilli(HORODATAGE),
        updatedAt = Instant.ofEpochMilli(HORODATAGE),
        vault = null,
    )

    private companion object {
        const val DELAI_DU_FOCUS_MS = 5_000L

        val INDICATEUR_D_ACTIVITE = SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)

        /** Les quatre actions de barre d'une note ouverte, dans l'ordre où elles apparaissent. */
        val ACTIONS_DE_BARRE = listOf(
            R.string.note_editor_tooltip_done,
            R.string.note_editor_tooltip_dictate,
            R.string.note_editor_tooltip_insert_link,
            R.string.note_editor_tooltip_more,
        )

        const val TITRE_DE_LA_NOTE = "Les impots de 2024"
        const val CORPS_DE_LA_NOTE = "Le corps de la note, en clair."
        const val NOM_DU_DOSSIER = "Dossier de test"
        const val TITRE_CIBLE = "Une note qui existe"
        const val TITRE_FANTOME = "Une note a ecrire"
        const val TITRE_MENTION = "Une note qui cite celle ci"
        const val HORODATAGE = 1_700_000_000_000L
        const val PARAGRAPHES_D_UNE_LONGUE_NOTE = 3_000
        const val LIGNES_D_UNE_TRES_LONGUE_NOTE = 5_000

        /** Long enough for a fling to run its course. */
        const val DUREE_D_UN_ELAN_MS = 1_500L
        const val PARAGRAPHE_DU_MILIEU = "Paragraph 1500"
        const val ATTENTE_DE_L_APERCU_MS = 10_000L

        /** The app bar and the header take most of it, as in landscape with the keyboard up. */
        val FENETRE_COURTE = 300.dp

        /** Pixels: more than the editor can scroll in [FENETRE_COURTE] — the scroll stops at its end. */
        const val DEFILEMENT_JUSQU_AU_BOUT = 10_000f
    }
}
