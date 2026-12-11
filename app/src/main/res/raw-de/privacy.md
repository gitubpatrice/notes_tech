# Datenschutzerklärung — Notes Tech

_Zuletzt aktualisiert: 11. Dezember 2026_

## In einem Satz

Notes Tech erhebt, überträgt und speichert keinerlei Daten auf entfernten Servern. Alles bleibt auf Ihrem Telefon, und die Datenbank ist im Ruhezustand verschlüsselt.

## Im Einzelnen

### Verarbeitete Daten

- **Ihre Markdown-Notizen**: ausschließlich auf Ihrem Telefon erstellt und gespeichert, in einer SQLite-Datenbank, die mit **SQLCipher** verschlüsselt ist — mit einem eindeutigen, lokal erzeugten Schlüssel (32-Byte-KEK), der im **Android Keystore** aufbewahrt wird.
- **Tresore pro Ordner**: Jeder Tresor, den Sie aktivieren, verwendet eine eigene **Passphrase** oder **PIN**, abgeleitet über **Argon2id RFC 9106** (m=64MB, t=3 für die Passphrase; leichter für die PIN, ausgeglichen durch eine an das Gerät gebundene Versiegelung im Keystore). Der Inhalt gesperrter Notizen wird mit **AES-256-GCM** verschlüsselt, AAD an `note_id` gebunden. Vor Android 9 kann Android diese Versiegelung nicht an das Entsperren des Telefons binden: Die App bietet dort für einen neuen Tresor nur eine Passphrase an, und ein zuvor erstellter PIN-Tresor hält auf einem beschlagnahmten Telefon einer Suche nach seinem Code nicht mehr stand.
- **Tags und Farbe einer Tresornotiz**: Die App lässt Sie einer Tresornotiz keine Tags hinzufügen; die Tags, die eine Notiz trug, bevor sie in einen Tresor kam, und ihre Farbe bleiben in der von SQLCipher verschlüsselten Datenbank, aber **außerhalb der eigenen Verschlüsselung des Tresors** — nur Titel und Inhalt fallen darunter. In den Listen zeigt eine Tresornotiz nie ihre Tags und ihre Farbe nur, solange dieser Tresor entsperrt ist.
- **App-Sperre (optional)**: Die PIN selbst wird nie gespeichert. Aufbewahrt wird ein mit **Argon2id** daraus abgeleiteter Wert, der per **HMAC-SHA256** an einen Schlüssel des **Android Keystore** gebunden ist, der das Telefon nie verlässt — er kann also nirgendwo anders geprüft werden. Nach fünf falschen PINs wartet jeder neue Versuch länger (30 Sekunden, verdoppelt bis zu einer Stunde); falsche Versuche löschen nie etwas. **Entsperren per Fingerabdruck oder Gesicht** wird vollständig von Android übernommen: Notes Tech erhält keine biometrischen Daten, nur die Bestätigung, dass ein Keystore-Schlüssel verwendet werden durfte, und nur starke Biometrie (Klasse 3) wird akzeptiert.
- **Rückverweise `[[Titel]]`**: lokaler invertierter Index, nie übertragen.
- **Verschlüsselte Sicherung (optional)**: eine `.ntbackup`-Datei, die Sie selbst erstellen, an dem Ort, den Sie über die Android-Dokumentauswahl wählen. Sie enthält Ihre Ordner und Notizen, Papierkorb inbegriffen, verschlüsselt mit **AES-256-GCM** unter einem Schlüssel, der mit **Argon2id** (m=64MB, t=3) aus einem von der App gezogenen Code, den Sie notieren, oder aus einer eigenen Passphrase abgeleitet wird — Notes Tech bewahrt keines von beiden auf. Sie wird zuerst, bereits verschlüsselt, im privaten Speicher der App geschrieben, dann an den gewählten Ort kopiert und aus dem Speicher der App gelöscht. Die Notizen eines Passphrase-Tresors bleiben in der Datei durch seine Passphrase versiegelt. Ein PIN-Tresor wird nur offen mitgenommen, mit seinem Schlüssel: In der Datei schützt ihn allein das Geheimnis der Sicherung; ein geschlossener wird ausgelassen. Die Wiederherstellung fügt hinzu, was fehlt, und überschreibt nichts.
- **Importierte und geteilte Notizen**: Markdown- oder Textdateien – oder ein ZIP davon –, die Sie in der Dokumentauswahl von Android wählen, und Texte oder Dateien, die Sie aus einer anderen App an Notes Tech teilen, werden zu gewöhnlichen Notizen in Ihren Ordnern, nie in einem Tresor. Sie werden einmal gelesen, auf dem Telefon; die Originale bleiben unverändert, und neben den erstellten Notizen wird nichts aufbewahrt. Höchstens 500.000 Zeichen pro Notiz.
- **Versiegelte Notizen (optional)**: Eine Notiz, die Sie versiegelt teilen, wird in eine `.ntnote`-Datei verschlüsselt — **AES-256-GCM** unter einem Schlüssel, der per **Argon2id** (m=64MB, t=3) aus einem Code abgeleitet wird, den die App erzeugt, einmal anzeigt und nirgends speichert. Die Datei wird im privaten Speicher der App geschrieben und dann der App übergeben, die Sie zum Senden wählen; den Code übermitteln Sie auf anderem Weg. Ihr Name verrät nichts über die Notiz. Eine empfangene versiegelte Notiz wird einmal aus der Datei gelesen, die Sie mit Notes Tech öffnen, und wird erst nach Eingabe ihres Codes zu einer Notiz — im Eingang, nie in einem Tresor.
- **Schnellablage**: Über eine Kachel der Schnelleinstellungen, eine Verknüpfung des App-Symbols oder das Widget auf dem Startbildschirm schreibt sie eine Notiz in den Eingang, ohne die App zu entsperren; sie liest und zeigt nichts von dem, was die App enthält.
- **Widget auf dem Startbildschirm (optional)**: drei Schaltflächen — neue Notiz, diktieren, Schnellablage —, dieselben wie die Verknüpfungen des App-Symbols. Es zeigt nichts von Ihren Notizen: Es wird vom Startbildschirm gezeichnet, außerhalb der App, ihrer Sperre und des Panikmodus.
- **Notizen mit Lebensdauer (optional)**: endgültig gelöscht, sobald ihre Zeit abgelaufen ist — beim nächsten Öffnen der App oder bei der Rückkehr zur Liste —, oder beim Schließen nach dem Lesen, wenn Sie „Nach dem Lesen“ gewählt haben. Sie gehen weder in die verschlüsselte Sicherung noch in den Export ein.
- **Frühere Versionen einer Notiz**: Jedes Mal, wenn Sie mit dem Schreiben in einer Notiz fertig sind, wird ihr vorheriger Text neben ihr aufbewahrt — ihre letzten 20 Versionen, in derselben verschlüsselten Datenbank; die einer Tresornotiz verschlüsselt ihr Tresor, wie die Notiz selbst. Sie gehen weder in die verschlüsselte Sicherung noch in den Export ein, und eine Notiz mit Lebensdauer behält keine.
- **Drucken und PDF**: „Drucken oder als PDF speichern“ übergibt den Text der Notiz an das Drucksystem von Android, dann an den Dienst und den Drucker, die Sie wählen — ein Netzwerkdrucker erhält ihn von diesem Dienst, nicht von Notes Tech, das weiterhin keine Internetberechtigung hat —, oder an eine PDF-Datei **im Klartext**, dort, wo Sie sie speichern. Die Druckvorschau ist ein Bildschirm von Android und nicht vor Bildschirmfotos geschützt, wie es die App sein kann. Android zeigt den Namen des Druckauftrags (Druckwarteschlange, Benachrichtigung): den des Exports, aus dem Titel abgeleitet; bei einer Tresornotiz einen Namen, der nichts über ihren Titel verrät. Eine Notiz mit Lebensdauer lässt sich nicht drucken.
- **Tastatur**: Die App bittet die Tastatur, nichts von dem zu lernen, was Sie tippen (Einstellung, standardmäßig aktiviert). Es ist eine Bitte, die eine Tastatur ignorieren kann; was eine Tastatur selbst speichert, entzieht sich jeder App.
- **Diktiermodell (Whisper `.bin`)**: Sie beschaffen es selbst — die App zeigt den Dateinamen und seine Quelle an — und importieren es dann über die Android-Dokumentauswahl. Notes Tech hat keine Internetberechtigung und **bietet keine Möglichkeit, etwas herunterzuladen**. Sein SHA-256 wird beim Import und vor jedem Laden geprüft.
- **Beim Diktat aufgenommenes Audio**: in eine temporäre Datei im privaten Speicher der App geschrieben — die Transkriptions-Engine liest eine Datei, anders geht es nicht — und **gelöscht, sobald die Transkription vorliegt**. Es wird außerdem beim Start der App und durch den Panikmodus gelöscht, sodass ein abruptes Beenden nichts zurücklässt.
- **Einstellungen (Design, Sortierung, aktiviertes Diktat, automatische Tresorsperre, Optionen der App-Sperre)**: unverschlüsselt in den lokalen Einstellungen gespeichert (keine sensiblen Daten).

