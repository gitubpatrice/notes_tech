# Privacy policy — Notes Tech

_Last updated: 11 December 2026_

## In one sentence

Notes Tech does not collect, transmit or store any data on remote servers. Everything stays on your phone, and the database is encrypted at-rest.

## Detail

### Data processed

- **Your Markdown notes**: generated and kept exclusively on your phone, in a SQLite database encrypted by **SQLCipher** with a unique key generated locally (32-byte KEK) stored in the **Android Keystore**.
- **Per-folder vaults**: each vault you enable uses a distinct **passphrase** or **PIN**, derived through **Argon2id RFC 9106** (m=64MB, t=3 for passphrase; lighter for PIN, compensated by device-bound Keystore sealing). Locked note content is encrypted with **AES-256-GCM**, AAD bound to `note_id`. Before Android 9, Android cannot tie this sealing to the phone being unlocked: the app then offers only a passphrase for a new vault, and a PIN vault created earlier no longer resists, on a seized phone, a search of its code.
- **Tags and colour of a vault note**: the app does not let you add tags to a vault note; those a note carried before entering a vault, and its colour, stay in the database encrypted by SQLCipher, but **outside the vault's own encryption** — only the title and the content fall under it. In the lists, a vault note never shows its tags, and shows its colour only while that vault is open.
- **App lock (optional)**: the PIN itself is never stored. What is kept is a value derived from it with **Argon2id** and bound by **HMAC-SHA256** to a key of the **Android Keystore** that never leaves the phone — so it cannot be checked anywhere else. After five wrong PINs, each new attempt waits longer (30 seconds, doubling up to one hour); wrong attempts never erase anything. **Fingerprint or face unlock** is handled entirely by Android: Notes Tech receives no biometric data, only the confirmation that a Keystore key was allowed to work, and only strong (Class 3) biometrics are accepted.
- **Backlinks `[[Title]]`**: local inverted index, never transmitted.
- **Encrypted backup (optional)**: a `.ntbackup` file you create yourself, where you choose through the Android document picker. It holds your folders and notes, trash included, encrypted with **AES-256-GCM** under a key derived by **Argon2id** (m=64MB, t=3) from a code the app draws and you write down, or from a passphrase of your own — Notes Tech keeps neither. It is first written, already encrypted, in the app's private storage, then copied where you chose and erased from the app's storage. A passphrase vault's notes stay sealed by its passphrase in the file. A PIN vault travels only open, with its key: in the file, only the backup's secret protects it; a closed one is left out. Restoring adds what is missing and overwrites nothing.
- **Imported and shared notes**: Markdown or text files — or a ZIP of them — you choose in the Android document picker, and text or files you share to Notes Tech from another app, become ordinary notes in your folders, never in a vault. They are read once, on the phone; the originals are left untouched and nothing is kept beside the notes created. At most 500,000 characters per note.
- **Sealed notes (optional)**: a note you choose to share sealed is encrypted into a `.ntnote` file — **AES-256-GCM** under a key derived by **Argon2id** (m=64MB, t=3) from a code the app draws, shows once and keeps nowhere. The file is written in the app's private storage, then handed to the app you choose to send it; you pass the code on another way. Its name says nothing of the note. A sealed note you receive is read once from the file you open with Notes Tech, and becomes a note — of the Inbox, never of a vault — only once you type its code.
- **Quick drop**: from a quick settings tile, a shortcut of the app's icon or the home-screen widget, it writes a note into the Inbox without unlocking the app; it reads and shows nothing of what the app holds.
- **Home-screen widget (optional)**: three buttons — new note, dictate, quick drop —, the same as the shortcuts of the app's icon. It shows nothing of your notes: it is drawn by the home screen, outside the app, its lock and panic mode.
- **Notes with a lifetime (optional)**: erased for good once their time is up — at the next opening of the app or return to the list —, or when closed after their reading if you chose "After reading". They go into neither the encrypted backup nor the export.
- **Earlier versions of a note**: each time you finish writing in a note, the text it had before is kept beside it — its last 20 versions, in the same encrypted database; a vault note's are encrypted by its vault, like the note itself. They go into neither the encrypted backup nor the export, and a note with a lifetime keeps none.
- **Printing and PDF**: "Print or save as PDF" hands the note's text to Android's printing system, then to the service and printer you choose — a network printer receives it from that service, not from Notes Tech, which still has no Internet permission —, or to a PDF file **in the clear**, wherever you save it. The print preview is an Android screen: it is not protected from screenshots as the app can be. Android shows the job's name (print queue, notification): the export's, drawn from the title; for a vault note, a name that says nothing of its title. A note with a lifetime cannot be printed.
- **Keyboard**: the app asks the keyboard not to learn what you type (a setting, on by default). It is a request, which a keyboard may ignore; what a keyboard keeps on its own is out of any app's reach.
- **Voice dictation model (Whisper `.bin`)**: you obtain it yourself — the app shows the file name and its source — then import it through the Android document picker. Notes Tech has no Internet permission and **exposes no way to download anything**. Its SHA-256 is verified on import and before every load.
- **Audio captured during dictation**: written to a temporary file in the app's private storage — the transcription engine reads a file, there is no way around it — then **wiped as soon as the transcription is returned**. It is also wiped on app start and by panic mode, so an abrupt shutdown leaves nothing behind.
- **Settings (theme, sort, dictation enabled, vault auto-lock, app lock options)**: stored in clear in local preferences (no sensitive data).

