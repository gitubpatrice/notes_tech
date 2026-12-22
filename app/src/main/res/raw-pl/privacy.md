# Polityka prywatności – Notes Tech

_Ostatnia aktualizacja: 11 grudnia 2026_

## W jednym zdaniu

Notes Tech nie zbiera, nie przesyła ani nie przechowuje żadnych danych na zdalnych serwerach. Wszystko zostaje na twoim telefonie, a baza danych jest przechowywana w postaci zaszyfrowanej.

## Szczegóły

### Przetwarzane dane

- **Twoje notatki Markdown**: tworzone i przechowywane wyłącznie na twoim telefonie, w bazie danych SQLite zaszyfrowanej przez **SQLCipher** unikalnym kluczem wygenerowanym lokalnie (KEK o długości 32 bajtów), który jest przechowywany w **Android Keystore**.
- **Sejfy dla folderów**: każdy sejf, który włączysz, używa własnej **frazy hasła** lub własnego **kodu PIN**, z których klucz jest wyprowadzany za pomocą **Argon2id RFC 9106** (m=64MB, t=3 dla frazy hasła; lżejsze parametry dla kodu PIN, co rekompensuje zapieczętowanie w Keystore powiązane z urządzeniem). Treść zablokowanych notatek jest szyfrowana za pomocą **AES-256-GCM**, z AAD powiązanym z `note_id`. Przed Androidem 9 Android nie potrafi powiązać tego zapieczętowania z odblokowaniem telefonu: aplikacja proponuje wtedy dla nowego sejfu tylko frazę hasła, a sejf z kodem PIN utworzony wcześniej nie jest już odporny, na przejętym telefonie, na próby odgadnięcia jego kodu.
- **Tagi i kolor notatki w sejfie**: aplikacja nie pozwala dodawać tagów do notatki w sejfie; tagi, które notatka miała przed przeniesieniem do sejfu, oraz jej kolor pozostają w bazie danych zaszyfrowanej przez SQLCipher, ale **poza szyfrowaniem właściwym dla sejfu** – obejmuje ono tylko tytuł i treść. Na listach notatka w sejfie nigdy nie pokazuje swoich tagów, a swój kolor pokazuje tylko wtedy, gdy ten sejf jest otwarty.
- **Blokada aplikacji (opcjonalna)**: sam PIN nigdy nie jest przechowywany. Przechowywana jest wartość wyprowadzona z niego za pomocą **Argon2id** i powiązana przez **HMAC-SHA256** z kluczem z **Android Keystore**, który nigdy nie opuszcza telefonu – nie można jej więc zweryfikować nigdzie indziej. Po pięciu błędnych kodach PIN każda kolejna próba wymaga dłuższego oczekiwania (30 sekund, z podwajaniem aż do jednej godziny); nieudane próby nigdy niczego nie usuwają. **Odblokowanie odciskiem palca lub twarzą** obsługuje w całości Android: Notes Tech nie otrzymuje żadnych danych biometrycznych, a jedynie potwierdzenie, że klucz z Keystore mógł zostać użyty, i akceptowana jest wyłącznie silna biometria (klasa 3).
- **Linki zwrotne `[[Tytuł]]`**: lokalny indeks odwrócony, nigdy nie przesyłany.
- **Zaszyfrowana kopia zapasowa (opcjonalna)**: plik `.ntbackup`, który tworzysz samodzielnie, w miejscu wybranym w systemowym oknie wyboru plików Androida. Zawiera twoje foldery i notatki, łącznie z koszem, zaszyfrowane za pomocą **AES-256-GCM** kluczem wyprowadzonym przez **Argon2id** (m=64MB, t=3) z kodu, który losuje aplikacja i który ty zapisujesz, albo z wybranej przez ciebie frazy hasła – Notes Tech nie przechowuje ani jednego, ani drugiego. Plik jest najpierw zapisywany, już zaszyfrowany, w prywatnej pamięci aplikacji, a następnie kopiowany w wybrane przez ciebie miejsce i usuwany z pamięci aplikacji. Notatki sejfu z frazą hasła pozostają w pliku zapieczętowane jego frazą hasła. Sejf z kodem PIN trafia do pliku tylko otwarty, razem ze swoim kluczem: w pliku chroni go wyłącznie sekret kopii zapasowej; zamknięty zostaje pominięty. Przywracanie dodaje to, czego brakuje, i niczego nie nadpisuje.
- **Notatki importowane i udostępniane**: pliki Markdown lub tekstowe – albo archiwum ZIP z takimi plikami – które wybierasz w systemowym oknie wyboru plików Androida, a także teksty lub pliki, które udostępniasz do Notes Tech z innej aplikacji, stają się zwykłymi notatkami w twoich folderach, nigdy w sejfie. Są odczytywane jeden raz, na telefonie; oryginały pozostają nienaruszone i nic nie jest przechowywane obok utworzonych notatek. Najwyżej 500 000 znaków na notatkę.
- **Notatki zapieczętowane (opcjonalne)**: notatka, którą zdecydujesz się udostępnić w postaci zapieczętowanej, jest szyfrowana do pliku `.ntnote` – **AES-256-GCM** kluczem wyprowadzonym przez **Argon2id** (m=64MB, t=3) z kodu, który aplikacja losuje, pokazuje jeden raz i nigdzie nie przechowuje. Plik jest zapisywany w prywatnej pamięci aplikacji, a następnie przekazywany aplikacji, którą wybierzesz, aby go wysłać; kod przekazujesz inną drogą. Nazwa pliku nic nie mówi o notatce. Zapieczętowana notatka, którą otrzymujesz, jest odczytywana jeden raz z pliku otwartego przez ciebie w Notes Tech i staje się notatką – w Skrzynce odbiorczej, nigdy w sejfie – dopiero po wpisaniu jej kodu.
- **Szybki zapis**: z kafelka szybkich ustawień, skrótu ikony aplikacji lub widżetu ekranu głównego zapisuje notatkę w Skrzynce odbiorczej bez odblokowywania aplikacji; nie odczytuje ani nie pokazuje niczego z tego, co zawiera aplikacja.
- **Widżet ekranu głównego (opcjonalny)**: trzy przyciski – nowa notatka, dyktowanie, szybki zapis – takie same jak skróty ikony aplikacji. Nie pokazuje niczego z twoich notatek: rysuje go ekran główny, poza aplikacją, jej blokadą i trybem paniki.
- **Notatki z czasem życia (opcjonalne)**: trwale usuwane po upływie ich czasu – przy następnym otwarciu aplikacji lub powrocie do listy – albo przy zamknięciu po przeczytaniu, jeśli wybrano „Po przeczytaniu”. Nie trafiają ani do zaszyfrowanej kopii zapasowej, ani do eksportu.
- **Wcześniejsze wersje notatki**: za każdym razem, gdy kończysz pisać w notatce, tekst, który miała wcześniej, jest zachowywany obok niej – jej ostatnie 20 wersji, w tej samej zaszyfrowanej bazie danych; wersje notatki w sejfie są szyfrowane przez jej sejf, tak jak sama notatka. Nie trafiają ani do zaszyfrowanej kopii zapasowej, ani do eksportu, a notatka z czasem życia nie zachowuje żadnych wersji.
- **Drukowanie i PDF**: „Drukuj lub zapisz jako PDF” przekazuje tekst notatki systemowi drukowania Androida, a następnie wybranej przez ciebie usłudze i drukarce – drukarka sieciowa otrzymuje go od tej usługi, a nie od aplikacji Notes Tech, która nadal nie ma żadnego uprawnienia do Internetu – albo zapisuje go w pliku PDF **w postaci niezaszyfrowanej**, w miejscu, które wybierzesz. Podgląd wydruku jest ekranem Androida: nie jest chroniony przed zrzutami ekranu tak, jak może być chroniona aplikacja. Android pokazuje nazwę zadania drukowania (kolejka wydruku, powiadomienie): nazwę eksportu, utworzoną z tytułu; w przypadku notatki w sejfie – nazwę, która nic nie mówi o jej tytule. Notatki z czasem życia nie można wydrukować.
- **Klawiatura**: aplikacja prosi klawiaturę, aby nie uczyła się tego, co wpisujesz (ustawienie domyślnie włączone). To prośba, którą klawiatura może zignorować; to, co klawiatura zachowuje sama z siebie, jest poza zasięgiem jakiejkolwiek aplikacji.
- **Model dyktowania głosowego (Whisper `.bin`)**: zdobywasz go samodzielnie – aplikacja pokazuje nazwę pliku i jego źródło – a następnie importujesz go w systemowym oknie wyboru plików Androida. Notes Tech nie ma uprawnienia do Internetu i **nie udostępnia żadnego sposobu, by cokolwiek pobrać**. Suma kontrolna SHA-256 modelu jest weryfikowany przy imporcie i przed każdym wczytaniem.
- **Dźwięk nagrywany podczas dyktowania**: zapisywany w pliku tymczasowym w prywatnej pamięci aplikacji – silnik transkrypcji odczytuje plik i nie da się tego obejść – a następnie **usuwany, gdy tylko transkrypcja jest gotowa**. Jest też usuwany przy uruchomieniu aplikacji i przez tryb paniki, więc nagłe wyłączenie niczego po sobie nie zostawia.
- **Ustawienia (motyw, sortowanie, włączenie dyktowania, automatyczna blokada sejfu, opcje blokady aplikacji)**: przechowywane bez szyfrowania w lokalnych preferencjach (brak danych wrażliwych).

