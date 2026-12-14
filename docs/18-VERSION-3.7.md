# Notes Tech 3.7.0 — filtre par couleur, export de la sélection, titres d'un coffre ouvert, Annuler / Rétablir, versions précédentes, mise en forme, modèles, impression, étiquettes, widget

> Décidée par Patrice le 2026-12-06, sur cinq idées proposées : « fais le 1, le 2, 3, 4 et 5 et audit
> complet ». Le n° 1 (historique des versions, issue #10 point 2) est la D-057, sur les choix par défaut
> validés le même jour (« fais ce qu'il y a de mieux »).
>
> **Suite décidée le 2026-12-11** (« fais tout pour la prochaine version, la 3.7.0… fais tout ce qui est
> nécessaire et proprement ! »), sur cinq idées proposées le même jour : D-058 à D-062, branche
> `feat/3.7.0-suite`.
>
> **Tag prévu le 2026-12-14** (Patrice, 2026-12-11 ; le 2026-12-20 jusque-là) : passage de version,
> changelog fastlane, README et site juste avant, pas plus tôt.
>
> **Publiée le 2026-12-14** : tag léger `v3.7.0` sur `560334d`, release « Latest » à 11 h 28 UTC, site
> files-tech PR #78 ; déroulé et empreintes dans `REPRISE.md`. `SECURITY.md` n'avait pas suivi le commit de
> release : sa section 3.7.0 est venue après le tag, par la PR de documentation.

## Contenu

| Pièce | Origine | État |
|---|---|---|
| **D-053** Filtre par couleur dans les listes | idée n° 3, Patrice 2026-12-06 | codé, tests JVM verts |
| **D-054** Exporter la sélection en archive ZIP | idée n° 4, Patrice 2026-12-06 | codé, tests JVM verts |
| **D-055** Titres dans un coffre ouvert (réglage, éteint par défaut) | issue #10 point 1, idée n° 2 | codé, tests JVM verts |
| **D-056** Annuler / Rétablir dans l'éditeur | idée n° 5, Patrice 2026-12-06 | codé, tests JVM verts |
| **D-057** Versions précédentes d'une note | issue #10 point 2, idée n° 1 ; choix par défaut validés par Patrice (« fais ce qu'il y a de mieux », 2026-12-06) | codé, tests JVM verts |
| Audit de sécurité complet (palier profond) | Patrice 2026-12-06 | rendu : `audits/securite-2026-12-06.md` (5 constats FAIBLE) |
| Correctifs P-1 à P-5 de cet audit | Patrice 2026-12-06, « fais ce qu'il y a de mieux » | codés, tests JVM verts ; détail au §8 du rapport |
| Audits de fin (3 axes, i18n, plongée data-room sur D-057) et leurs correctifs | « fais tout ce qu'il faut », 2026-12-06 | ci-dessous, § Audits de fin |
| **D-058** Barre de mise en forme | Patrice 2026-12-11 | codé, tests JVM |
| **D-059** Modèles de notes intégrés, « Dupliquer » | Patrice 2026-12-11 | codé, tests JVM |
| **D-060** Imprimer / enregistrer en PDF | Patrice 2026-12-11 | codé, tests JVM |
| **D-061** Étiquettes | Patrice 2026-12-11 | codé, tests JVM |
| **D-062** Widget d'écran d'accueil | Patrice 2026-12-11 | codé, tests JVM et instrumentés |

## D-053 — Filtre par couleur

- **Où** : menu ⋮ de la liste, « Filtrer par couleur ». La feuille de couleurs de l'éditeur sert de
  sélecteur (`FeuilleDeCouleur`, titre et libellé neutre passés en paramètres : « Toutes les couleurs »
  à la place de « Aucune »). Le filtre actif se montre en puce sous la recherche, avec sa croix.
- **Ce qu'il filtre : la couleur VISIBLE** (`couleurVisible`, option A du 2026-10-10). Une note d'un
  coffre fermé ne montre pas sa couleur ; elle n'apparaît donc sous aucune couleur, sinon le filtre dirait
  ce que la carte cache. Coffre ouvert, elle est filtrée comme les autres (`deLaCouleur`, `CouleurVisible.kt`).
- **Deux endroits, exprès** : dans `HomeViewModel.state`, pour que la sélection et « Tout sélectionner »
  ne prennent que les notes visibles ; et dans `HomeScreen`, sur `coffresOuverts` (flux à jour des
  sessions), parce que l'état mis en cache par `stateIn` peut garder une image où le coffre était encore
  ouvert.
- **Changer de filtre vide la sélection** : une note sélectionnée puis cachée par le filtre subirait
  l'action sans être vue.
- **Durée** : le filtre vit dans le `SavedStateHandle` (`home.colourFilter`) ; il survit à une rotation
  et à la mort du processus, pas à un redémarrage de l'appli. Pas de réglage persistant : un filtre
  oublié cacherait des notes au lancement suivant.
- **Liste vide sous un filtre** : message et bouton « Retirer le filtre » (pas « Aucune note »).

## D-054 — Exporter la sélection

- **Où** : menu ⋮ de la barre de sélection, « Exporter » (icône d'archive), dans les notes et dans les
  Archives.
- **Même code que Réglages › Exporter** (`NoteExporter.exportSelection` → `fabriquerLArchive(choisies)`) :
  même format Markdown + YAML, même archive dans `cache/exports`, même partage par permission ponctuelle,
  même verrou. Une note d'un coffre fermé est laissée de côté et comptée (`skippedLocked`).
- **Une note à durée de vie ne sort jamais** (promesse D-043) : `listAllAlive` ne la rend pas ; elle est
  comptée dans `ExportResult.skippedEphemeral` et le bilan le dit (`selection_export_lifetime`). Si la
  sélection n'en contenait que de telles, rien n'est partagé et le message le dit.
- **Le partage et ses messages** sont sortis de `SettingsScreen` dans `PartageDeLExport.kt`, partagé par
  les deux écrans (zéro doublon) ; `ExportViewModel.exportAll` et `exportSelection` passent par une seule
  fonction `lancer`.

## D-055 — Titres dans un coffre ouvert (issue #10, point 1)

- **Réglage** « Titres dans un coffre ouvert », **éteint par défaut** ; son sous-titre dit le prix :
  qui voit l'écran peut lire ces titres.
- **Le titre seul** : l'extrait et les étiquettes restent cachés. La carte montre le titre déchiffré à la
  place de « Note verrouillée » ; un titre vide garde « Note verrouillée ».
- **Jamais dans l'état mis en cache** : les titres viennent d'un flux à part (`HomeViewModel.titresDeCoffre`,
  sans `stateIn`), recalculé à chaque changement de liste, de coffres ouverts ou du réglage ; et
  l'affichage revérifie `note.folderId in coffresOuverts` (`HomeScreen`). Fermer le coffre efface les
  titres à l'image suivante.
- **Un coffre fermé entre-temps** (`VaultSessionClosedException`) ou un déchiffrement refusé
  (`GeneralSecurityException`) laisse la note verrouillée, sans erreur (`titresAMontrer`).

## D-056 — Annuler / Rétablir

- **Où** : une barre fine sous la note, donc au-dessus du clavier, en écriture seulement (`BarreDEcriture`).
  Pas dans la barre du haut : elle porte déjà quatre actions en écriture, et une cinquième écrasait le
  titre à 0 px sur le S9. Pas dans le menu ⋮ : un Annuler à deux touchers n'en est pas un. Les deux
  boutons restent, grisés quand il n'y a rien à faire (pas de barre qui bouge sous le doigt).
- **Un seul historique pour le titre et le corps** (`HistoriqueDEcriture`), comme dans tout éditeur :
  chaque pas revient dans son propre champ.
- **Des différences, pas des copies** : une note n'a pas de taille limite ; chaque pas ne garde que ce
  qui a changé (`DifferenceDeTexte`, celle du champ). Bornes : 200 pas, 1 000 000 caractères retenus
  (le plus ancien part en premier ; un collage géant unique est gardé, seul).
- **Un pas par mot** : une insertion qui prolonge la précédente à moins d'1 s la rejoint, jusqu'à un
  espace après un mot ou un saut de ligne ; une suite de Retour arrière (ou de Suppr) se rejoint de même.
  Un collage, une dictée, un lien, une case cochée : chacun son pas.
- **Toutes les écritures du modèle de vue y passent** : `onTitleChange`, `onContentChange`,
  `basculerCase`, `mettreEnForme` (D-058), `insererAuCurseur`, `copieRefusee`. **Garde de
  désynchronisation** : si le texte ne contient plus ce que le pas y a mis, rien n'est appliqué et tout
  l'historique est oublié (mieux vaut ne rien annuler qu'effacer les mauvais caractères).
- **Oublié au chargement d'une note et à la fermeture de son coffre** : il contient des morceaux du texte
  en clair. En mémoire seulement, jamais dans le `SavedStateHandle` (la mort du processus le perd).
- **Clavier** : Ctrl+Z annule, Ctrl+Maj+Z et Ctrl+Y rétablissent (`gesteDHistorique`) ; les touches
  Annuler / Rétablir d'un clavier (`android.R.id.undo` / `redo`) passent aussi par l'historique de la
  note, pas par celui de `TextView`, qui ignore liens, dictées et cases. Le titre (champ Compose) garde
  son propre Ctrl+Z, dont le résultat est noté comme une modification ordinaire.
- Une annulation est enregistrée comme toute modification (`programmerLaSauvegarde`).

## D-057 — Versions précédentes (issue #10, point 2)

Les six choix proposés à Patrice le 2026-12-06, retenus tels quels :

- **Une version à la fin de chaque séance d'écriture** : la séance commence au chargement de la note et
  finit à chaque `saveNow` (sortie de l'écran, appli en arrière-plan, coche « Terminé »). Ce qui est gardé
  est le texte **d'avant** la séance, s'il a changé — le texte courant est dans la note. Une note seulement
  lue n'en laisse aucune. Règle pure et testée : `SeanceDEcriture`.
- **Les 20 dernières** par note (`VersionsDeNotes.MAXIMUM`), la plus ancienne effacée en premier
  (`keepMostRecent`), puis la base purgée de son texte (`purgerLeJournal`, comme P-3).
- **Chiffrées comme la note dans un coffre** : `FolderVaultService.sealVersion`, clé du coffre, données
  associées `note-version/<note>/<version>` (une version ne s'ouvre pas à la place d'une autre ni d'une
  note). Lisibles coffre ouvert seulement ; le dialogue se ferme avec le coffre (`passerALEtatVerrouille`),
  et sa fenêtre porte `FLAG_SECURE` dès la première image pour une note de coffre.
- **Aucune pour une note à durée de vie** (D-043) : rien n'est gardé, et poser une durée efface celles
  qui existaient (`DureesDeVie.poser`). L'entrée du menu est masquée pour ces notes.
- **Ni dans la sauvegarde ni dans l'export** : tous deux ne lisent que `notes`.
- **Restaurer garde d'abord le texte actuel** : la base de la séance si elle a changé, puis le texte
  à l'écran, enregistrés AVANT d'appliquer la version ; un enregistrement qui échoue n'applique rien et le
  dit (`note_versions_restore_failed`). La restauration est une modification ordinaire : Annuler la reprend,
  l'enregistrement suit.

Ce qui efface aussi les versions : la note effacée (clé étrangère `ON DELETE CASCADE`, donc corbeille
vidée, purge des durées de vie, dossier supprimé ; le mode panique efface la base entière) ; **toute traversée de la frontière d'un
coffre** — entrée (`moveToFolder`, `encryptAllNotesInFolder`, `reprotectPlaintextNotes`), sortie
(`relocateLockedNote`, `decryptAllNotesInFolder`), ou départ d'une note vidée d'un coffre : en clair elles
resteraient en clair dans un coffre ; scellées, elles ne s'ouvriraient plus dehors. Un déplacement entre
deux dossiers ordinaires les garde.

**Base** : schéma 12, table `note_versions` (`MIGRATION_11_12`, additive), vérifiée contre l'export de
KSP par `audits/verifier-schema-room-vs-flutter.py`.

## D-058 — Barre de mise en forme

- **Où** : à gauche de la barre d'écriture de D-056, sous la note, en écriture seulement : gras, italique,
  titre, liste à puces, liste à cocher ; Annuler / Rétablir restent à droite. Les cinq boutons défilent
  de côté sur un écran étroit (sept boutons de 48 dp demandent 336 dp), Annuler / Rétablir jamais.
- **Grisés quand le titre a le focus** : ils écrivent dans le corps, et un gras qu'on ne voit pas se faire
  serait pire qu'aucun. Après un appui, le corps garde (ou reprend) le focus et le clavier, comme après
  l'entrée « Liste à cocher » du menu.
- **Un second appui reprend le premier** : gras sur un mot gras le remet droit ; titre en cycle `#`,
  `##`, `###`, puis rien (lu sur la première ligne, écrit sur toutes) ; liste à puces ajoutée aux lignes
  qui n'ont pas de marqueur, ou retirée (marqueur et case) quand toutes en ont un ; case = la règle de
  D-048, que l'entrée du menu garde.
- **Gras et italique, ligne par ligne** : une emphase ne traverse pas une ligne en Markdown, et
  `**- a⏎- b**` casserait la liste ; jamais autour du marqueur d'une ligne ni de son `#`. Les espaces aux
  bords d'une sélection restent dehors (`** a**` n'est pas une emphase). L'italique s'écrit `*`, qui
  marche aussi au milieu d'un mot (`_` n'y fait rien en CommonMark) ; `_` et `__` tapés à la main sont lus.
  Les marques se comptent comme CommonMark : `***a***` est gras ET italique, et chaque bouton retire la
  sienne seulement.