### NICHT verarbeitete Daten

- **Keine Telemetrie**, keine Analyse, kein Absturzbericht an Dritte.
- **Keine Werbung**, kein Tracker.
- **Kein Benutzerkonto**, keine Verbindung zu einem Onlinedienst.

### Angeforderte Android-Berechtigungen

Notes Tech fordert **KEINE `INTERNET`-Berechtigung** an. Die App ist technisch nicht in der Lage, mit einem entfernten Server zu kommunizieren. Dieses Fehlen lässt sich in der `AndroidManifest.xml` des Quellcode-Repositorys überprüfen (`tools:node="remove"` für INTERNET und ACCESS_NETWORK_STATE).

Die aktiven Berechtigungen dienen ausschließlich der Funktion:
- `RECORD_AUDIO` (Diktat: Das Audio wird in eine private temporäre Datei geschrieben und gelöscht, sobald die Transkription vorliegt).
- `USE_BIOMETRIC` und `USE_FINGERPRINT` (optionales Entsperren der App-Sperre per Fingerabdruck oder Gesicht; von der AndroidX-Biometrie-Bibliothek deklariert — `USE_FINGERPRINT` ist der Name derselben Berechtigung unter Android 8 und älter).

Dies sind die **einzigen** angeforderten Berechtigungen. Die Auswahl einer Datei — das Diktiermodell, zu importierende Notizen, eine Sicherung — erfolgt über die Android-Dokumentauswahl, die keine benötigt.