### Dane, które NIE są przetwarzane

- **Brak telemetrii**, brak analityki, brak zewnętrznego narzędzia do raportowania awarii.
- **Brak reklam**, brak modułów śledzących.
- **Brak konta użytkownika**, brak połączenia z jakąkolwiek usługą online.

### Wymagane uprawnienia Androida

Notes Tech nie prosi o **ŻADNE uprawnienie `INTERNET`**. Aplikacja technicznie nie jest w stanie komunikować się ze zdalnym serwerem. Brak tego uprawnienia można sprawdzić w pliku `AndroidManifest.xml` repozytorium kodu źródłowego (`tools:node="remove"` dla INTERNET i ACCESS_NETWORK_STATE).

Aktywne uprawnienia mają wyłącznie charakter użytkowy:
- `RECORD_AUDIO` (dyktowanie: dźwięk jest zapisywany w prywatnym pliku tymczasowym, a następnie usuwany, gdy tylko transkrypcja jest gotowa).
- `USE_BIOMETRIC` i `USE_FINGERPRINT` (opcjonalne odblokowanie aplikacji odciskiem palca lub twarzą; zadeklarowane przez bibliotekę biometryczną AndroidX – `USE_FINGERPRINT` to nazwa, jaką to samo uprawnienie nosi w Androidzie 8 i starszych wersjach).

