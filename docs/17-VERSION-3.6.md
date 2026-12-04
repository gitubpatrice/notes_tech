# Notes Tech 3.6.0 — portugais du Brésil, néerlandais, dépendances

> Décidée par Patrice le 2026-11-30 : « il faudrait ajouter le portugais aussi et le néerlandais comme sur
> agenda tech et sms-tech », « pas possible d'ajouter les langues les dépendances pour une 3.6.0 ??? »,
> « ok fais comme ça pour le 4 décembre », « ok traduis tout ». Publication prévue le **vendredi
> 2026-12-04**. La 3.5.1 annoncée le 11-27 n'existe plus : ses dépendances sont ici.

## Contenu

| Pièce | Origine | État |
|---|---|---|
| **D-052** Portugais du Brésil (`pt-BR`) et néerlandais (`nl`) : interface, pages légales, fiche F-Droid | Patrice, 2026-11-30 | décidé |
| Dépendances : wrapper Gradle 9.9.2, KSP 2.3.14, AGP 9.5.2 | PR #80 (`1e8beca`, reprend #75-#77) | fusionné |
| Dépendances du jour J : wrapper Gradle 9.9.3 (somme = transparency log F-Droid), AGP 9.5.3, JUnit 5.14.5 | Dependabot #84-#86, proposées et retenues par Patrice le 2026-12-04 (règle « Dependabot avant le tag ») | regroupées en PR |
| Compose BOM 2026.11.01 | PR #74 | **écarté** : exige compileSdk 37.1, à monter avec une build F-Droid prouvée en 37.1 (note dans `gradle/libs.versions.toml`) ; #74 fermée |

## D-052 — Deux langues de plus, puis s'arrêter à sept

Les trois applis publiées sur F-Droid auront les mêmes sept langues (EN, FR, DE, IT, ES, NL, pt-BR) :
Agenda les a (pt-BR le 11-15 par un traducteur natif, TraduxBR ; nl le 11-28), SMS les prévoit dans sa
version après la 1.32.0.

- **Portugais du Brésil : la traduction de TraduxBR** (traducteur natif, déjà auteur de celui d'Agenda).
  Il a ouvert de lui-même la **PR #81** le 2026-11-28 (interface et fiche F-Droid, 611 clés, complète),
  pendant que la traduction assistée se faisait. Patrice, 11-30 : « ok oui pars là dessus » — sa
  traduction remplace la mienne. Ses 13 commits sont fusionnés tels quels dans `feat/3.6.0` (`fe81abb`,
  la PR sera marquée fusionnée avec la 3.6.0), puis complétés par un commit à part, comme Agenda
  (`d41a869`) : la forme `many` des 44 pluriels (« %1$d de notas », comme l'espagnol ; identique à
  `other` quand aucun nom ne suit le nombre), les noms des langues remis dans leur propre langue
  (« Deutsch », pas « Alemão » : convention du sélecteur, identique dans les sept fichiers), les deux
  nouvelles langues, la fiche passée à sept langues. Ses **pages légales** n'existaient pas : celles de la
  traduction assistée restent, dites non relues.
- **Néerlandais : traduction assistée, dite telle quelle** : « non relue par un locuteur natif » dans sa
  fiche, le journal de la version et le README, avec un appel aux corrections. Comme le néerlandais
  d'Agenda (`effce05`).
- **Pages légales traduites aussi**, contrairement à Agenda qui les laisse en anglais : Notes les promet
  « dans toutes les langues » (fiche F-Droid) et `LanguesDeLApplicationTest` les exige. Elles disent,
  comme les autres, que **la version française fait foi** (`PagesLegalesTest` vérifie le plan des titres
  contre la française).
- **`pt-BR` est une étiquette BCP 47** : c'est la valeur enregistrée du réglage et la langue des
  ressources ; Android nomme ses dossiers `values-pt-rBR`, `raw-pt-rBR`, et AGP son `localeFilters`
  `pt-rBR`. Les tests passent de l'une à l'autre (`dossier()` de `LanguesDeLApplicationTest`).
- **Dates et intertitres des Archives** : `cleDeLangue` (`NoteDateFormat.kt`) cherche l'étiquette
  complète, puis la langue seule, puis toute clé de la même langue : « nl-BE » → « nl », « pt-PT » →
  « pt-BR ». Comme Android (7.0 et plus), qui montre `values-pt-rBR` à un téléphone en portugais du
  Portugal faute de `values-pt` : écrans portugais, donc dates portugaises. Une première version envoyait
  pt-PT vers l'anglais — dates anglaises sous des écrans portugais —, relevé par l'audit i18n et corrigé
  avant la PR (tests `pt-PT` et `pt` ; à confirmer sur émulateur en pt-PT).
- **Corrections après l'audit i18n** (2026-11-30) : `drawer_archive` « Arquivar » (un verbe) devient
  « Arquivo », le nom de l'écran ; « Notas com prazo de validade são excluídas » (lu « supprimées » dans
  une appli où Excluir = supprimer) devient « não são incluídas » ; les pages légales pt-BR et la fiche
  prennent le vocabulaire des écrans de TraduxBR (Modo de emergência, Envio rápido, Nota lacrada,
  frase-senha, Prazo de validade) — la politique citait « Configurações → Modo pânico », un chemin qui
  n'existait pas ; l'en-tête du fichier pt-BR, recopié de l'anglais (« fichier généré »), est réécrit.
