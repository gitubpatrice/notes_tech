# Privacybeleid — Notes Tech

_Laatst bijgewerkt: 11 december 2026_

## In één zin

Notes Tech verzamelt, verstuurt en bewaart geen enkel gegeven op externe servers. Alles blijft op je telefoon, en de database wordt versleuteld opgeslagen.

## Details

### Verwerkte gegevens

- **Je Markdown-notities**: aangemaakt en uitsluitend bewaard op je telefoon, in een SQLite-database die door **SQLCipher** is versleuteld met een unieke, lokaal gegenereerde sleutel (KEK van 32 bytes) die in de **Android Keystore** is opgeslagen.
- **Kluizen per map**: elke kluis die je inschakelt, gebruikt een eigen **wachtwoordzin** of **pincode**, afgeleid via **Argon2id RFC 9106** (m=64MB, t=3 voor een wachtwoordzin; lichter voor een pincode, gecompenseerd door een verzegeling met de Keystore die aan het apparaat is gebonden). De inhoud van vergrendelde notities is versleuteld met **AES-256-GCM**, met AAD gebonden aan `note_id`. Vóór Android 9 kan Android deze verzegeling niet koppelen aan een ontgrendelde telefoon: de app biedt voor een nieuwe kluis dan alleen een wachtwoordzin aan, en een eerder gemaakte pincodekluis is op een in beslag genomen telefoon niet meer bestand tegen het uitproberen van de code.
- **Tags en kleur van een kluisnotitie**: de app laat je geen tags aan een kluisnotitie toevoegen; de tags die een notitie had voordat ze in een kluis kwam, en haar kleur, blijven in de database die door SQLCipher is versleuteld, maar **buiten de eigen versleuteling van de kluis** — alleen de titel en de inhoud vallen daaronder. In de lijsten toont een kluisnotitie nooit haar tags, en haar kleur alleen zolang die kluis open is.
- **Appvergrendeling (optioneel)**: de pincode zelf wordt nooit opgeslagen. Wat wordt bewaard, is een waarde die daaruit is afgeleid met **Argon2id** en via **HMAC-SHA256** is gebonden aan een sleutel van de **Android Keystore** die de telefoon nooit verlaat — zodat die nergens anders kan worden gecontroleerd. Na vijf verkeerde pincodes wacht elke nieuwe poging langer (30 seconden, steeds verdubbeld tot een uur); verkeerde pogingen wissen nooit iets. **Ontgrendelen met vingerafdruk of gezicht** wordt volledig door Android afgehandeld: Notes Tech ontvangt geen biometrische gegevens, alleen de bevestiging dat een Keystore-sleutel mocht werken, en alleen sterke biometrie (klasse 3) wordt geaccepteerd.
- **Backlinks `[[Titel]]`**: lokale omgekeerde index, nooit verstuurd.
- **Versleutelde back-up (optioneel)**: een `.ntbackup`-bestand dat je zelf maakt, op de plek die je kiest via de documentkiezer van Android. Het bevat je mappen en notities, prullenbak inbegrepen, versleuteld met **AES-256-GCM** onder een sleutel die met **Argon2id** (m=64MB, t=3) is afgeleid van een code die de app genereert en die jij opschrijft, of van een eigen wachtwoordzin — Notes Tech bewaart geen van beide. Het wordt eerst, al versleuteld, in de privéopslag van de app geschreven, daarna gekopieerd naar de plek die je hebt gekozen en uit de opslag van de app gewist. De notities van een kluis met wachtwoordzin blijven in het bestand verzegeld door die wachtwoordzin. Een pincodekluis gaat alleen mee als hij open is, samen met zijn sleutel: in het bestand beschermt alleen het geheim van de back-up hem; een gesloten pincodekluis wordt weggelaten. Terugzetten voegt toe wat ontbreekt en overschrijft niets.
- **Geïmporteerde en gedeelde notities**: Markdown- of tekstbestanden — of een ZIP daarvan — die je in de documentkiezer van Android kiest, en tekst of bestanden die je vanuit een andere app met Notes Tech deelt, worden gewone notities in je mappen, nooit in een kluis. Ze worden één keer gelezen, op de telefoon; de originelen blijven onaangeroerd en er wordt niets bewaard naast de gemaakte notities. Maximaal 500.000 tekens per notitie.
- **Verzegelde notities (optioneel)**: een notitie die je verzegeld deelt, wordt versleuteld in een `.ntnote`-bestand — **AES-256-GCM** onder een sleutel die met **Argon2id** (m=64MB, t=3) is afgeleid van een code die de app genereert, één keer toont en nergens bewaart. Het bestand wordt in de privéopslag van de app geschreven en daarna doorgegeven aan de app die je kiest om het te versturen; de code geef je op een andere manier door. De bestandsnaam zegt niets over de notitie. Een verzegelde notitie die je ontvangt, wordt één keer gelezen uit het bestand dat je met Notes Tech opent, en wordt pas een notitie — in de Inbox, nooit in een kluis — zodra je de code ervan typt.
- **Snel deponeren**: vanaf een tegel in de snelle instellingen, een snelkoppeling van het app-pictogram of de widget op het startscherm schrijft deze functie een notitie in de Inbox zonder de app te ontgrendelen; ze leest en toont niets van wat de app bevat.
- **Widget op het startscherm (optioneel)**: drie knoppen — nieuwe notitie, dicteren, snel deponeren —, dezelfde als de snelkoppelingen van het app-pictogram. Hij toont niets van je notities: hij wordt getekend door het startscherm, buiten de app, haar vergrendeling en de paniekmodus.
- **Notities met een levensduur (optioneel)**: definitief gewist zodra hun tijd om is — bij het volgende openen van de app of de terugkeer naar de lijst —, of bij het sluiten na het lezen als je "Na het lezen" hebt gekozen. Ze gaan niet mee in de versleutelde back-up en ook niet in de export.
- **Eerdere versies van een notitie**: elke keer dat je klaar bent met schrijven in een notitie, wordt de tekst die ze daarvoor had ernaast bewaard — haar laatste 20 versies, in dezelfde versleutelde database; die van een kluisnotitie versleutelt haar kluis, net als de notitie zelf. Ze gaan niet mee in de versleutelde back-up en ook niet in de export, en een notitie met een levensduur bewaart er geen.
- **Afdrukken en pdf**: "Afdrukken of opslaan als pdf" geeft de tekst van de notitie aan het afdruksysteem van Android, daarna aan de service en de printer die je kiest — een netwerkprinter krijgt hem van die service, niet van Notes Tech, dat nog steeds geen internettoestemming heeft —, of aan een **onversleuteld** pdf-bestand, waar je het opslaat. Het afdrukvoorbeeld is een scherm van Android: het is niet beschermd tegen schermafbeeldingen zoals de app dat kan zijn. Android toont de naam van de afdruktaak (afdrukwachtrij, melding): die van de export, afgeleid van de titel; voor een kluisnotitie een naam die niets over haar titel zegt. Een notitie met een levensduur kan niet worden afgedrukt.
- **Toetsenbord**: de app vraagt het toetsenbord niet te leren van wat je typt (een instelling, standaard aan). Het is een verzoek, dat een toetsenbord kan negeren; wat een toetsenbord zelf bewaart, valt buiten het bereik van elke app.
- **Dicteermodel (Whisper `.bin`)**: je verkrijgt het zelf — de app toont de bestandsnaam en de bron ervan — en importeert het daarna via de documentkiezer van Android. Notes Tech heeft geen internettoestemming en **biedt geen enkele manier om iets te downloaden**. De SHA-256 ervan wordt gecontroleerd bij het importeren en voor elke keer laden.
- **Audio die tijdens het dicteren wordt opgenomen**: weggeschreven naar een tijdelijk bestand in de privéopslag van de app — de transcriptie-engine leest een bestand, daar is geen omweg voor — en daarna **gewist zodra de transcriptie terug is**. Het wordt ook gewist bij het starten van de app en door de paniekmodus, zodat een abrupte afsluiting niets achterlaat.
- **Instellingen (thema, sortering, dicteren ingeschakeld, automatische kluisvergrendeling, opties van de appvergrendeling)**: onversleuteld opgeslagen in lokale voorkeuren (geen gevoelige gegevens).

