# Notes Tech 3.8.0 — polonais, empreinte sous Android 9, sauvegarde vers Nextcloud, nouvelle icône

> Décidée par Patrice le 2026-12-22 (« ok fais tout pour la 3.8.0 »), sur ce contenu proposé le même jour :
> le plantage de l'empreinte sous Android 7-8, l'essai de la sauvegarde vers un dossier Nextcloud (corriger
> seulement si le défaut est réel), le polonais (huitième langue, décidé le 2026-12-12 pour SMS, Agenda et
> Notes) et les mises à jour Dependabot #99 à #103. La nouvelle icône (#104 à #106) était déjà sur `main`.
>
> **Tag : sur accord explicite de Patrice seulement.**
>
> Origine de l'essai Nextcloud : un utilisateur de Disroot demandait une synchronisation WebDAV chiffrée
> dans Agenda et Notes. Réponse retenue : pas de permission Internet, donc pas de WebDAV intégré ; la
> sauvegarde chiffrée se dépose dans un dossier de l'appli Nextcloud ou de DAVx5. Agenda 1.6.0 l'a
> rendue automatique ; pour Notes, la sauvegarde reste faite à la main, et rien d'autre n'a été promis.

## Contenu

| Pièce | PR | État |
|---|---|---|
| Nouvelle icône : carnet blanc sur le damier Files Tech, et dans la barre du haut | #104, #105, #106 | fusionnées le 2026-12-17 à 12-19 |
| Empreinte sous Android 9 : le dialogue d'androidx.biometric refusait le thème | #107 | fusionnée, vérifiée sur Android 8 |
| Polonais, huitième langue | #108 | fusionnée, vérifiée sur l'émulateur |
| Recherche : un `l` trouve un `ł` | #108 | fusionnée, vérifiée sur l'émulateur |
| Nom de sauvegarde horodaté (Nextcloud écrasait) | #109 | fusionnée, vérifiée sur Nextcloud |
| Ne jamais supprimer un document déjà rempli et pas ouvert | #111 | constat de l'audit 3 axes |
| Dépendances : Gradle 9.9.4, SQLCipher 4.22.0, KSP 2.3.16, Hilt 2.61, ktlint-gradle 15.0.1, mockk 1.14.13 | #110 (réunit #99 à #103) | fusionnée |

## Empreinte sous Android 7 et 8 (#107)

- **Le défaut (3.7.0)** : avant Android 9, Android n'a pas de dialogue d'empreinte ; androidx.biometric 1.4.0
  montre le sien, un `AlertDialog` d'AppCompat, qui exige un thème AppCompat. `Theme.NotesTech` hérite de
  `android:Theme.Material.NoActionBar` : activer « Déverrouiller par biométrie » levait
  `IllegalStateException: You need to use a Theme.AppCompat theme` et fermait l'appli. Personne n'était
  bloqué : l'option ne s'activait pas, le code PIN marchait.