- **Au curseur, sans sélection**, dans cet ordre : juste avant les marques fermantes de ce qu'on écrit
  (`**gras|**`), le curseur passe après elles, texte inchangé — l'appui qui finit un gras dans un
  traitement de texte ; sur un mot, ou contre les marques qui l'entourent (`**mot**|`), le mot ; dans une
  paire vide (`**|**`), la paire part ; sinon une paire vide, le curseur dedans.
- **Une étape d'annulation par appui, seule** (`HistoriqueDEcriture.noter(…, isolee = true)`) : sans ça, le
  `****` tapé juste après un mot se joignait au mot, et un seul Annuler emportait les deux. Un appui qui ne
  déplace que le curseur n'est ni enregistré ni noté.
- Règles pures : `MiseEnForme`, `Emphase` ; les lignes et le suivi du curseur sont sortis de `ListeACocher`
  dans `ParLignes`, que les deux partagent. Le modèle de vue a une seule entrée, `mettreEnForme(geste)`, qui
  remplace `basculerListeACocher` (le plafond detekt de 45 fonctions est à 44).
- Pas de Ctrl+B / Ctrl+I dans cette version : la barre est le geste d'un téléphone ; un raccourci se
  brancherait plus tard à côté de `gesteDHistorique`.

## D-059 — Modèles de notes, « Dupliquer »