### Data NOT processed

- **No telemetry**, no analytics, no third-party crash reporter.
- **No advertising**, no tracker.
- **No user account**, no online service connection.

### Android permissions requested

Notes Tech requests **NO `INTERNET` permission**. The app is technically unable to communicate with a remote server. This absence can be verified in the source repo `AndroidManifest.xml` (`tools:node="remove"` on INTERNET and ACCESS_NETWORK_STATE).

Active permissions are strictly utilitarian:
- `RECORD_AUDIO` (dictation: audio is written to a private temporary file, then wiped as soon as the transcription is returned).
- `USE_BIOMETRIC` and `USE_FINGERPRINT` (optional fingerprint or face unlock of the app lock; declared by the AndroidX biometric library — `USE_FINGERPRINT` is the name the same permission has on Android 8 and older).

These are the **only** permissions requested. Picking a file — the dictation model, notes to import, a backup — goes through the Android document picker, which requires none.

### Panic mode

The **Settings → Panic mode** menu wipes in bulk:
- the encrypted SQLite database (all notes),
- the SQLCipher KEK (unrecoverable),
- the Keystore keys associated with PIN vaults,
- the Keystore keys of the app lock (PIN verification and biometric unlock),
- the per-folder vaults (passphrases and PINs),
- the clipboard, where a copied note sits in the clear — but not the history a keyboard may keep of it, which no app can reach,
- export archives and dictation recordings, the app's only cleartext files,
- the Whisper model installed in the sandbox,
- the preferences (except `db_encrypted_v1` and `secure_window_enabled` kept for restart consistency).

Panic mode does not reach an encrypted backup saved outside the app, wherever you put it: delete it yourself. Nor does it reach a PDF you saved, or a print job already handed to Android.

The wipe is **not atomic**, and the step order is designed around that: the encryption key is destroyed **before** the long erasures, then the cleartext files, then the rest. An abrupt shutdown at any instant therefore leaves the safest state reachable at that instant — at worst a database reduced to noise. The final screen states what failed, and **whether anything readable may remain**.

### Your rights

Your data stays on your phone, under your sole control, and the publisher has no way to access it, and therefore processes no personal data about you. This is what the CNIL, the French data protection authority, describes as "software simply made available to the user", to which the GDPR does not apply (recommendation on mobile apps, section 3.3). You remain in control of your data and may at any time:
- export your notes in Markdown or ZIP (`Settings → Export all my notes`),
- make an encrypted backup of them and restore it (`Settings → Encrypted backup`),
- delete a note permanently, from the trash or with a long press in the list of notes,
- delete all data via panic mode,
- uninstall the app — Android will automatically delete all private data.

### Subprocessors

**None.** Notes Tech uses no third-party service at runtime.

### Voice dictation model

- **Whisper** (`.bin` models from `ggerganov/whisper.cpp`): MIT license.

The file you load stays on your phone. Notes Tech merely runs it locally, using the `whisper.cpp` engine **bundled in the app** — its MIT license is reproduced in the terms of use.

### Language

This policy was written in French; the versions in other languages are translations. Should they differ, **the French version prevails**.

### Contact

For any question: **contact@files-tech.com**

The publisher receives no data from the app. Only an e-mail you choose to write to him reaches him: it is used only to answer you, kept for the time of the exchange, then erased. You can ask for access to it or its erasure at the same address, and complain to the CNIL, the French data protection authority (www.cnil.fr), if you think your rights are not respected.

---

Notes Tech is published by **Patrice Haltaya**. Source code published under **Apache 2.0** license.
