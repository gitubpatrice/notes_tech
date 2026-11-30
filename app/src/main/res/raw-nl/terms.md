# Gebruiksvoorwaarden — Notes Tech

_Laatst bijgewerkt: 29 oktober 2026_

## Licentie

Notes Tech is vrije software, gepubliceerd onder de **Apache 2.0-licentie**. Je mag de app gebruiken, aanpassen en opnieuw verspreiden onder de voorwaarden van die licentie. De volledige tekst staat in het bestand `LICENSE` van de broncoderepository (https://github.com/gitubpatrice/notes_tech).

## Gebruik

De app wordt **gratis** ter beschikking gesteld door een particulier, op persoonlijke en niet-commerciële basis, en wordt geleverd **zoals ze is, zonder enige garantie** (Apache 2.0-licentie, artikel 7). Hoe je de app gebruikt, is **uitsluitend je eigen verantwoordelijkheid**, net als de inhoud van je notities. Dicteren berust op een model voor automatische spraakherkenning, dat onvolmaakte transcripties kan opleveren.

## Beperkingen

- Notes Tech is **in geen geval** een vervanging voor medisch, juridisch, financieel of professioneel advies.
- Whisper kan verkeerd transcriberen, vooral in een rumoerige omgeving of bij gespecialiseerde vaktermen.
- De prestaties hangen af van je hardware en het geladen model.

## Paniekmodus en gegevensverlies

De **paniekmodus** wist je notities, versleutelingssleutel en modellen definitief en onomkeerbaar. **Herstel is niet mogelijk** — dat is zo ontworpen. Zet wat je wilt bewaren vóór gebruik in een versleutelde back-up (`Instellingen → Versleutelde back-up`) of een export (`Instellingen → Al mijn notities exporteren`).

Een notitie die **naar de prullenbak is verplaatst**, kan 30 dagen lang worden hersteld. Een notitie die **definitief is verwijderd** — uit de prullenbak, of door lang te drukken in de lijst met notities, na een bevestiging — gaat niet via de prullenbak en **kan niet meer worden teruggehaald**.

Op dezelfde manier **maakt het vergeten van de wachtwoordzin van een kluis de notities ervan voorgoed onleesbaar**: de wachtwoordzin wordt nooit opgeslagen, hij dient alleen om via Argon2id de sleutel af te leiden. Er bestaat geen herstelprocedure.

Bij kluizen met een **pincode** leiden **5 opeenvolgende mislukte pogingen tot automatisch wissen** (verwijdering van de Keystore-sleutel). Dit sluit aan bij het gedrag van het standaardvergrendelscherm van Android — alleen vanaf Android 9: daarvoor kan Android die sleutel niet koppelen aan een ontgrendelde telefoon, maakt de app daar geen pincodekluis aan, en houdt een eerder gemaakte pincodekluis op een in beslag genomen telefoon die limiet van vijf pogingen niet aan.

Een **versleutelde back-up** gaat alleen open met de code of wachtwoordzin ervan, die Notes Tech niet bewaart: zonder die code of wachtwoordzin blijft het bestand **voorgoed onleesbaar**. De paniekmodus bereikt geen back-up die buiten de app is opgeslagen: verwijder die zelf.

## Dicteermodel

De app is compatibel met:
- **Whisper**-modellen in GGML-formaat (`.bin`) — MIT-licentie, bron `ggerganov/whisper.cpp`

Je bent zelf verantwoordelijk voor het naleven van die licenties.

## Componenten van derden in de app

Dicteren werkt volledig op je telefoon, met een transcriptie-engine die **in de app is meegeleverd**: `whisper.cpp` en `ggml`, versie 1.8.3, uitgebracht onder de MIT-licentie. Die licentie vereist dat de bijbehorende kennisgeving elke kopie van de software vergezelt; die kennisgeving staat daarom hieronder, in de oorspronkelijke Engelse versie, en de bijbehorende broncode staat in de broncoderepository onder `app/src/main/cpp/vendor/whisper/`.

> MIT License
>
> Copyright (c) 2023-2024 The ggml authors
> Copyright (C) 2024 Intel Corporation
> Copyright (c) 2023 Jeffrey Quesnelle and Bowen Peng
>
> Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:
>
> The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.
>
> THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

## Gegevens

Al je notities worden **lokaal en versleuteld** op je telefoon opgeslagen (zie het **Privacybeleid**). Notes Tech verstuurt niets via internet en heeft daar technisch geen toestemming voor (geen Android-toestemming `INTERNET`).

## Updates

Updates worden gepubliceerd in de officiële GitHub-repository en op F-Droid. De app werkt zichzelf nooit bij en zoekt nooit naar updates: een nieuwe versie installeren doe je zelf, of je F-Droid-client als je die dat laat doen. Een exemplaar dat via F-Droid is geïnstalleerd, wordt alleen via F-Droid bijgewerkt, en een exemplaar dat via GitHub is geïnstalleerd alleen via GitHub: ze zijn niet met dezelfde sleutel ondertekend. Overstappen van het ene naar het andere betekent de app de-installeren, waarbij je notities worden gewist: exporteer ze eerst.

## Aansprakelijkheid

De app wordt gratis aangeboden door een particulier. Voor zover de wet dat toestaat, is de uitgever niet aansprakelijk voor indirecte schade, noch voor gegevensverlies dat is veroorzaakt door het gebruik van functies die bewust onomkeerbaar zijn ontworpen (paniekmodus, het wissen van een pincodekluis na vijf verkeerde codes, definitief verwijderen, de app de-installeren) of door een vergeten wachtwoordzin, pincode of back-upcode (Apache 2.0-licentie, artikel 8). Deze beperking geldt niet bij grove nalatigheid of opzet, en evenmin voor schade die volgens de wet niet mag worden uitgesloten.

## Toepasselijk recht

Op deze voorwaarden is het **Franse recht** van toepassing, onverminderd de dwingende regels ter bescherming van consumenten in je land van verblijf. Waar de wet dat toestaat, zijn bij een geschil de Franse rechtbanken bevoegd.

## Taal

Deze voorwaarden zijn in het Frans opgesteld; de versies in andere talen zijn vertalingen. Bij verschillen **geldt de Franse versie**.

## Contact

**contact@files-tech.com**

---

Notes Tech maakt deel uit van de suite **Files Tech**, uitgegeven door **Patrice Haltaya**.