- **Cinq modèles intégrés**, par l'entrée « Nouvelle note depuis un modèle », première du ⋮ de la liste
  (absente des Archives, comme le bouton +) : Tâches, Courses (trois rayons), Réunion (participants,
  ordre du jour numéroté, notes, actions à cocher), Journal (aujourd'hui, gratitude, demain à cocher),
  Recette (portions, temps, ingrédients, étapes numérotées). Un appui crée la note là où le ferait le
  bouton + — dossier affiché, scellée dans l'INSERT si c'est un coffre — et l'ouvre ; même garde « écran
  au premier plan » que le bouton (`nouvelleNoteAuPremierPlan`, qui remplace `dropUnlessResumed` pour
  passer le modèle).
- **Le Markdown est écrit dans le code, les mots viennent des chaînes** (`ModeleDeNote.ecrire`) : Android
  rogne les espaces au bout d'une chaîne de ressource, et `- ` ou `1. ` sans son espace n'est plus un
  élément de liste (D-045). Un corps gardé dans `strings.xml` perdait le marqueur de son dernier élément.
  Une ligne vide sous chaque titre : 🔴 `## Ingrédients⏎- ` se lisait comme UN titre, « ## Ingrédients »
  (le lecteur JetBrains prend le `-` seul pour un soulignement setext, même sous un titre `##`) — trouvé
  par `ModelesDeNotesTest`. Le même défaut du lecteur touche une note écrite à la main tant que la puce
  vide n'a pas de texte ; il n'est pas corrigé dans cette version (transitoire, antérieur à la 3.7.0).
- **Le jour dans le titre** du journal et de la réunion seulement, au format des dates de la liste sans
  l'heure (`rememberDayFormatter` : le motif de la liste coupé à son ` · `, donc même langue, même
  ordre). Les autres portent leur nom : leur contenu les distingue, et le titre se change.