### Panikmodus

Das Menü **Einstellungen → Panikmodus** löscht in einem Durchgang:
- die verschlüsselte SQLite-Datenbank (alle Notizen),
- den SQLCipher-KEK (nicht wiederherstellbar),
- die Keystore-Schlüssel der PIN-Tresore,
- die Keystore-Schlüssel der App-Sperre (PIN-Prüfung und biometrisches Entsperren),
- die Tresore pro Ordner (Passphrasen und PINs),
- die Zwischenablage, in der eine kopierte Notiz unverschlüsselt liegt – nicht aber den Verlauf, den eine Tastatur davon führen kann und auf den keine App Zugriff hat,
- Exportarchive und Diktataufnahmen, die einzigen unverschlüsselten Dateien der App,
- das in der Sandbox installierte Whisper-Modell,
- die Einstellungen (außer `db_encrypted_v1` und `secure_window_enabled`, die für einen konsistenten Neustart erhalten bleiben).

Der Panikmodus erreicht keine verschlüsselte Sicherung, die außerhalb der App gespeichert ist, wo auch immer Sie sie abgelegt haben: Löschen Sie sie selbst. Ebenso wenig erreicht er ein gespeichertes PDF oder einen Druckauftrag, der bereits an Android übergeben wurde.

Das Löschen ist **nicht atomar**, und die Reihenfolge der Schritte ist darauf ausgelegt: Der Verschlüsselungsschlüssel wird **vor** den langen Löschvorgängen zerstört, dann die unverschlüsselten Dateien, dann der Rest. Ein abruptes Beenden zu jedem beliebigen Zeitpunkt hinterlässt daher den sichersten Zustand, der zu diesem Zeitpunkt erreichbar ist — schlimmstenfalls eine auf Rauschen reduzierte Datenbank. Der letzte Bildschirm nennt, was fehlgeschlagen ist, und **ob etwas Lesbares übrig bleiben kann**.

### Ihre Rechte

Ihre Daten bleiben auf Ihrem Telefon, unter Ihrer alleinigen Kontrolle, und der Herausgeber hat keinerlei Zugriff darauf: Er verarbeitet also keine personenbezogenen Daten über Sie. Die CNIL, die französische Datenschutzbehörde, beschreibt diesen Fall als „einfache Software, die dem Nutzer zur Verfügung gestellt wird“, auf die die DSGVO nicht anwendbar ist (Empfehlung zu mobilen Apps, Abschnitt 3.3). Sie behalten die Kontrolle über Ihre Daten und können jederzeit:
- Ihre Notizen als Markdown oder ZIP exportieren (`Einstellungen → Alle meine Notizen exportieren`),
- eine verschlüsselte Sicherung davon erstellen und wiederherstellen (`Einstellungen → Verschlüsselte Sicherung`),
- eine Notiz endgültig löschen, aus dem Papierkorb oder mit langem Drücken in der Notizliste,
- alle Daten über den Panikmodus löschen,
- die App deinstallieren — Android löscht dann automatisch alle privaten Daten.

### Auftragsverarbeiter

**Keine.** Notes Tech nutzt zur Laufzeit keinen Dienst eines Dritten.

### Diktiermodell

- **Whisper** (`.bin`-Modelle aus `ggerganov/whisper.cpp`): MIT-Lizenz.

Die Datei, die Sie laden, bleibt auf Ihrem Telefon. Notes Tech führt sie lediglich lokal aus, mit der **in die App integrierten** Engine `whisper.cpp` — deren MIT-Lizenz ist in den Nutzungsbedingungen wiedergegeben.

### Sprache

Diese Datenschutzerklärung wurde auf Französisch verfasst; die Fassungen in anderen Sprachen sind Übersetzungen. Bei Abweichungen ist **die französische Fassung maßgeblich**.

### Kontakt

Für alle Fragen: **contact@files-tech.com**

Der Herausgeber erhält keine Daten von der App. Ihn erreicht nur eine E-Mail, die Sie ihm schreiben möchten: Sie dient nur dazu, Ihnen zu antworten, wird für die Dauer des Austauschs aufbewahrt und dann gelöscht. Sie können unter derselben Adresse Auskunft darüber oder ihre Löschung verlangen und sich bei der CNIL, der französischen Datenschutzbehörde (www.cnil.fr), beschweren, wenn Sie Ihre Rechte nicht gewahrt sehen.

---

Notes Tech wird von **Patrice Haltaya** herausgegeben. Quellcode veröffentlicht unter der Lizenz **Apache 2.0**.
