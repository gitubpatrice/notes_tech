# Politique de confidentialité — Notes Tech

_Dernière mise à jour : 11 décembre 2026_

## En une phrase

Notes Tech ne collecte, ne transmet et ne stocke aucune donnée sur des serveurs distants. Tout reste sur votre téléphone, et la base de données est chiffrée at-rest.

## Détail

### Données traitées

- **Vos notes Markdown** : générées et conservées exclusivement sur votre téléphone, dans une base SQLite chiffrée par **SQLCipher** avec une clé unique générée localement (KEK 32 octets) stockée dans le **Android Keystore**.
- **Coffres par dossier** : chaque coffre que vous activez utilise une **passphrase** ou un **PIN** distinct, dérivé via **Argon2id RFC 9106** (m=64MB, t=3 pour passphrase ; allégé pour PIN, compensé par le scellage Keystore device-bound). Le contenu des notes verrouillées est chiffré **AES-256-GCM** avec AAD lié à `note_id`. Avant Android 9, Android ne sait pas lier ce scellage au déverrouillage du téléphone : l'application n'y propose alors qu'une passphrase pour un nouveau coffre, et un coffre PIN créé auparavant ne résiste plus, sur un téléphone saisi, à une recherche de son code.
- **Étiquettes et couleur d'une note de coffre** : l'application ne permet pas d'ajouter d'étiquettes à une note de coffre ; celles qu'une note portait avant d'entrer dans un coffre, et sa couleur, restent dans la base chiffrée par SQLCipher, mais **hors du chiffrement propre au coffre** — seuls le titre et le contenu en relèvent. Dans les listes, une note de coffre n'affiche jamais ses étiquettes, et sa couleur seulement lorsque ce coffre est ouvert.
- **Verrouillage de l'application (facultatif)** : le PIN lui-même n'est jamais conservé. Ce qui l'est, c'est une valeur dérivée par **Argon2id** et liée par **HMAC-SHA256** à une clé du **Keystore Android** qui ne quitte jamais le téléphone : elle ne peut donc être vérifiée nulle part ailleurs. Après cinq PIN erronés, chaque nouvel essai attend plus longtemps (30 secondes, doublées jusqu'à une heure) ; un essai raté n'efface jamais rien. Le **déverrouillage par empreinte ou par visage** est entièrement géré par Android : Notes Tech ne reçoit aucune donnée biométrique, seulement la confirmation qu'une clé du Keystore a été autorisée à servir, et seule la biométrie forte (classe 3) est acceptée.
- **Backlinks `[[Titre]]`** : index inversé local, jamais transmis.
- **Sauvegarde chiffrée (facultative)** : un fichier `.ntbackup` que vous créez vous-même, à l'endroit que vous choisissez par le sélecteur de documents Android. Il contient vos dossiers et vos notes, corbeille comprise, chiffrés en **AES-256-GCM** sous une clé dérivée par **Argon2id** (m=64MB, t=3) d'un code tiré par l'application et que vous notez, ou d'une passphrase de votre choix — Notes Tech ne garde ni l'un ni l'autre. Il est d'abord écrit, déjà chiffré, dans le stockage privé de l'application, puis copié à l'endroit choisi et effacé du stockage de l'application. Les notes d'un coffre à passphrase restent scellées par sa passphrase dans le fichier. Un coffre à PIN ne voyage qu'ouvert, avec sa clé : dans le fichier, seul le secret de la sauvegarde le protège ; fermé, il est laissé de côté. La restauration ajoute ce qui manque et n'écrase rien.
- **Notes importées et partagées** : les fichiers Markdown ou texte — ou une archive ZIP de ces fichiers — que vous choisissez dans le sélecteur de documents d'Android, et les textes ou fichiers que vous partagez vers Notes Tech depuis une autre appli, deviennent des notes ordinaires dans vos dossiers, jamais dans un coffre. Ils sont lus une fois, sur le téléphone ; les originaux ne sont pas modifiés et rien n'est gardé à côté des notes créées. 500 000 caractères au plus par note.
- **Notes scellées (facultatives)** : une note que vous choisissez de partager scellée est chiffrée dans un fichier `.ntnote` — **AES-256-GCM** sous une clé dérivée par **Argon2id** (m=64MB, t=3) d'un code que l'application tire, affiche une seule fois et ne conserve nulle part. Le fichier est écrit dans le stockage privé de l'application, puis confié à l'application que vous choisissez pour l'envoyer ; vous transmettez le code par un autre moyen. Son nom ne dit rien de la note. Une note scellée que vous recevez est lue une fois depuis le fichier que vous ouvrez avec Notes Tech, et ne devient une note — de la Boîte de réception, jamais d'un coffre — qu'une fois son code tapé.
- **Dépôt rapide** : depuis une tuile des réglages rapides, un raccourci de l'icône ou le widget de l'écran d'accueil, il écrit une note dans la Boîte de réception sans déverrouiller l'application ; il ne lit et n'affiche rien de ce qu'elle contient.
- **Widget de l'écran d'accueil (facultatif)** : trois boutons — nouvelle note, dicter, dépôt rapide —, les mêmes que les raccourcis de l'icône. Il n'affiche rien de vos notes : il est dessiné par l'écran d'accueil, hors de l'application, de son verrouillage et du mode panique.
- **Notes à durée de vie (facultatives)** : effacées définitivement une fois leur délai passé — à la prochaine ouverture de l'application ou au retour sur la liste —, ou à la fermeture après leur lecture si vous avez choisi « Après lecture ». Elles n'entrent ni dans la sauvegarde chiffrée ni dans l'export.
- **Versions précédentes d'une note** : chaque fois que vous finissez d'écrire dans une note, le texte qu'elle avait avant est gardé à côté d'elle — ses 20 dernières versions, dans la même base chiffrée ; celles d'une note de coffre sont chiffrées par son coffre, comme la note elle-même. Elles n'entrent ni dans la sauvegarde chiffrée ni dans l'export, et une note à durée de vie n'en garde aucune.
- **Impression et PDF** : « Imprimer ou enregistrer en PDF » confie le texte de la note au système d'impression d'Android, puis au service et à l'imprimante que vous choisissez — une imprimante en réseau le reçoit de ce service, pas de Notes Tech, qui n'a toujours aucune permission Internet —, ou à un fichier PDF **en clair**, là où vous l'enregistrez. L'aperçu d'impression est un écran d'Android : il n'est pas protégé des captures d'écran comme l'application peut l'être. Android montre le nom du travail (file d'impression, notification) : celui de l'export, tiré du titre ; pour une note de coffre, un nom qui ne dit rien de son titre. Une note à durée de vie ne s'imprime pas.
- **Clavier** : l'application demande au clavier de ne rien apprendre de ce que vous tapez (réglage activé par défaut). C'est une demande, qu'un clavier peut ignorer ; ce qu'un clavier garde de lui-même échappe à toute application.
- **Modèle de dictée vocale (Whisper `.bin`)** : vous vous le procurez vous-même — l'application affiche le nom du fichier et sa source — puis vous l'importez par le sélecteur de documents Android. Notes Tech n'a pas la permission Internet et **n'expose aucun moyen de télécharger quoi que ce soit**. Son empreinte SHA-256 est vérifiée à l'import et avant chaque chargement.
- **Audio capturé pendant la dictée** : écrit dans un fichier temporaire du stockage privé de l'application — le moteur de transcription lit un fichier, il ne peut pas en être autrement — puis **effacé dès la transcription obtenue**. Il l'est également au démarrage de l'application et par le mode panique, de sorte qu'un arrêt brutal ne laisse rien derrière lui.
- **Préférences (thème, tri, dictée activée, auto-lock coffre, options du verrouillage)** : stockées en clair dans les préférences locales (pas de donnée sensible).

### Données NON traitées

- **Aucune télémétrie**, aucune analytics, aucun crash reporter tiers.
- **Aucune publicité**, aucun tracker.
- **Aucun compte utilisateur**, aucune connexion à un service en ligne.

### Permissions Android demandées

Notes Tech ne demande **AUCUNE permission `INTERNET`**. L'application est techniquement incapable de communiquer avec un serveur distant. Cette absence est vérifiable dans l'`AndroidManifest.xml` du dépôt source (`tools:node="remove"` sur INTERNET et ACCESS_NETWORK_STATE).

Les permissions actives sont strictement utilitaires :
- `RECORD_AUDIO` (dictée : l'audio est écrit dans un fichier temporaire privé, puis effacé dès la transcription obtenue).
- `USE_BIOMETRIC` et `USE_FINGERPRINT` (déverrouillage facultatif de l'application par empreinte ou par visage ; déclarées par la bibliothèque biométrique AndroidX — `USE_FINGERPRINT` est le nom que porte la même permission sur Android 8 et antérieur).

Ce sont les **seules** permissions demandées. Le choix d'un fichier — le modèle de dictée, des notes à importer, une sauvegarde — passe par le sélecteur de documents Android, qui n'en exige aucune.

### Mode panique

Le menu **Réglages → Mode panique** efface en bloc :
- la base SQLite chiffrée (toutes les notes),
- la KEK SQLCipher (irrécupérable),
- les clés Keystore associées aux coffres PIN,
- les clés Keystore du verrouillage de l'application (vérification du PIN et déverrouillage biométrique),
- les coffres par dossier (passphrases et PIN),
- le presse-papiers, où une note copiée attend en clair — mais pas l'historique qu'un clavier peut en garder, hors de portée de toute application,
- les archives d'export et les enregistrements de dictée, seuls fichiers en clair de l'application,
- le modèle Whisper installé dans le sandbox,
- les préférences (sauf `db_encrypted_v1` et `secure_window_enabled` conservées pour cohérence du redémarrage).

Le mode panique n'atteint pas une sauvegarde chiffrée enregistrée hors de l'application, où que vous l'ayez mise : supprimez-la vous-même. Il n'atteint pas non plus un PDF que vous avez enregistré, ni un travail d'impression déjà confié à Android.

L'effacement **n'est pas atomique**, et l'ordre des étapes est conçu pour cela : la clé de chiffrement est détruite **avant** les effacements longs, puis viennent les fichiers en clair, puis le reste. Un arrêt brutal à n'importe quel instant laisse donc l'état le plus sûr atteignable à cet instant — au pire une base réduite à du bruit. L'écran de fin indique ce qui a échoué, et **s'il peut subsister quelque chose de lisible**.

### Vos droits

Vos données restent sur votre téléphone, sous votre seul contrôle, et l'éditeur n'a aucun moyen d'y accéder : il ne traite donc aucune donnée personnelle vous concernant. C'est le cas que la CNIL décrit comme un « simple logiciel mis à disposition de l'utilisateur », auquel le RGPD ne s'applique pas (recommandation sur les applications mobiles, § 3.3). Vous gardez la main sur vos données et pouvez à tout moment :
- exporter vos notes au format Markdown ou ZIP (`Réglages → Exporter toutes mes notes`),
- en faire une sauvegarde chiffrée et la restaurer (`Réglages → Sauvegarde chiffrée`),
- supprimer une note définitivement, depuis la corbeille ou par un appui long dans la liste des notes,
- supprimer toutes les données via le mode panique,
- désinstaller l'application — Android supprimera automatiquement toutes les données privées.

### Sous-traitants

**Aucun.** Notes Tech n'utilise aucun service tiers à l'exécution.

### Modèle de dictée vocale

- **Whisper** (modèles `.bin` `ggerganov/whisper.cpp`) : licence MIT.

Le fichier que vous chargez reste sur votre téléphone. Notes Tech ne fait que l'exécuter localement, au moyen du moteur `whisper.cpp` **inclus dans l'application** — sa licence MIT est reproduite dans les conditions d'utilisation.

### Langue

Cette politique a été rédigée en français ; les versions dans d'autres langues en sont des traductions. En cas de différence, **la version française fait foi**.

### Contact

Pour toute question : **contact@files-tech.com**

L'éditeur ne reçoit aucune donnée de l'application. Seul un e-mail que vous choisissez de lui écrire lui parvient : il sert uniquement à vous répondre, il est gardé le temps de l'échange, puis effacé. Vous pouvez en demander l'accès ou l'effacement à la même adresse, et saisir la CNIL (www.cnil.fr) si vous estimez que vos droits ne sont pas respectés.

---

Notes Tech est édité par **Patrice Haltaya**. Code source publié sous licence **Apache 2.0**.