- Pas de modèles personnels dans cette version : « Dupliquer » en tient lieu — une note gardée comme
  modèle, copiée pour être remplie.
- **« Dupliquer »** (⋮ de l'éditeur, après Versions) copie le texte **à l'écran**, enregistré ou pas
  encore, dans le même dossier, avec sa couleur et ses étiquettes ; jamais épinglée, favorite ni
  archivée, sans ses versions (D-057). Titre « X (copie) » dans la langue de l'appli ; un titre vide reste
  vide, un titre que le suffixe porterait au-delà de 200 caractères reste tel quel. Dans un coffre, la
  copie est scellée dans l'INSERT, sous la clé du coffre ouvert. Elle s'ouvre aussitôt
  (`ActionDEditeur.aOuvrir`, comme un lien `[[Titre]]` créé) ; l'original s'enregistre en sortant, comme
  toujours.
- **Jamais pour une note à durée de vie ou lue une fois** (D-043) : sa copie survivrait à ce qu'on lui a
  demandé. L'entrée est cachée, et `CopieDeLaNote` refuse encore (durée posée menu ouvert).
- Hors du modèle de vue (plafond detekt de 45 fonctions) : `CopieDeLaNote`, collaborateur comme
  `VersionsDeLEditeur`, passe par `tenterUneAction` — une action à la fois, un échec dit
  (`note_duplicate_failed`, origine `DUPLICATION`).

## D-060 — Imprimer ou enregistrer en PDF

- **Où** : « Imprimer ou enregistrer en PDF », dans le ⋮ de l'éditeur, après l'export. Il ouvre l'écran
  d'impression d'Android : une imprimante, ou « Enregistrer au format PDF », l'imprimante du système, qui
  demande où enregistrer. Aucune permission : ni le `PrintManager` ni le PDF du système n'en demandent.
- **Le texte à l'écran**, enregistré ou pas encore, comme « Dupliquer » (`NoteAImprimer.de`) : le titre de
  la note en tête, puis son texte **tel que la lecture le montre** — le même lecteur
  (`MarkdownPreviewReader`), aplati par `ElementsImprimes` : titres, gras, italique, barré, code sur fond
  gris, citations et leur barre, listes et leurs puces ou numéros, cases dessinées (cochées ou non, grisé
  d'une tâche faite comme D-047), tableaux en grille, filets. Une image reste son texte, jamais chargée ;
  un lien est souligné, sans son adresse.
- **Sans WebView** : `StaticLayout` sur les pages de `PrintedPdfDocument`. Pas de HTML à échapper, pas de
  moteur à empêcher de charger quoi que ce soit, et un seul lecteur pour l'écran et le papier. Noir sur
  blanc, quels que soient la couleur de la note et le thème ; marges d'au moins 3/4 de pouce (plus si
  l'imprimante le demande), numéro de page « 2 / 5 » en bas.
- **Pages** (`Pagination`, pur) : coupe entre deux lignes, jamais dans une ; une rangée de tableau n'est
  jamais coupée ; l'espace avant un bloc tombe en haut de page ; un titre n'est jamais seul en bas de page
  ; une ligne plus haute qu'une page occupe la sienne, coupée par le bas — la coupe finit toujours.
- **Hors du fil principal** : lecture et mesure (`onLayout`), puis dessin (`onWrite`), dans des
  coroutines qu'annule l'écran d'impression (`CancellationSignal`) ; l'adaptateur ne garde que le contexte
  de l'application.
- **Mêmes refus que l'export** : jamais une note à durée de vie ou lue une fois (D-043 ; une feuille de
  papier survit à toute durée) — l'entrée est cachée, et `NoteAImprimer.de` refuse encore. Pas d'entrée
  sur un appareil sans service d'impression (`FEATURE_PRINTING`).
- **Le nom du travail** est montré par le système — file d'impression, notification, écran verrouillé
  compris — et devient le nom du PDF : celui de l'export (`NoteMarkdown.safeFileName`) ; pour une note de
  coffre, celui d'une note sans titre (« note-1a2b3c4d ») : son titre reste dans l'appli, comme dans les
  listes (D-055).
- ⚠️ **Ce qui sort de l'appli** : le texte part vers le système d'impression d'Android, puis vers le
  service et l'imprimante que l'utilisateur choisit (une imprimante réseau le reçoit du service
  d'impression, pas de Notes Tech, qui n'a toujours aucune permission réseau), ou dans un PDF en clair là
  où il l'enregistre. L'aperçu d'impression est un écran du système, qui n'est pas protégé des captures
  comme l'éditeur. L'adaptateur garde le texte jusqu'à la fin du travail, un coffre fermé entre-temps
  compris : il a été demandé à l'écran. **À dire dans la politique de confidentialité** (sept langues),
  avec D-061 et D-062.

## D-061 — Étiquettes

- **La colonne existait, dormante** : `tags` est dans la base depuis la version Flutter, lue par la carte,
  l'export, l'import, la sauvegarde, la recherche plein texte et le partage scellé, mais aucun écran n'en
  écrivait (`05-PARITE.md`, « Une étiquette contenant une virgule »). D-061 ajoute la saisie, et le filtre.
- **Où** : « Étiquettes », dans le ⋮ de l'éditeur, après « Couleur ». Une feuille : les étiquettes de la
  note (un appui en retire une), un champ pour en ajouter une ou plusieurs (« travail, maison »), et les
  étiquettes des autres notes (un appui en ajoute une). Chaque changement est écrit aussitôt : rien à
  valider, rien de perdu en quittant.
- **Règles** (`Etiquettes`, pur) : la virgule SÉPARE — le stockage est `TagCodec`, joint par des virgules
  sans échappement, le format de la version publiée, que l'import découpe déjà ainsi ; un `#` de tête
  tombe ; espaces, tabulations et sauts de ligne internes se replient en une espace ; bornes de l'import
  (100 caractères, 100 étiquettes) ; comparées sans la casse (« Work » n'est pas ajoutée à côté de
  « work »), mais les étiquettes déjà portées ne sont jamais réécrites. Ordre alphabétique, accents avec
  leur lettre (`Collator`, racine).
- **Jamais sur une note de coffre** : ses étiquettes resteraient en clair, hors de l'enveloppe du coffre.
  L'entrée est cachée (`EtiquettesDeLaNote.permises`) et l'écriture refusée encore. Une note scellée qui en
  porte d'avant (import) ne les montre nulle part : ni sur sa carte (2026-09-13), ni dans les
  suggestions (la requête `visibleTags` écarte `encrypted_content`), ni dans le filtre (`visibles`).
- **L'accueil** : « Filtrer par étiquette », dans le ⋮, à côté du filtre par couleur (D-053) et sur son
  modèle — gardé dans `SavedStateHandle`, appliqué avant la coupe de la sélection, une puce au-dessus de la
  liste qui le dit et le retire, une liste vide qui le dit. La feuille offre les étiquettes de la liste
  telle que la couleur la laisse ; sans étiquette, elle dit où on en ajoute. Les deux filtres se cumulent.
- 🔴 **Trouvé en écrivant** : `enregistrer` réécrit les étiquettes à chaque sauvegarde (`saveEdits`), et
  celle de la fermeture part d'un instantané pris AVANT. Une étiquette changée juste avant de quitter
  aurait été écrasée par l'ancienne liste. Les étiquettes s'écrivent donc sous le verrou `ecriture`, et
  `enregistrer` les lit dans l'état DANS ce verrou (`CasesDeLaNoteTest` le garde).
- Un échec d'écriture ferme la feuille, pour que le message ne reste pas caché dessous.
- La carte affichait déjà les étiquettes (`#travail`) et les lisait à TalkBack ; rien n'y change.
- **Suggestions : une requête qui ne lit que la colonne `tags`** (`visibleTags`), pas `listAllAlive`, que
  `NoteDao` réserve aux balayages complets (elle charge les contenus). Pour lui faire place sous le plafond
  detekt (`TooManyFunctions`, 20 par interface, 45 par classe — non relevé), `observeFavorites`, morte
  depuis le portage (aucun écran Favoris), est retirée de `NoteDao` et de `NotesRepository`.

## D-062 — Widget d'écran d'accueil

- **Trois boutons, aucune note** : « Nouvelle note », « Dicter », « Dépôt rapide » — les trois raccourcis
  de l'icône (D-041, D-042), mêmes icônes, mêmes libellés, mêmes cibles. 🔴 Un widget est dessiné par
  l'écran d'accueil, hors de l'appli : ce qu'il montrerait échapperait au verrou, au code panique et à la
  fenêtre protégée. Il ne montre donc rien qui vienne des notes, et n'a rien à suivre quand elles
  changent. **Une note épinglée en clair sur l'écran d'accueil n'est pas faite : décision de Patrice**
  (elle demanderait au moins de se cacher appli verrouillée et après une panique).
- **Une seule liste pour les raccourcis et le widget** : `ActionRapide` (identifiant, libellés, icône,
  cible) ; `publierLesRaccourcis` la lit au lieu de ses trois appels écrits à la main. Les identifiants des
  raccourcis ne changent pas — un raccourci épinglé se retrouve par le sien (`RaccourcisTest` les garde).
- **Les boutons** : des `PendingIntent` explicites et IMMUABLES vers les activités NON exportées des
  raccourcis (`RaccourciActivity`, `DepotActivity`) — un `PendingIntent` part au nom de l'appli qui l'a
  fait ; le lanceur peut l'envoyer, pas le changer. Lancées comme un raccourci : `NEW_TASK | CLEAR_TASK`.
- **Récepteur NON exporté** : ses mises à jour viennent du service des widgets, qui est le système ; le
  lanceur le trouve quand même (`WidgetDesActionsTest` le vérifie par `getInstalledProvidersForPackage`).
  Aucune permission demandée ni exigée — les quatre permissions du manifeste fusionné ne bougent pas.
- **Écran d'accueil seulement** (`widgetCategory`), jamais l'écran verrouillé : la tuile du dépôt demande
  de déverrouiller le téléphone d'abord ; sur l'écran d'accueil, il l'est déjà.
- **Aucune mise à jour périodique** (`updatePeriodMillis` 0). Seule la langue des libellés peut changer :
  `MainActivity` les redessine au démarrage (`rafraichirLesWidgets`), là où une langue choisie dans
  l'appli prend effet. Les couleurs suivent le thème sombre du téléphone (`values-night`), pas le réglage
  de l'appli : c'est le lanceur qui dessine.
- 3 × 1 cases, redimensionnable ; aperçu et description dans la liste des widgets à partir d'Android 12.
  Deux chaînes × sept langues (`widget_actions_label`, `widget_actions_description`).

## Politique de confidentialité (sept langues, 2026-12-11)

Date « 11 décembre 2026 ». Trois puces : **Impression et PDF** (D-060 : le texte part vers le système
d'impression d'Android, une imprimante réseau le reçoit du service d'impression et non de Notes Tech, un
PDF est en clair, l'aperçu n'est pas protégé des captures, nom du travail neutre pour une note de coffre,
pas de note à durée de vie) ; **Widget de l'écran d'accueil** (D-062 : trois boutons, rien des notes) ;
**Étiquettes d'une note de coffre** reprise (D-061 : l'appli n'en ajoute pas ; celles d'avant l'entrée au
coffre restent hors de son chiffrement). Le dépôt rapide cite le widget parmi ses entrées. Les versions
précédentes (D-057) y étaient déjà, sans changement de date : la nouvelle date les couvre. Après l'audit
ci-dessous, une phrase de plus au mode panique : il n'atteint ni un PDF enregistré ni un travail
d'impression déjà confié à Android.