- **Le correctif**, celui d'Agenda 1.6.0 : `alertDialogTheme` = `Theme.AppCompat.DayNight.Dialog.Alert` dans
  `Theme.NotesTech`, AppCompat 1.7.0 déclarée (biometric l'apportait déjà, à cette version).
- **Lint** (`AppCompatCustomView`) a ensuite demandé que `ChampNatifDuCorps` devienne un `AppCompatEditText`.
  Refusé, avec la raison écrite à côté : cette classe confie le collage et le glisser-déposer à un récepteur
  de contenu, réécrit le texte par EmojiCompat et teinte, du code à elle autour des fermetures du champ qui
  tient le clair d'une note de coffre. Le champ reste celui de la 3.7.0.
- **Essai sur Android 8** (émulateur `pdf-proto-api26`, doigt 1 enregistré) : la 3.7.0 publiée se ferme ; la
  branche montre le dialogue, refuse un autre doigt, active l'option avec le bon, déverrouille au lancement
  suivant par l'empreinte et par « Utiliser le PIN ».
- **Limite connue, assumée** (audit 3 axes, M2) : le dialogue suit le mode nuit du système, pas le thème
  choisi dans l'appli. Android 7 et 8 n'ont pas de mode sombre système : le dialogue y est clair, même si
  l'appli est réglée en sombre. Purement visuel ; Agenda a le même comportement.

## Polonais (#108)

- 632 chaînes et 44 pluriels à quatre formes (`one` / `few` / `many` / `other`), pages légales `raw-pl`
  (la version française fait foi), fiche `pl-PL`, `localeFilters`, `LocalePreference.POLISH`.
- **Dates** : les cartes en `d MMM yyyy · HH:mm` (« 5 wrz 2026 ») ; le titre de mois des Archives en
  `LLLL yyyy`, le nominatif (« Grudzień 2026 ») — `MMMM` donnerait le génitif « Grudnia 2026 ». Sous
  Android 7 (API 24-25), `java.time` vient de la bibliothèque de désucrage : vérifié dans
  `desugar_jdk_libs` 2.1.5 (`DesugarDateTimeTextProviderHelper.computeStandaloneMonthName`), le mois
  autonome y est calculé par le `SimpleDateFormat("LLLL")` d'Android, qui rend bien la forme autonome.
- **Traduction assistée par machine, pas relue par un natif** : dit dans le README et dans la fiche.
- Audit i18n du 2026-12-22 : parité exacte (634 chaînes + 44 pluriels), placeholders identiques, pages
  légales fidèles au français. Corrigés : libellé du réglage dans le changelog (« Odblokowuj biometrią »),
  trois termes des pages légales alignés sur l'interface ; le test de parité exige désormais `few` et
  `many` pour le polonais (`LanguesDeLApplicationTest`).

## Recherche : `l` et `ł` (#108)

- **Le défaut** : le tokenizer de l'index (`unicode61 remove_diacritics 2`) replie ó, ź, ę, ż, pas ł (une
  lettre à part pour Unicode). « lodz » ne trouvait pas « Łódź », « zolw » pas « żółw ». Changer le
  tokenizer imposerait de reconstruire l'index de chaque utilisateur (`UnmanagedSchema`) : exclu.
- **Le correctif** (`FtsMatchExpression`) : un mot fait de lettres et de chiffres qui contient 1 à 4 `l`/`ł`
  est cherché sous toutes ses écritures, la tapée d'abord : `("lodz"* OR "łodz"*)`. Au-delà de quatre, tel
  quel (16 écritures au plus). Une saisie sans ces lettres rend l'expression de la 3.7.0.
- ⚠️ **FTS5 ne lit l'espace comme un ET qu'entre deux phrases** : `"a" ("b" OR "c")` est une erreur de
  syntaxe. La première version l'a montré à l'écran (« An error occurred » sur « Wycieczka Lodzi ») ; une
  saisie qui contient un groupe joint désormais ses mots par `AND`.
- « Rechercher dans la note » replie `ł` en `l` (`RechercheDansLeTexte`), comme Agenda.
- **Limite connue** : un mot collé à une ponctuation (« Łódź, ») n'est pas élargi, comme il n'est pas
  préfixé ; c'est la règle de la 3.7.0 pour « l'été ».

## Sauvegarde vers un dossier Nextcloud (#109, #111)

