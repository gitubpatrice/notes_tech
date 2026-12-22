# Notes Tech

> Vos notes restent dans votre poche. Chiffrées, et hors ligne.

🇬🇧 [English version](README.md)

**v3.8.0 — décembre 2026** · [Politique de confidentialité](PRIVACY.md) · [Conditions d'utilisation](TERMS.md) · [Sécurité](SECURITY.fr.md)

Application de prise de notes Markdown chiffrée pour Android, écrite en **Kotlin** avec Jetpack
Compose. **100 % locale, sans permission Internet.** Interface en **anglais, français, allemand,
italien, espagnol, portugais du Brésil, néerlandais et polonais**. Coffres par dossier (phrase secrète Argon2id ou code lié au Keystore),
verrouillage de l'application par code et biométrie forte, recherche plein texte FTS5, dictée
Whisper sur l'appareil, rétroliens `[[note]]`, notes lues en fiche à leur couleur, mode panique en plusieurs étapes.

Pour les penseurs, thérapeutes, étudiants, chercheurs, auteurs et journalistes qui veulent prendre
des notes sensibles ou denses sans qu'elles quittent jamais leur téléphone.

**Ce qui la distingue de Notesnook / Obsidian / Bear / Logseq : aucune permission Internet —
l'application est techniquement incapable d'envoyer quoi que ce soit, et son manifeste permet de le
vérifier.**

---

## Nouveautés de la 3.8.0

- **Le polonais**, huitième langue : Réglages › Langue › Polski, avec la politique de confidentialité, les
  conditions et la fiche du magasin. Traduit avec l'aide d'une machine, pas encore relu par un locuteur
  natif : les corrections sont bienvenues dans les [issues](https://github.com/gitubpatrice/notes_tech/issues).
  Les pages légales disent, dans chaque langue, que la version française fait foi.
- **Recherche : un l trouve aussi un ł**, et l'inverse. « lodz » trouve « Łódź », dans la recherche et
  dans « Rechercher dans la note ». Les autres lettres accentuées (ó, ę, ż…) se trouvaient déjà sans leur
  accent.
- **Une nouvelle icône** : un bloc-notes blanc sur le damier Files Tech, dans la barre du haut aussi.
- **Corrigé : activer « Déverrouiller par biométrie » fermait l'appli sous Android 7 et 8** (3.7.0).
  Android n'y a pas de dialogue d'empreinte à lui, et celui que la bibliothèque montre à sa place refusait
  le thème de l'appli. Personne n'était bloqué : l'option restait éteinte, et le code PIN marchait toujours.
- **Le nom d'une sauvegarde porte l'heure**, par exemple `notes-tech-2026-12-22-134101.ntbackup`. Dans un
  dossier Nextcloud, une seconde sauvegarde du même jour remplaçait la première sans rien demander. Et
  le fichier d'une sauvegarde précédente, choisi pour la remplacer, n'est plus supprimé quand rien n'a
  pu y être écrit (appli fermée pendant que le sélecteur était ouvert, fichier qui ne s'ouvre pas).
- **Construction** : Gradle 9.9.4, SQLCipher 4.22.0, KSP 2.3.16, Hilt 2.61. Toujours aucune permission
  réseau : les mêmes quatre permissions.

## Nouveautés de la 3.7.0

- **Étiquettes** : ⋮ › Étiquettes dans une note — en ajouter une ou plusieurs d'un coup (« travail,
  maison »), en retirer une d'un appui, ou en reprendre une déjà utilisée. Sur l'accueil, ⋮ › Filtrer
  par étiquette. Jamais sur une note de coffre : ses étiquettes resteraient hors du chiffrement du coffre.
- **Modèles de notes** : ⋮ › Nouvelle note depuis un modèle — À faire, Liste de courses, Réunion,
  Journal, Recette. **Dupliquer** (⋮ dans une note) copie le texte à l'écran dans le même dossier.
- **Barre de mise en forme** sous la note, en écriture : gras, italique, titre, liste à puces, liste à
  cocher — un second appui reprend le premier —, avec **Annuler** et **Rétablir** (Ctrl+Z, Ctrl+Y au
  clavier).
- **Imprimer ou enregistrer en PDF** (⋮ dans une note), par l'écran d'impression d'Android, mis en page
  comme la note se lit. Un PDF n'est pas chiffré : il est enregistré là où vous le choisissez.
- **Versions précédentes d'une note** (⋮ › Versions précédentes) : les 20 dernières, gardées à la fin de chaque
  séance d'écriture, restaurées avec Annuler toujours possible ; celles d'une note de coffre sont
  chiffrées par son coffre ([#10](https://github.com/gitubpatrice/notes_tech/issues/10)).
- **Titres dans un coffre ouvert** (Réglages › Sécurité, éteint par défaut) : tant qu'un coffre est
  ouvert, ses notes montrent leur titre dans les listes au lieu de « Note verrouillée » ([#10](https://github.com/gitubpatrice/notes_tech/issues/10)).
- **Filtre par couleur** (⋮ › Filtrer par couleur) et **export des notes sélectionnées** en ZIP.
- **Un widget d'écran d'accueil** : Nouvelle note, Dicter, Dépôt rapide — il n'affiche aucune de vos
  notes.
- **Durcissement après un audit de sécurité complet** (décembre 2026, cinq constats faibles, tous
  corrigés) : le brouillon du dépôt rapide est effacé quand l'écran s'éteint ou après une minute
  d'absence ; une note à durée de vie ne peut plus être exportée seule ; le texte d'une note supprimée
  ne traîne plus dans le fichier de la base ; une restauration copie d'abord le fichier choisi, en un
  temps et une taille bornés, puis lit la copie ; copier depuis la feuille des liens d'une note de coffre
  passe par le presse-papiers protégé.
- Toujours aucune permission réseau : les mêmes quatre permissions.

## Nouveautés de la 3.6.0

- **Portugais du Brésil et néerlandais**, au choix dans Réglages › Langue, avec la politique de
  confidentialité, les conditions et la fiche de l'application. L'interface et la fiche en portugais
  du Brésil ont été traduites par [TraduxBR](https://github.com/TraduxBR)
  ([#81](https://github.com/gitubpatrice/notes_tech/pull/81)), merci ! Le néerlandais, et les pages
  légales en portugais du Brésil, ont été traduits avec une aide automatique et ne sont pas encore relus
  par un locuteur natif : les corrections sont bienvenues dans les
  [issues](https://github.com/gitubpatrice/notes_tech/issues). Les pages légales disent, dans chaque
  langue, que la version française fait foi.
- **Construction** : Android Gradle Plugin 9.5.3, Gradle 9.9.3, KSP 2.3.14. Rien d'autre ne change :
  toujours aucune permission réseau, les mêmes quatre permissions.

## Nouveautés de la 3.5.0

- **Listes à cocher** : une case se coche d'un toucher en lecture ; ⋮ › Liste à cocher met des cases
  devant les lignes, ou les retire ; Entrée continue une liste, Entrée sur un élément vide la termine.
- **Écran d'accueil** : Réglages › Écran d'accueil ouvre l'appli sur Toutes les notes ou sur la Boîte
  de réception ([#59](https://github.com/gitubpatrice/notes_tech/issues/59)).
- **Une recherche propre aux Archives**
  ([#72](https://github.com/gitubpatrice/notes_tech/issues/72)) ; Retour dans les Archives ramène à la
  liste affichée avant, au lieu de fermer l'appli.
- **Corrigé** : l'export et la sauvegarde disent qu'ils omettent les notes à durée de vie ; le dépôt
  rapide signale un collage ou un titre trop long ; un texte ou un fichier partagé vers Notes Tech est
  lu dans un délai borné.

## Nouveautés de la 3.4.0

- **Des notes à durée de vie** : ⋮ › Durée de vie… — une note s'efface pour de bon après 1 heure,
  24 heures, 7 ou 30 jours, ou quand on la referme après l'avoir rouverte. Sa carte montre ce qu'il lui
  reste. L'effacement a lieu à la prochaine ouverture de l'appli ou sur la liste, pas à la seconde près,
  et une telle note n'entre ni dans la sauvegarde ni dans l'export.
- **Partager une note scellée** : ⋮ › Partager scellée… — la note est chiffrée (Argon2id, AES-256-GCM)
  dans un fichier `.ntnote` que seul un code de 24 signes ouvre, affiché une fois et gardé nulle part.
  Envoyez le fichier par n'importe quelle appli et le code par un autre moyen ; elle peut être « à
  lecture unique » chez son destinataire. Une note scellée reçue s'ouvre par « Ouvrir avec » ou ⋮ ›
  Ouvrir une note scellée, et arrive dans la Boîte de réception une fois son code tapé — jamais dans un
  coffre.
- **Dépôt rapide** : écrire une note sans déverrouiller Notes Tech, depuis une tuile des réglages rapides
  ou un appui long sur l'icône. Il ne fait qu'écrire, dans la Boîte de réception : rien de ce que l'appli
  contient ne s'y lit.
- **Raccourcis sur l'icône** : Nouvelle note, Dicter, Dépôt rapide.
- **Clavier sans apprentissage** (Réglages › Sécurité, activé par défaut) : chaque champ demande au
  clavier de ne rien apprendre ; les champs de secret le demandent toujours.
- Sous le capot : AGP 9.5.0, Gradle 9.8.2, SQLCipher 4.20.0 ; DataStore, jamais utilisé, retiré.

## Nouveautés de la 3.3.0

Suggérées dans [#48](https://github.com/gitubpatrice/notes_tech/issues/48).

- **Archives** : une nouvelle entrée du menu, près de la Corbeille. Une note archivée quitte son
  dossier, « Toutes les notes » et la recherche, et reste dans les Archives, où elle s'ouvre
  et se modifie comme les autres. Ses notes y sont classées par mois, selon la date du tri choisi.
  Archiver et Désarchiver figurent aussi dans le menu ⋮ d'une note.
- **Sélectionner plusieurs notes** : un appui long sélectionne une note, un toucher en ajoute d'autres —
  ou « Tout sélectionner ». Puis archiver, déplacer, mettre à la corbeille (avec Annuler), épingler,
  mettre en favori, colorer ou supprimer définitivement, d'un coup. Un geste écrit toutes les notes
  sélectionnées ou aucune. Une note de coffre ne se sélectionne qu'une fois son coffre ouvert ; sortir
  des notes scellées de leur coffre pose la même question que l'éditeur.
- **Retour ferme le tiroir ouvert** au lieu de quitter l'appli.
- **Le curseur là où l'on écrit** : une nouvelle note, ou une note ouverte par Éditer, reçoit le curseur
  dans son corps et le clavier d'emblée, sans toucher.
- L'appui long de la 3.1.0 (éditer, corbeille, supprimer définitivement) est désormais celui de la
  sélection : avec une seule note sélectionnée, « Éditer » est dans son menu ⋮.

## Nouveautés de la 3.2.2

- **Corrigé** : la barre de sélection des champs de titre, de recherche et de coffre proposait les
  actions de texte des autres applications installées, qui recevaient le texte sélectionné. Elles
  disparaissent sur toutes les versions d'Android, comme déjà dans le corps de la note ; restent
  Couper, Copier, Coller, Tout sélectionner. (« Traduire » était coupé depuis la 3.1.1.)

## Nouveautés de la 3.2.1

- **Corrigé** : deux touchers rapides sur la flèche de retour d'une note laissaient un écran blanc —
  le second, pendant l'animation de fermeture, quittait aussi la liste des notes (aussi en 3.1.1 et
  3.2.0 ; Retour fermait l'appli, rien n'était perdu). Un écran qui s'en va ne navigue plus.
- **Corrigé** : un double toucher rapide sur « Nouvelle note » créait une seconde note vide, et un
  double toucher sur une note l'ouvrait deux fois.

## Nouveautés de la 3.2.0

- **Sauvegarde chiffrée** (Réglages → Sauvegarde chiffrée) : vos notes et dossiers, corbeille comprise,
  dans un seul fichier `.ntbackup`, chiffré (Argon2id, AES-256-GCM) par un code généré ou une
  passphrase de votre choix. Un coffre à passphrase voyage tel quel, toujours scellé par sa propre
  passphrase ; un coffre à code ouvert voyage dans le chiffrement de la sauvegarde et reçoit un nouveau
  code à la restauration. Restaurer ajoute et n'écrase jamais : tout le fichier est vérifié d'abord,
  puis écrit en une seule transaction.
- **Import** de fichiers Markdown ou texte, ou d'une archive ZIP de ces fichiers — un export de Notes
  Tech, un coffre Obsidian : dossiers conservés, frontmatter lu, jamais dans un coffre. 500 000
  caractères au plus par note.
- **Rechercher dans la note** : occurrences surlignées, « 3 / 12 », précédente et suivante, en lecture
  comme en écriture ; une note ouverte depuis un résultat de recherche s'ouvre avec sa recherche.
- **Partager vers Notes Tech** depuis une autre appli : un texte devient une note dans la Boîte de
  réception, des fichiers texte sont importés — après le verrou de l'appli, s'il est activé.
- **Notes longues** : le corps s'écrit désormais dans le champ de texte d'Android, qui ne dessine que
  les lignes à l'écran — sur un Galaxy S9, d'environ 1 s par frappe à 100 000 caractères à environ
  20 ms. Le clavier ne lit que le texte autour du curseur, le défilement glisse sur sa lancée, et la
  lecture d'une très longue note ne fige plus l'appli.

## Nouveautés de la 3.1.1

- **Corrigé** : en 3.1.0, un appui long dans une note en cours d'édition fermait l'appli ; impossible de
  coller, copier ou sélectionner du texte par le menu ([#36](https://github.com/gitubpatrice/notes_tech/issues/36)).
  Ce qu'on copie d'une note de coffre passe toujours par le presse-papiers protégé.
- **Plus de « Traduire » dans le menu de sélection.** Android l'ajoutait, et un toucher envoyait le texte
  sélectionné à une autre appli (celle de Google, qui le cherchait en ligne). L'appli coupe désormais le
  classifieur de texte d'Android ; Couper, Copier, Coller et Tout sélectionner restent.
- **Corrigé** : le modèle de dictée Whisper Tiny ne pouvait pas être importé — l'empreinte à laquelle
  l'appli le compare était fausse. Whisper Base, le modèle conseillé, n'était pas touché.
- **Soutenir le projet** : un lien dans À propos vers la page de dons, ouverte dans votre navigateur
  (l'appli n'a toujours pas la permission Internet).
- Textes juridiques précisés : la clause de responsabilité, et ce que devient un e-mail que vous envoyez.

## Nouveautés de la 3.1.0

- **Lecture** : toucher une note l'ouvre en lecture, sous forme de fiche à sa couleur — son titre, le
  texte mis en forme, sa date —, avec un bouton **Éditer** ; la coche ✓ enregistre et revient à la
  lecture. Une note vide s'ouvre en écriture.
- **Appui long sur une note** : éditer, mettre à la corbeille (avec Annuler) ou supprimer
  définitivement. Les actions d'une note de coffre ne sont proposées qu'une fois le coffre ouvert.
- **Couleurs** : huit couleurs pastel par note, depuis le menu ⋮, visibles dans les listes. Une note de
  coffre ne montre sa couleur que coffre ouvert ; comme ses étiquettes, la couleur est stockée hors du
  chiffrement propre au coffre (dans la base chiffrée) — la politique de confidentialité le dit.
- **« + » dans un coffre fermé** crée la note une fois le coffre déverrouillé.
- Un seul bleu pour les boutons principaux ; pages légales datées et relues contre le code ; chaîne de
  build passée à AGP 9. La base passe au schéma 10 (une colonne ajoutée, toutes les notes conservées).

## Nouveautés de la 3.0.0

**Notes Tech est réécrite en Kotlin.** Les versions 1.x et 2.x étaient construites avec Flutter. La
3.0.0 garde vos données : installée par-dessus une 2.0.x, elle ouvre la même base chiffrée et les
mêmes coffres — mesuré par-dessus la 2.0.3, la 2.0.4 et la 2.0.9 publiée, coffres à phrase secrète et
à code compris.

- **Verrouillage de l'application** : un code demandé à l'ouverture de Notes Tech, et l'empreinte (ou
  le visage, si le téléphone le juge sûr) si vous le souhaitez ; un délai avant reverrouillage ; son
  contenu est masqué dans l'écran des applications récentes.
- **Allemand, italien et espagnol**, en plus de l'anglais et du français.
- **Une application bien plus légère** : l'APK arm64 pèse environ **8 Mo**, contre 27 Mo.
- **Renforcements issus d'un audit de sécurité complet** (septembre 2026) :
  - refermer un coffre efface la note ouverte à l'écran ;
  - un texte supprimé, ou déplacé dans un coffre, est aussi effacé de l'index de recherche ;
  - une copie depuis une note de coffre passe par le presse-papiers protégé, et le clavier est prié
    de ne rien apprendre de ce que vous y tapez ;
  - les actions de texte d'autres applications n'apparaissent plus dans le menu de sélection, et
    aucune police d'émojis n'est demandée aux services Google ;
  - un effacement panique interrompu s'achève au lancement suivant ;
  - les fichiers en clair laissés dans le cache par la 2.x sont effacés au premier lancement.
- **Avant Android 9, plus de nouveau coffre à code** : Android ne sait pas y lier sa clé au
  déverrouillage du téléphone. Un coffre à code existant s'ouvre toujours, et le dit.

⚠️ **Cette mise à jour est sans retour.** Android refuse de réinstaller une 2.x par-dessus la 3.0.0,
et désinstaller efface vos notes avec leur clé. Dans le doute, exportez ce que vous voulez garder
avant de mettre à jour.

⚠️ **Les copies F-Droid et GitHub ne se mettent pas à jour l'une l'autre** : F-Droid signe Notes Tech
avec sa propre clé. Une copie installée depuis F-Droid reçoit la 3.0.0 par F-Droid.

---

## Promesse de confidentialité

- **Aucune permission `INTERNET`.** Le manifeste fusionné de la version publiée en porte exactement
  quatre :
  - `RECORD_AUDIO` — demandée à l'usage, seulement si vous activez la dictée ;
  - `USE_BIOMETRIC` et `USE_FINGERPRINT` — ajoutées par AndroidX Biometric pour le verrouillage ;
    accordées à l'installation, elles ne donnent accès à aucune donnée ;
  - `com.filestech.notes_tech.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` — ajoutée par AndroidX,
    niveau `signature`, interne à l'application.

  [`tools/check-manifest-permissions.py`](tools/check-manifest-permissions.py) contrôle le manifeste
  fusionné, et non le manifeste source, qui ne déclare `INTERNET` que pour la retirer.
- Aucun compte, aucune inscription, aucun traceur, aucune publicité, aucune télémétrie.
- Libre sous licence Apache 2.0 : tout le code peut être inspecté.
- `allowBackup=false` et `dataExtractionRules` complètes : rien ne sort par la sauvegarde Android ni
  par un transfert d'appareil à appareil.
- Le modèle Whisper est importé par vous, via le sélecteur de fichiers du système — jamais embarqué,
  jamais téléchargé par l'application.

---

## Fonctions

### Édition Markdown
- Création, édition, enregistrement automatique.
- **Lecture et écriture** : une note s'ouvre en lecture — titres, listes, emphase et liens mis en
  forme —, et **Éditer** permet de l'écrire. Un lien `[[Titre]]` ouvre la
  note qu'il désigne ; un lien `http`, `https` ou `mailto` s'ouvre dans l'application du système, tout
  autre schéma est ignoré. Les images ne sont jamais chargées : leur texte de remplacement s'affiche.
- **Listes à cocher** (3.5.0) : une case `- [ ]` se coche d'un toucher en lecture, et une tâche faite
  est grisée. En écriture, ⋮ › **Liste à cocher** met des cases devant les lignes du curseur ou de la
  sélection, et Entrée continue toute liste — une case, une puce, le numéro suivant — ; Entrée sur un
  élément vide la termine.
- **Barre de mise en forme** (3.7.0) : gras, italique, titre, listes, liste à cocher ; **Annuler /
  Rétablir** ; les **20 dernières versions** d'une note ; **modèles** et **Dupliquer** ; **imprimer ou
  enregistrer en PDF**.
- **Étiquettes** et filtre par étiquette, filtre par couleur (3.7.0).
- Épingler, favoris, couleurs, archives, corbeille (30 jours), ordre de tri, thème clair / sombre / système ;
  la liste à l'ouverture, **Toutes les notes** ou la **Boîte de réception** (3.5.0).
- **Recherche** : celle de l'accueil parcourt les notes qui ne sont pas archivées ; les **Archives** ont la
  leur, dans leurs seules notes (3.5.0, [#72](https://github.com/gitubpatrice/notes_tech/issues/72)).

### Coffres par dossier
- **Mode phrase secrète** — Argon2id (64 Mio, t = 3) et AES-256-GCM. La clé du coffre (32 octets
  aléatoires) est enveloppée par la clé dérivée de la phrase secrète et rangée dans la base SQLCipher.
- **Mode code** — 4 à 6 chiffres, Argon2id allégé (32 Mio, t = 2) et une clé Keystore propre à chaque
  coffre ; **5 échecs effacent la clé du coffre**. Demande Android 9 ou plus récent.
- Chiffrement authentifié lié à son contexte (le dossier pour la clé, la note pour le contenu), et un
  vérificateur à temps constant qui détecte un mauvais secret sans déchiffrer les notes.
- **Verrouillage automatique** dès que l'application passe en arrière-plan, et après un délai choisi
  (5, 15, 30 ou 60 minutes, ou jamais ; 15 par défaut).

### Verrouillage de l'application
- Code de 4 à 6 chiffres, vérifié par Argon2id et une clé HMAC gardée par le Keystore ; délais
  croissants après cinq erreurs.
- Déverrouillage biométrique fort (classe 3) facultatif, adossé à sa propre clé Keystore.
- Reverrouillage immédiat, ou après 15 secondes, 1 minute ou 5 minutes en arrière-plan.

### Recherche
- Recherche plein texte **FTS5** instantanée (analyseur `unicode61`, accents ignorés). Le texte
  supprimé est aussi effacé de l'index (`secure-delete`).
- **Rechercher dans la note** : les occurrences d'une recherche surlignées dans la note à l'écran, l'une
  après l'autre.

### Sauvegarde, import et partage
- **Sauvegarde chiffrée** dans un fichier `.ntbackup` que vous gardez, restaurée sur ce téléphone ou un
  autre.
- **Import** de fichiers Markdown ou texte et d'archives ZIP ; **partage** de textes ou de fichiers depuis
  d'autres applis.

### Dictée Whisper
- **whisper.cpp 1.8.3**, compilé dans l'application à partir de ses sources et exécuté sur l'appareil.
- Whisper Base q5_1 (57 Mo) ou Tiny q5_1 (32 Mo), téléchargé par votre navigateur
  depuis la source officielle puis importé ; contrôlé par SHA-256 avant usage.
- Les enregistrements sont supprimés une fois transcrits.

### Rétroliens
- Liens `[[Titre]]` avec autocomplétion, panneau Mentions / liens sortants ; un lien vers une note
  inexistante se rattache dès que celle-ci apparaît.

### Export Markdown
- Une note en `.md`, avec un en-tête lisible par Obsidian, Logseq, Bear, Foam ou Dendron.
- Tout en ZIP : un dossier par dossier de notes, plus un README.

### Mode panique
- Réglages → Mode panique, confirmé en tapant le mot demandé (`EFFACER` en français, `WIPE` en anglais).
- Une séquence ordonnée, où une étape en échec n'arrête pas les suivantes : fenêtre protégée, dictée
  arrêtée et interdite, presse-papiers vidé, coffres verrouillés, clés des coffres à code et du
  verrouillage supprimées, **clé de la base détruite**, exports et enregistrements effacés, en-tête de
  la base écrasé et fichiers supprimés, modèle vocal, préférences et cache effacés. Interrompue, elle
  reprend au lancement suivant.

### Protection de l'écran
- Activée par défaut : ni capture d'écran, ni aperçu dans l'écran des applications récentes.

---

## Installation

1. **APK publié** — depuis les [Releases GitHub](https://github.com/gitubpatrice/notes_tech/releases),
   l'APK universel (`notes-tech-universel-3.2.2.apk`, tous téléphones), ou le fichier plus léger de
   votre appareil (`arm64-v8a` convient à presque tous les téléphones depuis 2016). Vérifiez l'empreinte SHA-256 publiée dans les notes de version.
2. **F-Droid** — [f-droid.org/packages/com.filestech.notes_tech](https://f-droid.org/packages/com.filestech.notes_tech/),
   construite et signée par F-Droid.
3. **Construction locale** — section suivante.

Pas de Play Store : aucun compte n'est nécessaire pour installer.

---

## Construction locale

Prérequis : JDK 17, SDK Android 37, NDK `27.0.12077973` et CMake 3.22.1 (épinglés dans
`app/build.gradle.kts`). Gradle 9.8.2 arrive avec le wrapper.

```bash
./gradlew testDebugUnitTest lintDebug
./gradlew assembleRelease -Pnotestech.replaceInstalledApp=true
```

⚠️ Sans `-Pnotestech.replaceInstalledApp=true`, la construction s'installe **à côté** de Notes Tech,
sous `com.filestech.notes_tech.next`, avec un stockage à elle et vide : elle ne peut ni voir ni
remplacer une copie installée. C'est ainsi que le portage a été développé sans jamais toucher à des
données réelles.

La version se trouve dans [`version.properties`](version.properties) ; chaque APK par ABI porte
`versionCode × 10 + ABI` (1 = armeabi-v7a, 2 = arm64-v8a, 3 = x86_64), le schéma qu'exige F-Droid,
et l'APK universel `versionCode × 10`.

## Technique

- Kotlin 2.4, Jetpack Compose (Material 3), Hilt, Room sur **SQLCipher** 4.20
- Bouncy Castle (Argon2id), Keystore Android, AES-256-GCM de la plateforme
- `org.jetbrains:markdown` (aperçu), whisper.cpp par JNI (dictée)
- **Aucune bibliothèque réseau**

Composants tiers et leurs licences : [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

## Cibles

- minSdk 24 (Android 7.0), targetSdk 36
- Testée sur Samsung Galaxy S9 (Android 10) et S24 FE (Android 16)

## Comment elle a été construite

Les notes de conception, décisions, pièges et l'audit de sécurité du portage sont dans
[`docs/`](docs/) et [`audits/`](audits/) — commencer par [`docs/README-PORTAGE.md`](docs/README-PORTAGE.md).

---

## Licence

[Apache License 2.0](LICENSE) — voir aussi [`NOTICE`](NOTICE) et
[`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

## La suite Files Tech

Notes Tech fait partie de la suite [Files Tech](https://files-tech.com/), des applications Android
respectueuses de la vie privée :
- [PDF Tech](https://github.com/gitubpatrice/PDF-TECH)
- [Read Files Tech](https://github.com/gitubpatrice/READ-FILES-TECH)
- [Pass Tech](https://github.com/gitubpatrice/pass_tech)
- [Agenda Tech](https://github.com/gitubpatrice/AGENDA-TECH)
- [SMS Tech](https://github.com/gitubpatrice/SMS-TECH)
- [App Manager Tech](https://github.com/gitubpatrice/APP-MANAGER-TECH)