## Audits de fin de la suite (2026-12-11) et Dependabot #94

`android-3-axes-auditor` et `android-i18n-strings-cleaner` sur `b5c0ac1..2a3a0b1` (D-058 à D-062) : aucun
constat critique ni haut. Retenus et corrigés, chacun relu dans le code :

- **L-1** : le KDoc des deux filtres de l'accueil disait la sélection gardée ; elle est vidée (le code avait
  raison).
- **L-2** : l'adaptateur d'impression gardait le texte de la note (`NoteAImprimer`) après `onFinish`, tant
  que le cadre d'impression le retenait ; il le lâche désormais.
- **L-3** : après `onFinish`, l'annulation de la portée rappelait le système (`onLayoutCancelled`) pour un
  travail fini ; plus rien n'est rappelé (`fini`, tout est sur le fil principal).
- **L-5** : `EtiquettesDeLaNote.changer` relit `permises` SOUS le verrou, sur l'état du moment (et la même
  note) — la garde du coffre ne reposait que sur l'état lu avant l'appui.
- **L-7** : une étiquette coupée à sa borne ne garde jamais une moitié d'émoji (`EtiquettesTest`) ; la
  copie d'une note de coffre ne reçoit pas d'étiquettes ; le nom neutre du travail d'impression vaut aussi
  pour une note scellée.