- **Pluriels** (CLDR) : pt-BR `one`, `many`, `other` (comme le français) ; nl `one`, `other`.
- **Dictée** : rien à changer. La transcription ne force aucune langue (`DictationViewModel.kt:189`), le
  modèle Whisper multilingue détecte le portugais et le néerlandais.
- **Noms des langues** : chacune dans sa langue, à l'identique dans les sept fichiers
  (`settings_language_pt_br` « Português (Brasil) », `settings_language_nl` « Nederlands », et leurs
  annonces TalkBack `settings_language_changed_*`).

## Textes et surfaces publiques

- `values-pt-rBR/strings.xml`, `values-nl/strings.xml` ; `raw-pt-rBR/`, `raw-nl/` (`privacy.md`,
  `terms.md`).
- Fiche `fastlane/metadata/android/pt-BR/` et `nl-NL/` (title, short, full_description, journaux
  5091-5093) ; dans les cinq autres langues : « cinq langues » devient « sept langues », journaux
  5091-5093.
- README (EN, FR) : version, langues de l'interface, « Nouveautés de la 3.6.0 » — et « de la 3.5.0 », qui
  manquait (ses nouveautés n'étaient que dans la liste des fonctions).
- Version 3.6.0, base **509** (5090-5093).
- Site files-tech (après la release) : la carte « Cinq langues » de la page Notes Tech (FR/EN/DE), la
  méta-description si elle compte les langues, l'entrée `apps.php`, les trois résumés 5091.

## Publication (vendredi 2026-12-04)

- F-Droid doit SERVIR la 3.5.0 (5081-5083), sinon demander à Patrice.
- PR Dependabot ouvertes : les proposer pour cette release (mémoire `dependabot-avant-le-tag`).
- CI de `main` verte ; build `assembleRelease -Pnotestech.replaceInstalledApp=true` ; signature
  `signer_notes_tech.py 3.6.0 <sortie> <universel 3.5.0 retéléchargé>` ; mise à jour 3.5.0 → 3.6.0
  essayée sur émulateur, l'appli passée en pt-BR puis en nl ; PUIS tag léger `v3.6.0` ; release (EN puis
  FR) ; site ; vérification post-release.

## État

- [x] Code : `LocalePreference` (+ `PORTUGUESE_BRAZIL`, `DUTCH`), Réglages, `cleDeLangue`, motifs de date
  et de mois, `localeFilters`, tests (`LanguesDeLApplicationTest`, `FormatDesDatesTest`,
  `LignesDeLArchiveTest`, `LanguesDansLApkTest`)
- [x] Fiches F-Droid des cinq langues existantes, journaux 5091-5093 × 5, README, version 3.6.0 (509)
- [x] Traductions : pt-BR de TraduxBR (PR #81) complété ; nl et pages légales pt-BR assistés (chaînes,
  pages légales, fiches, journaux 5091-5093 × 7)
- [x] Contrôles : tests JVM, lint, detekt, ktlint ; audit i18n (défauts corrigés, `da6b7d6`) ; audit 3 axes
  (rien de Critical/High/Medium) ; essai sur émulateur dans les deux langues
- [x] PR #82, CI verte, fusionnée (`13b49ed`) ; dépendances du jour J, PR #87 (`17230d4`)
- [x] **Publiée le 2026-12-04** : tag léger `v3.6.0` sur `17230d4`, release « Latest », site PR #54
- [ ] F-Droid sert la 3.6.0 (5091-5093)