### Gegevens die NIET worden verwerkt

- **Geen telemetrie**, geen analytics, geen crashrapportage door derden.
- **Geen advertenties**, geen tracker.
- **Geen gebruikersaccount**, geen verbinding met een onlinedienst.

### Gevraagde Android-toestemmingen

Notes Tech vraagt **GEEN `INTERNET`-toestemming**. De app is technisch niet in staat om met een externe server te communiceren. Dat deze toestemming ontbreekt, is te controleren in `AndroidManifest.xml` van de broncoderepository (`tools:node="remove"` op INTERNET en ACCESS_NETWORK_STATE).

De actieve toestemmingen zijn strikt functioneel:
- `RECORD_AUDIO` (dicteren: de audio wordt naar een tijdelijk privébestand geschreven en daarna gewist zodra de transcriptie terug is).
- `USE_BIOMETRIC` en `USE_FINGERPRINT` (optioneel ontgrendelen met vingerafdruk of gezicht bij de appvergrendeling; gedeclareerd door de biometriebibliotheek van AndroidX — `USE_FINGERPRINT` is de naam die dezelfde toestemming heeft op Android 8 en ouder).

Dit zijn de **enige** gevraagde toestemmingen. Een bestand kiezen — het dicteermodel, te importeren notities, een back-up — gaat via de documentkiezer van Android, die er geen nodig heeft.