- i18n : changelog néerlandais « Opnieuw uitvoeren » (le libellé du bouton), anglais « color ».

Écartés : **L-4** (un second appui pendant une écriture est ignoré : c'est la garde « une action à la
fois », sans perte) ; **L-6** (hauteur minimale du widget 40 dp : c'est UNE rangée par la formule
70 × n − 30 ; 60 dp en demanderait deux aux anciens lanceurs, et une rangée mesure plus de 62 dp
partout) ; **M-1** (récepteur non exporté prouvé sur l'API 29 seulement) : `WidgetDesActionsTest` rejoué sur
l'émulateur API 34, 3 sur 3.

**Dependabot #94** (Compose BOM 2026.09.00 → 2026.12.00, biometric 1.1.0 → 1.4.0 ; remplace #83) :
rouge parce que Compose 1.13 exige l'API de compilation 37.1. Pris dans la 3.7.0 à la demande de Patrice
(2026-12-11, « corrige-la aussi ») : `compileSdkMinor = 1`, comme SMS Tech depuis le 2026-12-06 ;
`targetSdk` ne bouge pas. ⚠️ À vérifier après le tag : la build F-Droid (journal
`repo/com.filestech.notes_tech_5101.log.gz`), première de Notes contre l'API 37.1.

La nouvelle BOM apporte **material3 1.5.0**, et la CI de la PR #96 a fait tomber 7 tests instrumentés
(656 cas, gate, release et zéro réseau verts). Aucun défaut de l'appli, deux changements de material3 :

- **6 cas, la poignée des feuilles** : `BottomSheetDefaults.DragHandle` laissait un nœud jumeau muet,
  seule exception admise par `seuleLaPoigneeEstSansNom`, dont la KDoc disait que le jour où material3
  le nommerait serait l'ordre de la retirer. Ce jour est venu (liste vide, poignée présente) :
  remplacée par `aucunActionnableDeLaFeuilleNEstSansNom` — poignée exigée, AUCUN actionnable muet.
- **1 cas, le Retour sur une feuille avec veto** (`FermetureDeFeuilleTest`) : il appelait
  `onDismissRequest` sans passer par l'état (mesuré le 2026-08-16) ; il passe désormais par l'état, que
  le veto arrête, et l'appelant n'est plus appelé. La feuille reste à l'écran, ce qui compte. Les deux
  gardes de `VaultSheets.kt` et `AppLockSettings.kt` (veto + garde de `onDismissRequest`) restent ;
  seuls les commentaires de `VaultSheets.kt` changent.

## Essai à la main (2026-12-11, S24)

- **La barre d'écriture flottait au-dessus du clavier** (Patrice : « il y a un espace entre les 2 »). La
  marge du `Scaffold` contient déjà la barre de navigation, l'encart du clavier aussi : non consommée,
  `imePadding` la comptait deux fois. `consumeWindowInsets(padding)` dans l'éditeur, et dans l'écran du
  dépôt rapide (même motif). Mesuré sur l'émulateur API 34 en navigation par gestes : boutons à
  1300-1363 px pour un clavier à 1457 px avant, 1363-1426 px après (il reste la marge propre de la
  barre) ; clavier fermé, la barre reste au-dessus de la barre de navigation. Le dépôt rapide n'a pas
  été mesuré sur appareil.
- **Barre en haut, au-dessus du champ ?** Proposé par Patrice ; gardée au-dessus du clavier (place
  habituelle des éditeurs, à portée du pouce, n'apparaît qu'à la saisie). Essayée corrigée sur le S24,
  Patrice : « ok pour en bas, c'est bon ».
- Tests d'interface du paquet `ui` rejoués sur l'émulateur API 34 avec la correction : 394 sur 394.

## Audits de fin (2026-12-06)

Trois audits sur le delta `v3.6.0..feat/3.7.0` : `android-3-axes-auditor`, `android-i18n-strings-cleaner`
et une plongée `android-code-quality-deep-dive` sur la couche données de D-057. Chaque constat retenu a
été relu dans le code avant d'être corrigé.

- **H1 (3 axes)** — `WrongSecretException` et `MalformedVaultDataException` sont des `VaultException`, pas
  des `GeneralSecurityException` : les `catch` de `VersionsDeNotes.lister` et de `titresAMontrer` ne les
  arrêtaient pas, et un seul blob abîmé faisait échouer toute la liste des versions, ou tous les titres
  du coffre. Corrigé (la fermeture du coffre reste relancée dans `lister`).
- **M1 (3 axes) et son jumeau** — une note **vide** n'est pas scellée en entrant dans un coffre : déplacée
  vers un coffre, ou dans un dossier converti en coffre, elle y gardait ses versions en clair.
  `moveToFolder` efface désormais aussi pour une destination coffre ; la conversion et chaque ouverture
  d'un coffre (`reprotectPlaintextNotes`) effacent toute version en clair de ses notes
  (`NoteVersionDao.deleteClearInFolder`).
- **M1 (data-room)** — `enregistrer` décidait « scellée ou en clair » hors de sa transaction : un dossier
  devenu coffre entre-temps recevait une version en clair. La transaction relit la nature du dossier. En
  défense, `lister` ne montre jamais une version en clair dans un coffre ni une scellée hors d'un coffre.
- **M2 (3 axes)** — les titres d'un coffre ouvert (D-055) s'affichaient sur un accueil sans `FLAG_SECURE` :
  capture d'écran et vignette des récents les gardaient. `SecureWindowGuard` tant que la liste en montre.
- **B4 (data-room)** — `purgerLeJournal` n'attrapait que `SQLException` ; une base fermée entre-temps
  (`IllegalStateException`) faisait échouer un effacement pourtant fait.
- **i18n** — explication des versions réécrite dans les sept langues (elle taisait l'effacement à
  l'entrée ou à la sortie d'un coffre) ; guillemets typographiques en néerlandais ; deux tournures pt-BR.

Non retenus ou laissés : B5 (un checkpoint à chaque élagage — choix assumé, hors interface), I1, I2
(documentés dans le code), et les remarques de style des audits.

## Tests

- JVM : `HistoriqueDEcritureTest` (14 : regroupement par mot, pause, saut de ligne, Retour arrière,
  rétablir puis nouvelle frappe, modification au milieu, deux champs, désynchronisation, oubli, bornes,
  sélection seule, raccourcis).
- JVM : `CouleurVisibleTest` (filtre : sans filtre, une couleur, note d'un coffre fermé ; titres : coffre
  ouvert seulement, coffre fermé entre-temps ou titre vide, rien à déchiffrer sans coffre ouvert).
- Instrumentés : `ReglagesTest` compte trois interrupteurs et vérifie le nouveau (éteint par défaut,
  remonte le choix, suit l'état) ; `AccueilTest` reçoit le geste « exporter » ; `EditeurTest` vérifie
  que la barre Annuler / Rétablir suit l'historique, en écriture seulement. **Pas encore exécutés** (CI de
  la PR, ou émulateur).
- Parité des sept langues : `i18n.*`.
- D-057 — JVM : `SeanceDEcritureTest` (12), `PremiereLigneDeVersionTest` (3), `DureesDeVieTest` (une durée
  efface les versions). Instrumentés : `VersionsDeNotesTest` (en clair, les 20 dernières, scellées et
  illisibles coffre fermé, durée de vie, entrée dans un coffre, déplacement ordinaire, cascade),
  `VersionsDansLEditeurTest` (fin de séance, note seulement lue, restauration puis Annuler, coffre qui se
  ferme), `MigrationVersDixTest` (base de la 3.6.0 au schéma 11 → 12, cascade sur base migrée),
  `EditeurTest` (entrée du menu ; absente pour une durée de vie).
- Audits de fin — JVM : `CouleurVisibleTest` (un blob qui ne s'ouvre pas garde sa note verrouillée, pas
  toute la liste). Instrumentés : `VersionsDeNotesTest` (instants égaux, blob d'une autre version, note
  vidée déplacée vers un coffre, version en clair dans un coffre jamais montrée puis effacée à l'ouverture).
- D-058 — JVM : `MiseEnFormeTest` (sélection, curseur, titres, listes), `HistoriqueDEcritureTest` (une étape
  isolée ne se joint à rien), `ListesDeMarkdownTest` inchangé (la liste à cocher passe par `ParLignes`).
  Instrumentés : `EditeurTest` (les cinq boutons remontent leur geste, grisés quand le titre a le focus,
  absents en lecture ; l'entrée du menu remonte la case), `CasesDeLaNoteTest` (l'entrée passe par
  `mettreEnForme` ; un gras écrit, enregistré, et repris seul par un Annuler).
- D-059 — JVM : `ModelesDeNotesTest` (chaque modèle lu par le lecteur de l'aperçu : cases, titres de
  section, étapes numérotées ; le dernier marqueur garde son espace ; le jour dans deux titres
  seulement), `FormatDesDatesTest` (le jour seul est la date sans « · heure », huit langues).
  Instrumentés : `AccueilTest` (le menu ouvre les cinq modèles, un appui demande une note écrite du
  modèle ; aucun modèle dans les Archives ; le bouton + demande une note vierge), `CasesDeLaNoteTest`
  (copie du texte à l'écran, même dossier, ouverte ; copie d'une note de coffre scellée et relue ; note à
  durée de vie jamais copiée), `EditeurTest` (entrée du menu remontée ; absente pour une durée de vie).
- D-060 — JVM : `ElementsImprimesTest` (titre de la note, niveaux de titre, styles, listes imbriquées et
  leurs marques, numéros au-delà d'un `Int`, cases après leur numéro, grisé d'une tâche faite, élément
  vide qui garde sa case, citation dans une liste, code et texte non lu, tableau et filet, liste première
  dans un élément), `PaginationTest` (note vide = une page, coupe entre lignes, espace tombé en haut de
  page, titre jamais seul, rangée déplacée entière, ligne plus haute qu'une page), `NoteAImprimerTest`
  (texte à l'écran, nom de l'export, nom neutre d'une note de coffre, refus durée de vie / lecture
  unique, rien tant que la note n'est pas affichée). Instrumentés : `PagesImprimeesTest` (PDF relu par
  `PdfRenderer` : en-tête `%PDF-`, autant de pages qu'annoncé, de l'encre ; tous les blocs ; paysage et
  papier minuscule), `EditeurTest` (entrée du menu remontée ; absente pour une durée de vie).
- D-061 — JVM : `EtiquettesTest` (virgule, `#`, espaces ; casse ; étiquettes portées jamais réécrites ;
  bornes de l'import ; retrait ; note scellée absente des listes, suggestions et filtre ; ordre avec
  accents ; suggestions filtrées par le morceau tapé, vingt au plus ; suggestion touchée ; filtre sans la
  casse). Instrumentés : `CasesDeLaNoteTest` (étiquettes changées juste avant la fermeture gardées par la
  sauvegarde de fermeture ; refusées sur une note de coffre ; suggestions sans les étiquettes d'une note
  scellée), `EditeurTest` (entrée remontée ; absente sur une note de coffre, témoin compris), `AccueilTest`
  (la feuille du filtre offre les étiquettes et remonte celle choisie ; sans étiquette, elle dit où en
  ajouter ; filtre qui ne garde rien, retiré par sa puce ou par le bouton).
- D-062 — JVM : `RaccourcisTest` (identifiants des raccourcis inchangés, dans leur ordre). Instrumentés :
  `WidgetDesActionsTest` (trouvé par le service des widgets malgré un récepteur non exporté, écran
  d'accueil seulement, aucune minuterie ; chaque bouton : libellé dans la langue de l'appli, son
  `PendingIntent`, son activité non exportée ; Nouvelle note et Dicter demandent ce que demandent les
  raccourcis) — 3 / 3 sur l'émulateur API 29 le 2026-12-11.

## Textes et surfaces publiques

Dix-sept chaînes × sept langues (`home_filter_*`, `selection_export*`, `settings_vault_titles*`,
`note_editor_redo` ; Annuler reprend `common_undo` ; `depot_erased_when_away`, correctif P-1 ;
`note_versions*`, D-057) ; quatre de plus pour D-058 (`note_editor_format_*` ; la case reprend
`note_editor_menu_checklist`) ; vingt-trois pour D-059 (`home_new_from_template`, dix-neuf `template_*`,
`note_editor_menu_duplicate`, `note_duplicate_title`, `note_duplicate_failed`) ; une pour D-060
(`note_editor_menu_print`) ; quatorze pour D-061 (`note_editor_menu_tags`, `note_tags_*`,
`home_filter_tag*`) ; deux pour D-062 (`widget_actions_label`, `widget_actions_description`). Écrits le
2026-12-11, version 3.7.0 (510) : changelog fastlane 5101-5103 dans les sept langues (366 à 470 caractères ;
relu par `android-i18n-strings-cleaner`, « Opnieuw uitvoeren » et « color » corrigés), README (EN, FR), une
ligne de plus dans la fiche des sept langues (pt-BR à 3 811 caractères sur 4 000). Reste, à la
publication : la page du site (FR / EN / DE) et son flux.
