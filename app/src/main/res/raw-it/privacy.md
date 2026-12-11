# Informativa sulla privacy — Notes Tech

_Ultimo aggiornamento: 11 dicembre 2026_

## In una frase

Notes Tech non raccoglie, non trasmette e non conserva alcun dato su server remoti. Tutto resta sul suo telefono, e il database è cifrato a riposo.

## Nel dettaglio

### Dati trattati

- **Le sue note Markdown**: create e conservate esclusivamente sul suo telefono, in un database SQLite cifrato con **SQLCipher** tramite una chiave unica generata localmente (KEK di 32 byte) conservata nell'**Android Keystore**.
- **Casseforti per cartella**: ogni cassaforte che attiva usa una propria **passphrase** o un proprio **PIN**, derivati tramite **Argon2id RFC 9106** (m=64MB, t=3 per la passphrase; più leggero per il PIN, compensato da una sigillatura nel Keystore legata al dispositivo). Il contenuto delle note bloccate è cifrato con **AES-256-GCM**, con AAD legato a `note_id`. Prima di Android 9, Android non può legare questo sigillo allo sblocco del telefono: l'app offre allora solo una passphrase per una nuova cassaforte, e una cassaforte con PIN creata in precedenza non resiste più, su un telefono sequestrato, a una ricerca del suo codice.
- **Tag e colore di una nota in cassaforte**: l'app non permette di aggiungere tag a una nota in cassaforte; quelli che una nota portava prima di entrare in una cassaforte, e il suo colore, restano nel database cifrato da SQLCipher, ma **fuori dalla cifratura propria della cassaforte** — solo il titolo e il contenuto vi rientrano. Negli elenchi, una nota in cassaforte non mostra mai i suoi tag, e mostra il suo colore solo mentre la cassaforte è sbloccata.
- **Blocco dell'app (facoltativo)**: il PIN non viene mai memorizzato. Viene conservato un valore derivato da esso con **Argon2id** e legato tramite **HMAC-SHA256** a una chiave dell'**Android Keystore** che non lascia mai il telefono, quindi non può essere verificato altrove. Dopo cinque PIN errati, ogni nuovo tentativo attende più a lungo (30 secondi, raddoppiando fino a un'ora); i tentativi errati non cancellano mai nulla. Lo **sblocco con impronta digitale o volto** è gestito interamente da Android: Notes Tech non riceve alcun dato biometrico, solo la conferma che l'uso di una chiave del Keystore è stato consentito, e viene accettata solo la biometria forte (classe 3).
- **Collegamenti inversi `[[Titolo]]`**: indice invertito locale, mai trasmesso.
- **Backup cifrato (facoltativo)**: un file `.ntbackup` che crea lei stesso, nel punto che sceglie tramite il selettore di documenti di Android. Contiene le sue cartelle e le sue note, cestino compreso, cifrate con **AES-256-GCM** con una chiave derivata tramite **Argon2id** (m=64MB, t=3) da un codice estratto dall'app e che lei annota, o da una passphrase di sua scelta — Notes Tech non conserva né l'uno né l'altra. Viene prima scritto, già cifrato, nella memoria privata dell'app, poi copiato nel punto scelto e cancellato dalla memoria dell'app. Le note di una cassaforte con passphrase restano sigillate dalla sua passphrase nel file. Una cassaforte con PIN viaggia solo aperta, con la sua chiave: nel file la protegge soltanto il segreto del backup; chiusa, viene esclusa. Il ripristino aggiunge ciò che manca e non sovrascrive nulla.
- **Note importate e condivise**: i file Markdown o di testo — o un archivio ZIP che li contiene — che lei sceglie nel selettore di documenti di Android, e i testi o i file che condivide con Notes Tech da un'altra app, diventano note ordinarie nelle sue cartelle, mai in una cassaforte. Vengono letti una volta, sul telefono; gli originali non vengono modificati e nulla viene conservato oltre alle note create. Al massimo 500.000 caratteri per nota.
- **Note sigillate (facoltative)**: una nota che sceglie di condividere sigillata viene cifrata in un file `.ntnote` — **AES-256-GCM** con una chiave derivata tramite **Argon2id** (m=64MB, t=3) da un codice che l'app genera, mostra una sola volta e non conserva da nessuna parte. Il file viene scritto nella memoria privata dell'app, poi affidato all'app che sceglie per inviarlo; il codice lo trasmette in un altro modo. Il suo nome non dice nulla della nota. Una nota sigillata che riceve viene letta una volta dal file che apre con Notes Tech, e diventa una nota — della cartella In arrivo, mai di una cassaforte — solo dopo aver digitato il suo codice.
- **Deposito rapido**: da un riquadro delle impostazioni rapide, da una scorciatoia dell'icona o dal widget della schermata Home, scrive una nota nella cartella In arrivo senza sbloccare l'app; non legge né mostra nulla di ciò che l'app contiene.
- **Widget della schermata Home (facoltativo)**: tre pulsanti — nuova nota, dettare, deposito rapido —, gli stessi delle scorciatoie dell'icona. Non mostra nulla delle sue note: è disegnato dalla schermata Home, fuori dall'app, dal suo blocco e dalla modalità panico.
- **Note con durata (facoltative)**: cancellate definitivamente allo scadere del tempo — alla successiva apertura dell'app o al ritorno all'elenco —, o alla chiusura dopo la lettura se ha scelto «Dopo la lettura». Non entrano né nel backup cifrato né nell'esportazione.
- **Versioni precedenti di una nota**: ogni volta che si finisce di scrivere in una nota, il testo che aveva prima viene conservato accanto a essa — le sue ultime 20 versioni, nello stesso database cifrato; quelle di una nota in cassaforte sono cifrate dalla sua cassaforte, come la nota stessa. Non entrano né nel backup cifrato né nell'esportazione, e una nota con durata non ne conserva nessuna.
- **Stampa e PDF**: «Stampa o salva in PDF» affida il testo della nota al sistema di stampa di Android, poi al servizio e alla stampante scelti — una stampante di rete lo riceve da quel servizio, non da Notes Tech, che continua a non avere alcuna autorizzazione Internet —, oppure a un file PDF **in chiaro**, dove lo si salva. L'anteprima di stampa è una schermata di Android: non è protetta dalle catture dello schermo come può esserlo l'app. Android mostra il nome del lavoro di stampa (coda di stampa, notifica): quello dell'esportazione, tratto dal titolo; per una nota in cassaforte, un nome che non dice nulla del suo titolo. Una nota con durata non si può stampare.
- **Tastiera**: l'app chiede alla tastiera di non imparare nulla di ciò che digita (impostazione attiva per impostazione predefinita). È una richiesta, che una tastiera può ignorare; ciò che una tastiera conserva da sé sfugge a qualsiasi app.
- **Modello di dettatura vocale (Whisper `.bin`)**: se lo procura lei stesso — l'app mostra il nome del file e la sua origine — e poi lo importa tramite il selettore di documenti di Android. Notes Tech non ha l'autorizzazione di accesso a Internet e **non offre alcun modo di scaricare nulla**. Il suo SHA-256 viene verificato all'importazione e prima di ogni caricamento.
- **Audio acquisito durante la dettatura**: scritto in un file temporaneo nello spazio privato dell'app — il motore di trascrizione legge un file, non c'è altro modo — e **cancellato appena arriva la trascrizione**. Viene cancellato anche all'avvio dell'app e dalla modalità panico, così una chiusura improvvisa non lascia nulla.
- **Impostazioni (tema, ordinamento, dettatura attivata, blocco automatico delle casseforti, opzioni del blocco dell'app)**: conservate in chiaro nelle preferenze locali (nessun dato sensibile).

### Dati NON trattati

- **Nessuna telemetria**, nessuna analisi, nessuna segnalazione di arresti anomali a terzi.
- **Nessuna pubblicità**, nessun tracker.
- **Nessun account utente**, nessuna connessione a un servizio online.

### Autorizzazioni Android richieste

Notes Tech **NON richiede l'autorizzazione `INTERNET`**. L'app è tecnicamente incapace di comunicare con un server remoto. Questa assenza è verificabile nell'`AndroidManifest.xml` del repository del codice sorgente (`tools:node="remove"` su INTERNET e ACCESS_NETWORK_STATE).

Le autorizzazioni attive sono strettamente funzionali:
- `RECORD_AUDIO` (dettatura: l'audio viene scritto in un file temporaneo privato, poi cancellato appena arriva la trascrizione).
- `USE_BIOMETRIC` e `USE_FINGERPRINT` (sblocco facoltativo del blocco dell'app con impronta digitale o volto; dichiarate dalla libreria biometrica di AndroidX — `USE_FINGERPRINT` è il nome della stessa autorizzazione su Android 8 e versioni precedenti).

Sono le **uniche** autorizzazioni richieste. La scelta di un file — il modello di dettatura, note da importare, un backup — passa dal selettore di documenti di Android, che non ne richiede alcuna.

### Modalità panico

Il menu **Impostazioni → Modalità panico** cancella in blocco:
- il database SQLite cifrato (tutte le note),
- la KEK di SQLCipher (irrecuperabile),
- le chiavi del Keystore associate alle casseforti con PIN,
- le chiavi del Keystore del blocco dell'app (verifica del PIN e sblocco biometrico),
- le casseforti per cartella (passphrase e PIN),
- gli appunti, dove una nota copiata è in chiaro — ma non la cronologia che una tastiera può conservarne, fuori dalla portata di qualsiasi app,
- gli archivi di esportazione e le registrazioni di dettatura, gli unici file in chiaro dell'app,
- il modello Whisper installato nella sandbox,
- le preferenze (tranne `db_encrypted_v1` e `secure_window_enabled`, conservate per un riavvio coerente).

La modalità panico non raggiunge un backup cifrato salvato fuori dall'app, ovunque lo abbia messo: lo elimini lei stesso. Non raggiunge neppure un PDF salvato, né un lavoro di stampa già affidato ad Android.

La cancellazione **non è atomica**, e l'ordine dei passaggi è pensato di conseguenza: la chiave di cifratura viene distrutta **prima** delle cancellazioni lunghe, poi i file in chiaro, poi il resto. Una chiusura improvvisa in qualsiasi istante lascia quindi lo stato più sicuro raggiungibile in quell'istante: nel peggiore dei casi, un database ridotto a rumore. La schermata finale indica che cosa non è riuscito e **se può restare qualcosa di leggibile**.

### I suoi diritti

I suoi dati restano sul suo telefono, sotto il suo esclusivo controllo, e l'editore non ha alcun modo di accedervi: non tratta quindi alcun dato personale che la riguardi. È il caso che la CNIL, l'autorità francese per la protezione dei dati, descrive come un «semplice software messo a disposizione dell'utente», al quale il GDPR non si applica (raccomandazione sulle applicazioni mobili, paragrafo 3.3). Mantiene il controllo dei suoi dati e in qualsiasi momento può:
- esportare le sue note in Markdown o ZIP (`Impostazioni → Esporta tutte le mie note`),
- farne un backup cifrato e ripristinarlo (`Impostazioni → Backup cifrato`),
- eliminare definitivamente una nota, dal cestino o con una pressione prolungata nell'elenco delle note,
- cancellare tutti i dati con la modalità panico,
- disinstallare l'app: Android cancellerà automaticamente tutti i dati privati.

### Responsabili del trattamento

**Nessuno.** Notes Tech non usa alcun servizio di terzi durante l'esecuzione.

### Modello di dettatura vocale

- **Whisper** (modelli `.bin` di `ggerganov/whisper.cpp`): licenza MIT.

Il file che carica resta sul suo telefono. Notes Tech si limita a eseguirlo localmente con il motore `whisper.cpp` **incluso nell'app**, la cui licenza MIT è riprodotta nelle condizioni d'uso.

### Lingua

Questa informativa è stata redatta in francese; le versioni in altre lingue ne sono traduzioni. In caso di discordanza, **prevale la versione francese**.

### Contatti

Per qualsiasi domanda: **contact@files-tech.com**

L'editore non riceve alcun dato dall'app. Gli arriva solo un'e-mail che Lei sceglie di scrivergli: serve solo a risponderLe, è conservata per il tempo dello scambio, poi cancellata. Può chiederne l'accesso o la cancellazione allo stesso indirizzo, e rivolgersi alla CNIL, l'autorità francese per la protezione dei dati (www.cnil.fr), se ritiene che i Suoi diritti non siano rispettati.

---

Notes Tech è pubblicata da **Patrice Haltaya**. Codice sorgente pubblicato con licenza **Apache 2.0**.