- **Essai** (émulateur Android 14, appli Nextcloud, serveur Nextcloud d'essai dans WSL) : la sauvegarde
  arrive sur le serveur (« Backup saved: 3 notes »), même taille qu'une sauvegarde locale, et se restaure
  depuis le fichier du serveur avec son code.
- **Défaut trouvé** : le fournisseur de documents de Nextcloud rend, pour un nom qui existe, le **même**
  document (`createDocument … name=notes-tech-2026-12-22.ntbackup`, deux fois le même chemin dans le
  journal), là où le stockage local crée « (1) ». Une seconde sauvegarde du même jour écrasait la première
  sans rien demander ; et si elle échouait, `deposer` supprimait le document — la sauvegarde précédente avec.
- **#109** : nom proposé `notes-tech-<uuuu-MM-dd-HHmmss>.ntbackup` (`SauvegardeChiffree.nomPropose`),
  chiffres latins quelle que soit la langue. Essai : deux sauvegardes le même jour donnent deux fichiers
  sur le serveur, la première garde sa date.
- **Constat de l'audit 3 axes (M1)**, corrigé par #111 : l'utilisateur peut choisir lui-même le fichier d'une
  sauvegarde précédente pour la remplacer (une habitude : un seul fichier tenu à jour). Si le processus
  mourait pendant que le sélecteur était ouvert, `oublier` supprimait ce fichier sans rien y avoir écrit ;
  si le document ne s'ouvrait pas, `deposer` aussi. Désormais un document n'est supprimé que s'il était
  vide (taille lue chez le fournisseur) ou s'il a été ouvert en écriture — ce qu'il contenait est alors
  déjà perdu, et l'écran le dit. Un fournisseur qui ne donne pas la taille garde son document.

## Dépendances (#110)

- Gradle 9.9.3 → 9.9.4 : `distributionSha256Sum` `b2e94884…f9b`, le même dans le `gradle-transparency-log`
  de F-Droid (`checksums.json`, lu le 2026-12-22) : F-Droid peut construire le tag.
- SQLCipher 4.20.0 → **4.22.0** (pas la 4.21.0 de #103 : la dernière, celle qu'Agenda 1.6.0 publie). SQLite
  3.55.0 ; les autres changements de 4.21 et 4.22 portent sur `rekey`, `cipher_migrate`, `sqlcipher_export`
  et les en-têtes en clair, que Notes n'utilise pas.
- KSP 2.3.16, Hilt 2.61, ktlint-gradle 15.0.1, mockk 1.14.13.
- Dependabot ferme #99 à #103 de lui-même une fois #110 fusionnée.

## Tests

- JVM : `FtsMatchExpressionTest` (deux écritures, ordre, préfixe au dernier mot seulement, `AND` devant un
  groupe, rien pour « l'été », au-delà de quatre `l`), `RechercheDansLeTexteTest` (`ł` replié),
  `NomDeSauvegardeTest` (nom, deux noms d'un jour dans l'ordre, chiffres latins), `DocumentDejaRempliTest`
  (document vide ou rempli, taille inconnue ou refusée, échec avant et après l'ouverture, relecture),
  `FormatDesDatesTest` et `LignesDeLArchiveTest` (polonais), `LanguesDeLApplicationTest` (`few` et `many`).
- Instrumentés : `FingerprintDialogThemeTest` (le dialogue de la bibliothèque se construit sous le thème),
  `LegacyDatabaseOpeningTest.un_l_trouve_un_l_barre_et_l_inverse` (neuf recherches d'un et deux mots contre
  le vrai FTS5, et une qui ne doit rien trouver), `LanguesDansLApkTest` (`pl` dans l'APK). CI API 29 : 657
  cas sur #107 et sur #108, 645 réussis, 11 ignorés, 1 échec admis par le juge.

## Textes et surfaces publiques

Version 3.8.0 (511) : changelog fastlane 5111-5113 dans les huit langues (388 à 460 caractères ; relu par
`android-i18n-strings-cleaner`), README (EN, FR), section 3.8.0 de `SECURITY.md` et `SECURITY.fr.md`. Les
fiches des sept autres langues disent « huit langues » depuis #108. Aucune permission ni usage réseau ne
change : la politique de confidentialité n'a pas à changer, sauf sa version polonaise, nouvelle. Reste, à la
publication : la page du site (FR / EN / DE, qui dit sans doute encore « sept langues ») et son flux.