To **jedyne** uprawnienia, o które prosi aplikacja. Wybór pliku – modelu dyktowania, notatek do zaimportowania, kopii zapasowej – odbywa się w systemowym oknie wyboru plików Androida, które nie wymaga żadnego uprawnienia.

### Tryb paniki

Menu **Ustawienia → Tryb paniki** usuwa za jednym razem:
- zaszyfrowaną bazę danych SQLite (wszystkie notatki),
- klucz KEK SQLCipher (nie do odzyskania),
- klucze Keystore powiązane z sejfami z kodem PIN,
- klucze Keystore blokady aplikacji (weryfikacja kodu PIN i odblokowanie biometryczne),
- sejfy dla folderów (frazy hasła i kody PIN),
- schowek, w którym skopiowana notatka leży niezaszyfrowana – ale nie historię, którą klawiatura może z niej zachować, poza zasięgiem jakiejkolwiek aplikacji,
- archiwa eksportu i nagrania dyktowania, jedyne niezaszyfrowane pliki aplikacji,
- model Whisper zainstalowany w piaskownicy aplikacji,
- preferencje (z wyjątkiem `db_encrypted_v1` i `secure_window_enabled`, zachowywanych dla spójności ponownego uruchomienia).

Tryb paniki nie obejmuje zaszyfrowanej kopii zapasowej zapisanej poza aplikacją, niezależnie od tego, gdzie się znajduje: usuń ją samodzielnie. Nie obejmuje też zapisanego przez ciebie pliku PDF ani zadania drukowania już przekazanego Androidowi.

