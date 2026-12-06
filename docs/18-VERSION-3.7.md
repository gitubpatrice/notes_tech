# Notes Tech 3.7.0 — filtre par couleur, export de la sélection, titres d'un coffre ouvert

> Décidée par Patrice le 2026-12-06, sur cinq idées proposées : « fais le 1, le 2, 3, 4 et 5 et audit
> complet ». Les n° 1 (historique des versions, issue #10 point 2) et n° 5 (Annuler / Rétablir dans
> l'éditeur) suivent ; ce fichier les recevra quand ils seront tranchés.

## Contenu

| Pièce | Origine | État |
|---|---|---|
| **D-053** Filtre par couleur dans les listes | idée n° 3, Patrice 2026-12-06 | codé, tests JVM verts |
| **D-054** Exporter la sélection en archive ZIP | idée n° 4, Patrice 2026-12-06 | codé, tests JVM verts |
| **D-055** Titres dans un coffre ouvert (réglage, éteint par défaut) | issue #10 point 1, idée n° 2 | codé, tests JVM verts |
| Annuler / Rétablir dans l'éditeur | idée n° 5 | à faire |
| Historique des versions d'une note | issue #10 point 2, idée n° 1 | choix à confirmer par Patrice |
| Audit de sécurité complet (palier profond) | Patrice 2026-12-06 | en cours, rapport dans `audits/` |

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

## Tests

- JVM : `CouleurVisibleTest` (filtre : sans filtre, une couleur, note d'un coffre fermé ; titres : coffre
  ouvert seulement, coffre fermé entre-temps ou titre vide, rien à déchiffrer sans coffre ouvert).
- Instrumentés : `ReglagesTest` compte trois interrupteurs et vérifie le nouveau (éteint par défaut,
  remonte le choix, suit l'état) ; `AccueilTest` reçoit le geste « exporter ».
- Parité des sept langues : `i18n.*`.

## Textes et surfaces publiques

Neuf chaînes × sept langues (`home_filter_*`, `selection_export*`, `settings_vault_titles*`). À écrire au
moment de la version : changelog fastlane (≤ 500 caractères), README, page du site (FR / EN / DE).
