# Warunki użytkowania – Notes Tech

_Ostatnia aktualizacja: 29 października 2026_

## Licencja

Notes Tech to wolne oprogramowanie opublikowane na **licencji Apache 2.0**. Możesz z niego korzystać, modyfikować je i rozpowszechniać na warunkach tej licencji. Pełny tekst znajduje się w pliku `LICENSE` repozytorium kodu źródłowego (https://github.com/gitubpatrice/notes_tech).

## Korzystanie

Aplikacja jest udostępniana **bezpłatnie** przez osobę prywatną, prywatnie i niekomercyjnie, i dostarczana **w stanie, w jakim jest, bez jakiejkolwiek gwarancji** (licencja Apache 2.0, sekcja 7). Sposób, w jaki z niej korzystasz, należy do **twojej wyłącznej odpowiedzialności**, podobnie jak treść twoich notatek. Dyktowanie głosowe opiera się na modelu automatycznego rozpoznawania mowy, który może tworzyć niedoskonałe transkrypcje.

## Ograniczenia

- Notes Tech **w żadnym wypadku** nie zastępuje porady medycznej, prawnej, finansowej ani innej profesjonalnej porady.
- Whisper może transkrybować niepoprawnie, zwłaszcza w hałaśliwym otoczeniu lub przy specjalistycznych terminach technicznych.
- Wydajność zależy od twojego sprzętu i wczytanego modelu.

## Tryb paniki i utrata danych

**Tryb paniki** trwale i nieodwracalnie usuwa twoje notatki, klucz szyfrowania i modele. **Odzyskanie danych nie jest możliwe** – tak to zaprojektowano. Zanim go użyjesz, umieść to, co chcesz zachować, w zaszyfrowanej kopii zapasowej (`Ustawienia → Zaszyfrowana kopia zapasowa`) lub w eksporcie (`Ustawienia → Eksportuj wszystkie notatki`).

Notatkę **przeniesioną do kosza** można przywrócić w ciągu 30 dni. Notatka **usunięta trwale** – z kosza lub długim naciśnięciem na liście notatek, po potwierdzeniu – nie trafia do kosza i **nie można jej już odzyskać**.

Podobnie **zapomnienie frazy hasła sejfu sprawia, że jego notatki stają się nieczytelne na zawsze**: fraza hasła nigdy nie jest przechowywana, służy jedynie do wyprowadzenia klucza za pomocą Argon2id. Nie istnieje żadna procedura odzyskiwania.

W sejfach chronionych **kodem PIN** **5 kolejnych nieudanych prób uruchamia automatyczne wymazanie** (usunięcie klucza Keystore). Odpowiada to standardowemu działaniu ekranu blokady Androida – tylko od Androida 9: wcześniej Android nie potrafi powiązać tego klucza z odblokowaniem telefonu, aplikacja nie tworzy tam żadnego sejfu z kodem PIN, a sejf z kodem PIN utworzony wcześniej nie zachowuje na przejętym telefonie tego limitu pięciu prób.

**Zaszyfrowaną kopię zapasową** można otworzyć tylko za pomocą jej kodu lub frazy hasła, których Notes Tech nie przechowuje: bez nich plik pozostaje **nieczytelny na zawsze**. Tryb paniki nie obejmuje kopii zapasowej zapisanej poza aplikacją: usuń ją samodzielnie.

## Model dyktowania głosowego

Aplikacja jest zgodna z:
- modelami **Whisper** GGML `.bin` – licencja MIT, źródło `ggerganov/whisper.cpp`

Odpowiadasz za przestrzeganie tych licencji.

## Komponenty stron trzecich wbudowane w aplikację

Dyktowanie głosowe działa w całości na twoim telefonie, za pomocą silnika transkrypcji **wbudowanego w aplikację**: `whisper.cpp` i `ggml`, wersja 1.8.3, udostępnione na licencji MIT. Licencja ta wymaga, aby jej informacja towarzyszyła każdej kopii oprogramowania; jest więc przytoczona poniżej, w oryginalnej wersji angielskiej, a odpowiadający jej kod źródłowy znajduje się w repozytorium kodu źródłowego w katalogu `app/src/main/cpp/vendor/whisper/`.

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

## Dane

Wszystkie twoje notatki są przechowywane **lokalnie i w postaci zaszyfrowanej** na twoim telefonie (patrz: **Polityka prywatności**). Notes Tech niczego nie wysyła przez Internet i nie ma technicznego uprawnienia, by to robić (brak uprawnienia Androida `INTERNET`).

## Aktualizacje

Aktualizacje są publikowane w oficjalnym repozytorium w serwisie GitHub i w F-Droid. Aplikacja nigdy nie aktualizuje się sama i nigdy nie sprawdza, czy jest dostępna aktualizacja: instalacja nowej wersji należy do ciebie albo do twojego klienta F-Droid, jeśli mu na to pozwolisz. Kopia zainstalowana z F-Droid aktualizuje się tylko z F-Droid, a kopia zainstalowana z serwisu GitHub – tylko z serwisu GitHub: nie są podpisane tym samym kluczem. Przejście z jednej na drugą wymaga odinstalowania aplikacji, co usuwa twoje notatki: najpierw je wyeksportuj.

## Odpowiedzialność

Aplikacja jest udostępniana bezpłatnie przez osobę prywatną. W zakresie dozwolonym przez prawo wydawca nie ponosi odpowiedzialności za szkody pośrednie ani za utratę danych spowodowaną korzystaniem z funkcji zaprojektowanych jako nieodwracalne (tryb paniki, wymazanie sejfu z kodem PIN po pięciu błędnych kodach, trwałe usunięcie, odinstalowanie) albo zapomnieniem frazy hasła, kodu PIN lub kodu kopii zapasowej (licencja Apache 2.0, sekcja 8). To ograniczenie nie ma zastosowania ani w przypadku rażącego niedbalstwa lub winy umyślnej, ani do szkód, których wyłączenia zabrania prawo.

## Prawo właściwe

Niniejsze warunki podlegają **prawu francuskiemu**, bez uszczerbku dla bezwzględnie obowiązujących przepisów o ochronie konsumentów kraju twojego zamieszkania. Jeżeli prawo na to pozwala, w razie sporu właściwe są sądy francuskie.

## Język

Niniejsze warunki zostały sporządzone w języku francuskim; wersje w innych językach są ich tłumaczeniami. W razie rozbieżności **rozstrzygająca jest wersja francuska**.

## Kontakt

**contact@files-tech.com**

---

Notes Tech jest częścią pakietu **Files Tech**, którego wydawcą jest **Patrice Haltaya**.