Usuwanie **nie jest atomowe**, a kolejność kroków została zaprojektowana z myślą o tym: klucz szyfrowania jest niszczony **przed** długotrwałym usuwaniem, potem pliki niezaszyfrowane, a potem cała reszta. Nagłe wyłączenie w dowolnej chwili pozostawia więc najbezpieczniejszy stan możliwy do osiągnięcia w tej chwili – w najgorszym razie bazę danych zamienioną w szum. Ekran końcowy informuje, co się nie powiodło, i **czy mogło pozostać coś czytelnego**.

### Twoje prawa

Twoje dane pozostają na twoim telefonie, wyłącznie pod twoją kontrolą, a wydawca nie ma żadnej możliwości dostępu do nich, nie przetwarza więc żadnych twoich danych osobowych. CNIL, francuski organ ochrony danych, opisuje taki przypadek jako „oprogramowanie po prostu udostępnione użytkownikowi”, do którego RODO nie ma zastosowania (rekomendacja dotycząca aplikacji mobilnych, pkt 3.3). Zachowujesz kontrolę nad swoimi danymi i w każdej chwili możesz:
- wyeksportować swoje notatki w formacie Markdown lub ZIP (`Ustawienia → Eksportuj wszystkie notatki`),
- utworzyć ich zaszyfrowaną kopię zapasową i ją przywrócić (`Ustawienia → Zaszyfrowana kopia zapasowa`),
- trwale usunąć notatkę, z kosza lub długim naciśnięciem na liście notatek,
- usunąć wszystkie dane za pomocą trybu paniki,
- odinstalować aplikację – Android automatycznie usunie wszystkie dane prywatne.

### Podmioty przetwarzające

**Brak.** Notes Tech nie korzysta podczas działania z żadnej usługi zewnętrznej.

### Model dyktowania głosowego

- **Whisper** (modele `.bin` z `ggerganov/whisper.cpp`): licencja MIT.

Wczytany przez ciebie plik pozostaje na twoim telefonie. Notes Tech jedynie uruchamia go lokalnie, za pomocą silnika `whisper.cpp` **wbudowanego w aplikację** – jego licencja MIT jest przytoczona w warunkach użytkowania.

### Język

Ta polityka została sporządzona w języku francuskim; wersje w innych językach są jej tłumaczeniami. W razie rozbieżności **rozstrzygająca jest wersja francuska**.

### Kontakt

W razie pytań: **contact@files-tech.com**

Wydawca nie otrzymuje z aplikacji żadnych danych. Dociera do niego tylko e-mail, który zdecydujesz się do niego napisać: służy wyłącznie do udzielenia ci odpowiedzi, jest przechowywany przez czas trwania korespondencji, a następnie usuwany. Pod tym samym adresem możesz zażądać dostępu do niego lub jego usunięcia, a jeśli uważasz, że twoje prawa nie są przestrzegane, możesz złożyć skargę do CNIL, francuskiego organu ochrony danych (www.cnil.fr).

---

Wydawca Notes Tech: **Patrice Haltaya**. Kod źródłowy opublikowany na licencji **Apache 2.0**.