### Paniekmodus

Het menu **Instellingen → Paniekmodus** wist in één keer:
- de versleutelde SQLite-database (alle notities),
- de KEK van SQLCipher (onherstelbaar),
- de Keystore-sleutels van de pincodekluizen,
- de Keystore-sleutels van de appvergrendeling (controle van de pincode en biometrische ontgrendeling),
- de kluizen per map (wachtwoordzinnen en pincodes),
- het klembord, waar een gekopieerde notitie onversleuteld staat — maar niet de geschiedenis die een toetsenbord ervan kan bijhouden, waar geen enkele app bij kan,
- exportarchieven en dicteeropnamen, de enige onversleutelde bestanden van de app,
- het Whisper-model dat in de sandbox is geïnstalleerd,
- de voorkeuren (behalve `db_encrypted_v1` en `secure_window_enabled`, die behouden blijven voor een consistente herstart).

De paniekmodus bereikt geen versleutelde back-up die buiten de app is opgeslagen, waar je die ook hebt neergezet: verwijder die zelf. Ook een opgeslagen pdf, of een afdruktaak die al aan Android is gegeven, bereikt hij niet.

Het wissen is **niet atomair**, en de volgorde van de stappen is daarop afgestemd: de versleutelingssleutel wordt vernietigd **vóór** het langdurige wissen, daarna de onversleutelde bestanden, daarna de rest. Een abrupte afsluiting op welk moment ook laat dus de veiligste toestand achter die op dat moment bereikbaar is — in het slechtste geval een database die tot ruis is teruggebracht. Het laatste scherm vermeldt wat er is mislukt, en **of er nog iets leesbaars kan zijn achtergebleven**.

### Je rechten

Je gegevens blijven op je telefoon, onder je eigen controle, en de uitgever heeft geen enkele manier om erbij te komen; hij verwerkt dus geen persoonsgegevens over jou. Dat is wat de CNIL, de Franse toezichthouder voor gegevensbescherming, omschrijft als "software die eenvoudigweg ter beschikking van de gebruiker wordt gesteld", waarop de AVG niet van toepassing is (aanbeveling over mobiele apps, paragraaf 3.3). Je houdt de controle over je gegevens en kunt op elk moment:
- je notities exporteren in Markdown of ZIP (`Instellingen → Al mijn notities exporteren`),
- er een versleutelde back-up van maken en die terugzetten (`Instellingen → Versleutelde back-up`),
- een notitie definitief verwijderen, uit de prullenbak of door lang te drukken in de lijst met notities,
- alle gegevens verwijderen via de paniekmodus,
- de app verwijderen — Android verwijdert dan automatisch alle privégegevens.

### Subverwerkers

**Geen.** Notes Tech gebruikt tijdens het gebruik geen enkele dienst van derden.

### Dicteermodel

- **Whisper** (`.bin`-modellen van `ggerganov/whisper.cpp`): MIT-licentie.

Het bestand dat je laadt, blijft op je telefoon. Notes Tech voert het alleen lokaal uit, met de engine `whisper.cpp` die **in de app is ingebouwd** — de MIT-licentie daarvan staat in de gebruiksvoorwaarden.

### Taal

Dit beleid is in het Frans opgesteld; de versies in andere talen zijn vertalingen. Bij verschillen **geldt de Franse versie**.

### Contact

Voor al je vragen: **contact@files-tech.com**

De uitgever ontvangt geen gegevens van de app. Alleen een e-mail die je hem zelf stuurt, bereikt hem: die wordt alleen gebruikt om je te antwoorden, bewaard zolang het contact duurt en daarna gewist. Je kunt op hetzelfde adres om inzage of verwijdering ervan vragen, en een klacht indienen bij de CNIL, de Franse toezichthouder voor gegevensbescherming (www.cnil.fr), als je vindt dat je rechten niet worden gerespecteerd.

---

Notes Tech wordt uitgegeven door **Patrice Haltaya**. Broncode gepubliceerd onder de licentie **Apache 2.0**.
