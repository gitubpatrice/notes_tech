# Politique de sécurité — Notes Tech

*English version: [SECURITY.md](SECURITY.md)*

**Version actuelle : v3.8.0 — décembre 2026** (déverrouillage biométrique sous Android 7 et 8, une sauvegarde qui n'est plus écrasée, polonais). Notes Tech 3.0 est une réécriture en Kotlin. Le journal
de sécurité des versions Flutter 1.x et 2.x est conservé tel quel, dans
[`SECURITY.fr.md` au tag v2.0.9](https://github.com/gitubpatrice/notes_tech/blob/v2.0.9/SECURITY.fr.md).

## v3.8.0 — le dialogue d'empreinte sous Android 9, et une sauvegarde qui n'est plus écrasée (2026-12)

- **Déverrouillage biométrique sous Android 7 et 8.** Android n'a pas de dialogue d'empreinte à lui
  avant Android 9 : androidx.biometric en montre un à sa place, un dialogue AppCompat, qui refusait le
  thème de l'appli. Activer « Déverrouiller par biométrie » fermait donc l'appli. L'option ne s'activait
  jamais, et le code PIN marchait toujours. Le thème nomme désormais un style AppCompat pour ce
  dialogue ; la clé, les réglages de la demande (biométrie forte, clé liée aux doigts enregistrés) et le
  code PIN ne changent pas. AppCompat était déjà dans l'APK, apportée par androidx.biometric ; elle est
  maintenant déclarée. **Le champ de la note reste un `EditText` du système**, comme en 3.7.0 : celui
  d'AppCompat confierait le collage et le glisser-déposer à un récepteur de contenu et réécrirait le
  texte par EmojiCompat, du code à lui autour des fermetures du presse-papiers et du glisser du champ
  qui tient le texte en clair d'une note de coffre.
- **Le nom d'une sauvegarde porte l'heure.** Le fournisseur de documents de Nextcloud rend le fichier
  qui porte déjà ce nom au lieu d'en créer un nouveau : une seconde sauvegarde du même jour écrasait la
  première. La sauvegarde précédente était alors perdue aussi au moindre échec de la seconde, car
  l'appli supprime un document qu'elle n'a pas pu remplir. Chaque sauvegarde a désormais son nom, à la
  seconde près. Et un document qui contenait déjà des octets n'est plus jamais supprimé s'il n'a pas
  été ouvert en écriture : l'utilisateur peut choisir le fichier d'une sauvegarde précédente pour la
  remplacer, et si l'appli se fermait pendant que le sélecteur était ouvert, ou si le fichier ne
  s'ouvrait pas, cette sauvegarde intacte était supprimée sans rien à sa place.
- **Recherche : un l trouve aussi un ł.** Un mot qui contient `l` ou `ł` est cherché sous ses deux
  écritures. Chaque mot reste une phrase entre guillemets : ce que l'utilisateur tape n'est toujours
  jamais lu comme de la syntaxe FTS5.
- **SQLCipher 4.22.0** (SQLite 3.55.0). Ses changements depuis la 4.20 portent sur des fonctions que
  Notes Tech n'utilise pas (`rekey`, `cipher_migrate`, `sqlcipher_export`, en-têtes en clair).
- Toujours les mêmes quatre permissions, aucune pour le réseau.

## v3.7.0 — l'audit de décembre, et de nouvelles sorties tenues étroites (2026-12)

Un audit de sécurité complet de la 3.6.0 ([rapport](audits/securite-2026-12-06.md), 2026-12-06) n'a
rien trouvé de critique, d'élevé ni de moyen, et cinq constats FAIBLES. Tous les cinq sont corrigés :

- **Dépôt rapide** : un brouillon pas encore déposé est effacé dès que l'écran s'éteint, ou après plus
  d'une minute hors du premier plan ; rouvrir la tuile le rendait à qui tenait le téléphone. Un détour
  court (copier un numéro dans une autre application) le garde encore, et l'écran le dit.
- **Une note à durée de vie** ne s'exporte plus seule, comme elle ne s'exportait déjà plus dans une
  archive : la copie exportée, en clair, survivait à la note.
- **L'effacement définitif** est suivi d'un checkpoint WAL (`TRUNCATE`) — une note, une sélection, la
  corbeille, la purge des durées de vie, un dossier supprimé —, comme chaque entrée de notes dans un
  coffre : une image de la note pouvait rester dans les fichiers de la base jusqu'à ce que SQLite en
  réutilise les pages.
- **La restauration** copie d'abord le fichier choisi dans le cache privé de l'application, en
  120 secondes et 64 Mo au plus, puis lit la copie : plus aucun octet du fournisseur d'une autre
  application n'est lu pendant la transaction de la base. Les copies restées sont purgées au démarrage
  suivant.
- **Dans une note de coffre**, copier depuis la feuille « insérer un lien » passe par le presse-papiers
  protégé, comme l'éditeur ; la feuille, une fenêtre à part, avait perdu cette protection.

Ce que tiennent les nouveautés :

- **Les versions précédentes** (les 20 dernières par note), dans un coffre, sont scellées comme la
  note — clé du coffre, données associées `note-version/<note>/<version>`, si bien qu'une version ne
  s'ouvre ni à la place d'une autre ni à celle d'une note — et lisibles coffre ouvert seulement ; le dialogue se ferme
  avec le coffre et sa fenêtre est protégée dès la première image. Une note à durée de vie n'en garde
  aucune. Les versions sont effacées dès que leur note franchit la frontière d'un coffre, dans un sens
  comme dans l'autre, et ne sont ni dans la sauvegarde ni dans l'export.
- **Annuler / Rétablir** garde son historique en mémoire seulement — jamais dans l'état sauvegardé —,
  oublié au chargement d'une note et à la fermeture de son coffre.
- **Les titres dans un coffre ouvert** (un réglage, éteint par défaut) : le titre seul — jamais
  l'extrait ni les étiquettes —, jamais dans l'état mis en cache de la liste, disparu à l'image suivante
  quand le coffre se ferme ; tant que la liste en montre un, la fenêtre est protégée des captures et de
  la vignette des applications récentes.
- **Exporter une sélection** laisse de côté les notes d'un coffre fermé et les notes à durée de vie, et
  dit combien.
- **Imprimer ou enregistrer en PDF** : le texte part vers le système d'impression d'Android, puis vers
  le service d'impression et l'imprimante que l'utilisateur choisit (une imprimante réseau le reçoit du
  service d'impression, pas de Notes Tech, qui n'a toujours aucune permission réseau), ou dans un PDF
  non chiffré là où l'utilisateur l'enregistre. L'aperçu d'impression est un écran du système, qui n'est
  pas protégé des captures. Aucune WebView : l'application met elle-même le texte en page. Le nom du
  travail, que le système montre (écran verrouillé compris) et donne au PDF, est neutre pour une note de
  coffre ou scellée. Une note à durée de vie n'est jamais imprimée. La panique n'atteint ni un PDF
  enregistré ni un travail déjà confié à Android. Aucune permission.
- **Les étiquettes** ne sont jamais ajoutées à une note de coffre : elles resteraient en clair, hors du
  chiffrement du coffre. Celles qu'une telle note porte d'avant ne se montrent nulle part — carte,
  suggestions, filtre.
- **Widget de l'écran d'accueil** : trois boutons, rien qui vienne des notes. Un widget est dessiné par
  le lanceur, hors de portée du verrou de l'application, de la panique et de la fenêtre protégée.
  Des `PendingIntent` explicites et immuables vers les activités non exportées des raccourcis, un
  récepteur non exporté, écran d'accueil seulement — jamais l'écran verrouillé —, aucune mise à jour
  périodique.
- Toujours les mêmes quatre permissions, aucune pour le réseau ; la politique de confidentialité dit
  tout cela, dans les sept langues.

## v3.5.0 — le partage entrant tenu comme les notes scellées (2026-11)

- **Partage entrant** : le fournisseur d'une autre application est désormais lu comme les notes scellées
  le sont depuis la 3.4.0 — sur un fil à lui, un partage à la fois, et chaque flux ouvert FERMÉ quand le
  délai de 20 secondes expire. Jusque-là, le délai cessait d'attendre mais laissait une lecture bloquée
  occuper un fil du pool d'E/S partagé. Un flux qui répond 0 octet sans fin est refusé : il faisait
  tourner la boucle de lecture sur un cœur.
- **Cocher une case depuis la lecture** écrit trois caractères, `[ ]` ↔ `[x]`, à la position de la case
  dans la note, et seulement si ces trois caractères sont toujours une case ; par le même chemin qu'une
  frappe, donc une note de coffre est enregistrée chiffrée. Les cases des pages légales restent inertes.
- Aucune nouvelle permission, aucun réseau, aucune nouvelle donnée conservée : le choix de l'écran
  d'accueil est un réglage, remis à zéro par la panique avec les autres.

## v3.4.0 — de nouvelles portes, tenues étroites (2026-11-09)

- **Le dépôt rapide écrit sans le verrou de l'appli.** Le verrou est une barrière de lecture — la base
  s'ouvre sans secret de l'utilisateur, comme depuis la 3.0.0. L'activité du dépôt n'est pas exportée
  (la tuile et le raccourci la démarrent au nom de l'appli), ne lit rien, écrit une note dans la Boîte de
  réception — jamais un coffre —, tient une fenêtre protégée, coupe elle-même les actions de texte des
  autres applis et le classifieur (elle peut être la première activité de son processus), garde son texte
  hors de l'état sauvegardé, et n'écrit rien pendant une panique en cours. La tuile demande d'abord le
  déverrouillage du téléphone.
- **Les raccourcis de l'icône** arrivent sur une activité non exportée qui dépose la demande en mémoire ;
  `MainActivity` continue d'ignorer ce que porte un intent ; la demande ne s'exécute qu'appli déverrouillée.
- **Les notes scellées** reprennent le conteneur de la sauvegarde (Argon2id m=64 Mio t=3, AES-256-GCM,
  l'en-tête en AAD) sous leur propre magie. Seul un code généré de 24 signes (120 bits) en ouvre une ; il
  est affiché une fois, gardé nulle part, copié seulement par le presse-papiers sensible ; le nom du
  fichier ne dit rien de la note. À la réception : une activité `VIEW` exportée ne lit qu'un `content://`
  d'une autre appli, borné en taille (4 Mio) et en temps, la magie vérifiée d'abord ; rien n'est
  déchiffré avant le déverrouillage ; le code tapé n'atteint jamais un Bundle ; un code faux et un fichier
  abîmé se ressemblent ; une note reçue va dans la Boîte de réception, jamais un coffre.
- **Les notes à durée de vie** sont effacées par le DELETE même de « Supprimer définitivement » (index
  plein texte, `secure-delete`, liens) ; elles sont exclues de la sauvegarde et de l'export. Une durée de
  vie suit l'horloge du téléphone : avancer la date efface les notes dont elle dépasse le terme. « Après
  lecture » efface à la fermeture de l'éditeur — retour, ou appli fermée —, jamais sur une rotation ; si
  Android arrête l'appli avant, la note part à sa fermeture suivante.
- **Clavier** : `IME_FLAG_NO_PERSONALIZED_LEARNING` sur chaque champ par défaut, toujours sur les champs
  de secret.

## v3.3.0 — archives et sélection : les règles des coffres, pour plusieurs notes à la fois (2026-11-09)

La sélection agit sur plusieurs notes à la fois — archiver, déplacer, mettre à la corbeille, épingler,
mettre en favori, colorer, supprimer définitivement — selon les règles qu'avait une note seule :

- **Une note d'un coffre fermé ne se sélectionne qu'une fois son coffre ouvert**, et le geste revérifie
  chaque note au moment de s'exécuter, sur une lecture fraîche : une seule note protégée d'un coffre
  fermé retient tout le geste jusqu'à ce que son secret soit donné. Mettre à la corbeille, supprimer ou
  archiver ne demande aucune clé : c'est ce contrôle qui empêche quiconque a franchi le verrou de
  l'application de toucher, depuis la liste, aux notes d'un coffre fermé.
- **Des notes scellées ne sortent de leur coffre qu'après la question de l'éditeur**, reposée par la
  couche de données dans la transaction du déplacement ; un coffre fermé choisi comme destination
  demande d'abord son propre secret.
- **Un geste écrit toutes les notes sélectionnées ou aucune** (une transaction) : un coffre qui se ferme
  en cours de route annule ce qui était déjà écrit.
- Archiver écrit un seul drapeau ; ni le contenu d'une note ni son bloc scellé ne sont touchés.

Permissions, stockage et chiffrement sont ceux de la 3.2.2.

## v3.2.2 — actions de texte des autres applications dans les champs Compose (2026-10-31)

Compose foundation 1.12 ajoute à la barre de sélection de ses champs de texte toute application
visible de Notes Tech qui déclare une action `ACTION_PROCESS_TEXT` — n'importe laquelle le peut, sous
n'importe quel nom — et lui remet le texte sélectionné. Avant Android 11, toutes les applications
installées sont visibles. Le corps de la note, champ natif, ne gardait déjà que les entrées d'édition ;
les champs de titre, de recherche et de coffre, non. `MainActivity` coupe désormais
`ComposeFoundationFlags.isSmartSelectionEnabled` avant la première composition, sur toutes les
versions d'Android. Le classifieur de texte (« Traduire ») est coupé depuis la 3.1.1. Permissions,
stockage et chiffrement sont ceux de la 3.2.1.

## v3.2.1 — aucun changement de sécurité (2026-10-30)

Un correctif de navigation : deux touchers rapides sur la flèche de retour d'une note laissaient un
écran vide, un double toucher sur « Nouvelle note » créait une seconde note. Permissions, stockage et
chiffrement sont ceux de la 3.2.0.

## v3.2.0 — sauvegarde chiffrée, import, partage entrant, le champ du corps (2026-10-30)

- **Sauvegarde chiffrée** (`.ntbackup` v1) : un en-tête de 48 octets authentifié comme données associées
  (version du format, paramètres Argon2id — t = 3, m = 64 Mio, p = 1, refusés avant toute dérivation
  s'ils diffèrent —, sel, nonce), puis AES-256-GCM en flux ; le contenu est lu jusqu'à la fin de son
  flux, donc l'étiquette est toujours vérifiée. Bornée à 64 Mio sur ce qui est réellement lu. Le fichier
  est écrit dans le cache de l'appli AVANT l'ouverture du sélecteur — tout coffre se verrouille quand
  l'appli passe en arrière-plan —, puis copié et relu, comparé par SHA-256 ; la copie du cache est
  effacée à chaque sortie, à chaque démarrage et par le mode panique. Restaurer, c'est une passe d'essai
  puis une passe d'écriture dans une seule transaction Room, liée aux octets de l'essai par SHA-256 ; les
  clés Keystore qu'une passe échouée a créées pour des coffres à code ne sont supprimées que si leur
  coffre n'est pas en base. Le mode panique n'atteint pas une sauvegarde rangée hors de l'appli, et
  l'écran le dit. Deux relectures externes (GPT-5.6), de la conception et du code ; chaque constat traité.
- **Import et partage entrant** : UTF-8 strict, 500 000 caractères au plus par note ; 5 000 fichiers et
  100 Mio décompressés par import (une bombe ZIP l'arrête), 20 fichiers et 16 Mio par partage, lus un
  fichier à la fois ; jamais dans un coffre. L'activité de partage est exportée mais sans interface :
  elle borne ce qu'elle reçoit et le confie en mémoire à l'appli. `MainActivity` jette toujours tous
  les extras, et la note n'est créée qu'après le verrou de l'appli.
- **Le corps d'une note est un `EditText`** — Compose dessine toutes les lignes d'un texte à chaque
  image, et une longue note devenait impossible à écrire. Ce qu'un `EditText` ouvre, refermé : la barre
  de sélection garde couper, copier, coller et tout sélectionner (ni Partager, ni Saisie automatique, ni
  appli `PROCESS_TEXT` — Android 10 et avant les listent toutes) ; Copier et Couper passent par le
  presse-papiers protégé d'une note de coffre, et une coupe n'efface son texte qu'une fois copié ; ni
  saisie automatique, ni capture de contenu (Android 11 et suivants ; la fenêtre d'une note de coffre est
  en `FLAG_SECURE`), ni correcteur orthographique, rien dans l'état sauvegardé. Une note de coffre
  demande au clavier de ne pas apprendre, et sa sélection ne peut pas être glissée vers une autre appli.
  Le clavier lit 5 000 caractères autour du curseur, jamais la note entière — une longue sélection, rien.
  Relu par GPT-5.6 ; chaque nouvelle défense vue échouer une fois retirée.

## v3.1.1 — l'appui long qui fermait l'éditeur (2026-10-29)

- **La 3.1.0 se fermait à chaque appui long dans l'éditeur** : impossible de coller, de copier ou de
  sélectionner du texte par la barre de sélection, dans aucune note
  ([#36](https://github.com/gitubpatrice/notes_tech/issues/36)). En cause, le presse-papiers protégé des
  champs de l'éditeur (audit du 2026-09-26, F1) : un `Clipboard` Compose ordinaire, que Compose 1.12,
  livré avec la 3.1.0, refuse avant d'afficher la barre de sélection. C'est désormais un
  `AndroidClipboard`. Ce qu'on copie d'une note de coffre passe toujours par la voie protégée (marqué,
  effacé après 60 s, purgé par le mode panique) : les tests de F1 sont inchangés et passent.
- Un défaut de disponibilité, pas une fuite : l'appli se fermait avant toute copie. De nouveaux tests font
  un appui long sur un vrai champ, note ordinaire et note de coffre ; ils échouent sur le code de la 3.1.0.
- **La barre de sélection proposait « Traduire »**, ajouté par le classifieur de texte du système ; un
  toucher confiait le texte sélectionné à une autre appli — sur l'émulateur de test, l'appli Google, qui le
  cherchait en ligne. Le texte d'une note de coffre sortait ainsi, hors du presse-papiers protégé : la
  famille que l'audit du 2026-09-26 avait fermée en retirant les requêtes `PROCESS_TEXT`, atteinte par une
  autre porte. Probablement présent depuis la 3.0.0 : Compose 1.11 porte déjà ces entrées (non mesuré) ;
  la 3.1.0 les masquait en plantant avant. L'activité pose désormais `TextClassifier.NO_OP` sur son `TextClassificationManager`, celui que
  Compose lit pour tous les champs de toutes les fenêtres, dialogues et feuilles compris. Perdus : la
  sélection intelligente et les actions du classifieur. Testé sur l'activité réelle, avec un témoin ;
  mesuré sur la build release.
- **Le modèle Whisper Tiny n'avait jamais pu être importé** : son SHA-256 dans `SttModelCatalogue` ne
  correspondait à aucun fichier publié. Le contrôle, lui, tenait — il refusait le vrai fichier. L'empreinte
  est corrigée d'après l'oid LFS du fichier sur Hugging Face, recoupé avec le SHA-1 que publie le README du
  dépôt ; le fichier n'a pas changé depuis 2023. L'empreinte de Whisper Base était juste.

## v3.1.0 — appui long, mode lecture, couleur des notes (2026-10-10)

- **Mettre à la corbeille ou effacer une note de coffre ne demande aucune clé** : la ligne part, blob
  scellé compris. L'appui long sur une note, et la nouvelle « Supprimer définitivement » de l'éditeur,
  vérifient donc le coffre **au moment d'agir, sur une relecture de la note** : coffre fermé, le geste
  demande le secret et s'exécute une fois le coffre ouvert. Prouvé par sabotage : sans ce contrôle, les
  tests de refus échouent.
- **La couleur d'une note est stockée hors de l'enveloppe du coffre**, comme ses étiquettes (dans la base
  SQLCipher). Les listes ne l'affichent sur une note de coffre que coffre ouvert, et la masquent à
  nouveau au verrouillage automatique. La politique de confidentialité le dit désormais, pour les
  étiquettes aussi.
- **Le mode lecture** garde les protections d'une note de coffre (FLAG_SECURE, session, verrouillage
  automatique), n'ouvre aucun clavier, et son rendu n'est pas sélectionnable — aucun chemin de copie qui
  contournerait le presse-papiers protégé.
- **Schéma 10** : une colonne facultative (`color_id`), ajoutée par une migration rejouée en test sur une
  base Flutter et sur une base adoptée par la 3.0.0 ; aucune note ni aucun blob scellé ne change.
- Relu modification par modification par deux modèles externes et un audit pré-publication sur trois
  axes (aucun critique, aucun élevé ; un moyen corrigé : un geste en attente d'un coffre disparaît avec
  sa feuille de déverrouillage).

## v3.0.0 — réécriture en Kotlin et audit de sécurité complet (2026-09-26)

Le portage a été audité avant publication selon une méthode de chercheurs et de panel adverse : cinq
chercheurs, chacun sur un composant et un angle, puis trois vérificateurs par candidat chargés de le
réfuter. **Aucun constat critique ni élevé. 3 moyens, 13 faibles — tous corrigés, chacun avec un
test et un contrôle négatif** (le défaut remis en place pour vérifier que le test le voit). Le
rapport complet est dans [`audits/securite-2026-09-26.md`](audits/securite-2026-09-26.md).

Les trois constats moyens :

- **V1** — refermer un coffre laissait la note déchiffrée à l'écran dans l'éditeur. L'éditeur
  l'efface désormais et redemande le secret.
- **K1** — un texte supprimé, ou déplacé dans un coffre, restait dans l'index plein texte. FTS5
  fonctionne désormais en mode `secure-delete`, SQLite avec `secure_delete = ON`, et les index
  existants sont purgés une fois.
- **K4** — avant Android 9, la clé d'un coffre à code ne peut pas être liée au déverrouillage du
  téléphone : la limite de cinq essais ne tient donc pas face à un téléphone saisi. Aucun nouveau
  coffre à code n'y est plus créé ; un coffre existant s'ouvre toujours, et le dit.

## Versions prises en charge

Seule la **dernière version publiée** reçoit des correctifs de sécurité : l'application n'a aucun
accès réseau et ne se met jamais à jour d'elle-même, un correctif ne peut donc arriver que par une
nouvelle version.

## Signaler une vulnérabilité

Si vous pensez avoir trouvé un problème de sécurité dans Notes Tech, merci de **ne pas ouvrir
d'issue GitHub publique**. Utilisez le signalement privé de GitHub — onglet *Security* du dépôt, puis
*Report a vulnerability* (https://github.com/gitubpatrice/notes_tech/security/advisories/new) — ou
écrivez à :

📧 **contact@files-tech.com**

Objet : `[SECURITY] Notes Tech — <résumé court>`

Indiquez :
- une description du problème et de son impact possible ;
- les étapes pour le reproduire (ou une preuve de concept) ;
- la version concernée (Réglages → À propos de Notes Tech) ;
- un moyen de vous recontacter.

Vous recevrez un accusé de réception sous **72 heures**. Un calendrier de divulgation coordonnée sera
convenu si le problème est confirmé.

## Périmètre

### Dans le périmètre
- Le code de l'application (`app/src/main/`), y compris le pont JNI
  `app/src/main/cpp/notes_stt_jni.cpp`
- La cryptographie : clé de la base, clés des coffres et du verrouillage, irréversibilité du mode
  panique
- La gestion des permissions (`RECORD_AUDIO`, biométrie)
- La gestion des fichiers : import du modèle, exports, traversée de chemin

### Hors périmètre
- Les problèmes du code tiers — y compris les sources de whisper.cpp incluses dans le dépôt — sauf si
  l'usage qu'en fait l'application crée le problème (merci de le signaler aussi à l'amont).
- Les problèmes qui exigent un appareil rooté ou un logiciel malveillant déjà installé avec des
  privilèges élevés.
- L'ingénierie sociale contre l'utilisateur.
- Le déni de service par des notes ou des fichiers volontairement démesurés.

## Modèle de menace

Notes Tech s'adresse à qui veut des notes **strictement locales** avec de solides garanties
cryptographiques. Trois classes d'adversaires sont prises en compte.

### 1. Perte ou vol du téléphone
- **Confidentialité au repos** : SQLCipher (AES-256) pour la base, AES-256-GCM pour les notes d'un
  coffre. La clé de la base est scellée par le Keystore Android (matériel sur les appareils récents).
- Un coffre ajoute un second facteur (phrase secrète ou code) au verrouillage du téléphone ; le
  verrouillage de l'application en ajoute un devant toute l'application.

### 2. Contrainte (fouille, « donnez-moi votre téléphone », contrôle à une frontière)
- **Mode panique** : un effacement confirmé qui exécute une séquence ordonnée et déterministe
  (ci-dessous).
- **Effacement automatique du code** : 5 échecs sur un coffre à code suppriment la clé de ce coffre,
  de façon atomique, et l'opération reprend au lancement suivant si elle est interrompue.
- **Aucun facteur biométrique sur les clés des coffres** (`setUserAuthenticationRequired(false)`) : le
  code est le seul facteur — on peut forcer un doigt sur un capteur. La biométrie n'existe que pour
  le **verrouillage de l'application**, et elle est désactivée par défaut.

### 3. Logiciel malveillant dans une autre application du téléphone
- Aucune permission `INTERNET` : une dépendance compromise n'a aucune voie réseau standard pour
  envoyer les notes.
- Aucun service au premier plan, aucune notification, aucun récepteur au démarrage : surface
  d'attaque minimale.
- `FLAG_SECURE` (activé par défaut) bloque les captures d'écran et l'aperçu des applications récentes.
- `allowBackup=false` et `dataExtractionRules` bloquent la sauvegarde Android et les copies lors d'un
  transfert d'appareil.
- Dans une note de coffre, la copie passe par une entrée du presse-papiers marquée sensible, effacée
  au bout de 60 secondes, et le clavier est prié de ne rien apprendre
  (`IME_FLAG_NO_PERSONALIZED_LEARNING`).

## Briques cryptographiques

- **Argon2id** (RFC 9106, Bouncy Castle) : `m = 64 Mio, t = 3, p = 1`, sortie de 32 octets pour une
  phrase secrète ; `m = 32 Mio, t = 2` pour le code d'un coffre et celui du verrouillage, dont les
  clés Keystore et les limites d'essais sont la défense principale.
- **AES-256-GCM** pour le contenu des notes avec **AAD = identifiant de la note**, et pour
  l'enveloppe de la clé de coffre avec **AAD = identifiant du dossier** : un bloc chiffré ne peut pas
  être rejoué dans une autre note ou un autre dossier.
- **Vérificateur à temps constant** pour détecter un mauvais secret sans tenter de déchiffrer les
  notes.
- **Clé de la base (KEK)** : 32 octets aléatoires, scellés par une clé AES-256-GCM de
  l'`AndroidKeyStore`. SQLCipher 4 (AES-256, HMAC-SHA512).
- **Clés des coffres à code** : une clé `AndroidKeyStore` par coffre, liée au déverrouillage du
  téléphone (`setUnlockedDeviceRequired`, Android 9 et plus).
- **Verrouillage de l'application** : le code passe par Argon2id, puis par une clé HMAC-SHA256 gardée
  par le Keystore ; cinq essais libres, puis des délais qui doublent de 30 secondes à une heure. Le
  déverrouillage biométrique facultatif utilise sa propre clé Keystore, utilisable seulement par une
  biométrie forte (classe 3) dans un `CryptoObject`.

## Mode panique — ordonné, en plusieurs étapes

Réglages → Mode panique, confirmé en tapant le mot demandé (`EFFACER` en français, `WIPE` en anglais). La séquence est déterministe et au mieux : une
étape en échec n'arrête pas les suivantes, elle est consignée, et l'écran final signale un effacement
incomplet. Un journal écrit avant la première étape fait **reprendre au lancement suivant** une
séquence interrompue.

1. **Fenêtre protégée** — `FLAG_SECURE` forcé
2. **Dictée** — enregistrement interdit et celui en cours abandonné, avant tout le reste
3. **Presse-papiers** — vidé
4. **Coffres** — chaque coffre ouvert verrouillé, clés effacées de la mémoire
5. **Clés des coffres à code** — chaque clé Keystore `vault_pin_*` supprimée, orphelines comprises
6. **Clés du verrouillage** — sa clé de vérification du code et sa clé biométrique supprimées
7. **Clé de la base** — détruite : dès lors, la base n'est plus que du bruit
8. **Exports** — archives portant le texte intégral des notes effacées
9. **Enregistrements** — enregistrements de dictée effacés
10. **Base** — fermée, en-tête écrasé (16 Mio), fichier et annexes supprimés
11. **Modèle vocal** — le modèle importé supprimé
12. **Anciens modèles** — fichiers de modèles laissés par les versions ≤ 1.1.6
13. **Préférences** — effacées, sauf `secure_window_enabled`, `db_encrypted_v1` et le journal de la
    panique
14. **Cache** — aperçus, fichiers temporaires, restes de bibliothèques

## Limites acceptées

- **La clé de la base est utilisable téléphone verrouillé**, par du code exécuté sous l'identité de
  l'application. Elle n'est volontairement pas liée au déverrouillage : Android supprime une telle clé
  quand on retire le verrouillage d'écran, ce qui détruirait la base avec elle. Les coffres gardent
  leur propre secret.
- **Une copie de la clé de la base gardée par les versions 2.x** (`flutter_secure_storage`) est
  laissée en place : à partir d'Android 12, c'est elle qui récupère la base quand Android a supprimé la
  clé créée par la passerelle 2.x. Seul le mode panique la retire.
- **Retirer le verrouillage d'écran du téléphone supprime les clés des coffres à code** (Android le
  fait pour les clés liées au déverrouillage) : leurs notes deviennent illisibles. Le choix du mode
  prévient avant la création d'un coffre à code ; un coffre à phrase secrète ne dépend pas du
  verrouillage d'écran.
- **Un coffre à code créé avant Android 9** (par une version 2.x) ne tient pas sa limite de cinq
  essais face à un téléphone saisi. L'application le dit sur ce coffre.
- Une copie de la mémoire d'un téléphone rooté et déverrouillé, pendant l'usage, peut révéler du
  texte en clair.
- Un attaquant déterminé disposant d'exploits noyau sur mesure est hors périmètre.
- `FLAG_SECURE` est activé par défaut mais peut être désactivé dans les Réglages.

## Divulgation responsable

Par défaut, nous suivons une fenêtre de divulgation de 90 jours :
1. **Jour 0** : réception de votre signalement.
2. **Jours 0 à 7** : premier tri, gravité attribuée.
3. **Jours 7 à 60** : correctif développé, testé, audité.
4. **Jours 60 à 90** : publication de la version corrigée, CVE publique le cas échéant.
5. **Après 90 jours** : vous êtes libre de publier votre analyse.

Les problèmes critiques (extraction de clé, exfiltration complète des données) peuvent être corrigés
plus vite.

## Contrôles avant une publication

- Tests unitaires (JVM) et tests instrumentés sur de vrais téléphones (Android 10 et 16)
- Android lint, detekt, ktlint
- [`tools/check-manifest-permissions.py`](tools/check-manifest-permissions.py) sur le manifeste
  **fusionné** de la release : aucune permission réseau ne doit y apparaître
- Audit de sécurité avec panel adverse pour les changements importants, et relectures externes

## Décisions de conception

- **Écrasement de l'en-tête de la base limité à 16 Mio** : détruire la clé Keystore juste avant rend
  déjà toute la base illisible. Écraser le fichier entier n'apporte rien sur une mémoire flash à
  répartition d'usure, où les blocs physiques ne correspondent plus aux blocs logiques.
- **Aucune authentification de l'utilisateur sur les clés des coffres à code** : le code de
  l'application est le seul facteur du coffre ; exiger une biométrie exposerait l'utilisateur à une
  empreinte forcée, et une clé liée à la biométrie survit à un redémarrage.
- **AAD = identifiant du dossier / de la note** : aucune confusion possible entre contextes
  cryptographiques distincts.
- **Aucune liaison au déverrouillage sur la clé de la base** — voir *Limites acceptées*.

---

**Code source** : https://github.com/gitubpatrice/notes_tech
**Licence** : Apache License 2.0
