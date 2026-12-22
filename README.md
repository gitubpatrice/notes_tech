# Notes Tech

> Your notes stay in your pocket. Encrypted, and offline.

🇫🇷 [Version française](README.fr.md)

**v3.8.0 — December 2026** · [Privacy policy](PRIVACY.md) · [Terms of use](TERMS.md) · [Security](SECURITY.md)

Encrypted Markdown note-taking app for Android, written in **Kotlin** with Jetpack Compose.
**100% local, no Internet permission.** Interface in **English, French, German, Italian, Spanish,
Brazilian Portuguese, Dutch and Polish**. Per-folder vaults (Argon2id passphrase or Keystore-bound PIN), an app lock with PIN and
strong biometrics, FTS5 full-text search, on-device Whisper voice dictation, `[[note]]` backlinks,
notes read as cards in their colour, multi-step panic mode.

For thinkers, therapists, students, researchers, writers and journalists who want to take
sensitive or dense notes without them ever leaving their phone.

**What sets it apart from Notesnook / Obsidian / Bear / Logseq: no Internet permission — the app is
technically unable to send anything, and you can check that in its manifest.**

---

## What's new in 3.8.0

- **Polish**, the eighth language: Settings › Language › Polski, with the privacy policy, the terms and
  the store listing. It was translated with machine assistance and is not yet reviewed by a native
  speaker: corrections are welcome in the [issues](https://github.com/gitubpatrice/notes_tech/issues).
  The legal pages say, in every language, that the French version prevails.
- **Search: an l also finds an ł**, and the other way round. "lodz" finds "Łódź", in the search and in
  Find in note. The other accented letters (ó, ę, ż…) were already found without their accent.
- **A new icon**: a white notepad on the Files Tech checkerboard, in the top bar too.
- **Fixed: turning on "Unlock with biometrics" closed the app on Android 7 and 8** (3.7.0). Android has no
  fingerprint dialog of its own there, and the one the library shows instead refused the app's theme.
  Nobody was locked out: the option stayed off, and the PIN kept working.
- **A backup's name holds the time**, for example `notes-tech-2026-12-22-134101.ntbackup`. In a Nextcloud
  folder, a second backup made the same day replaced the first without asking. And the file of an
  earlier backup, picked in order to replace it, is no longer deleted when nothing could be written to
  it (the app closed while the picker was open, a file that would not open).
- **Build**: Gradle 9.9.4, SQLCipher 4.22.0, KSP 2.3.16, Hilt 2.61. Still no network permission: the same
  four permissions.

## What's new in 3.7.0

- **Tags**: ⋮ › Tags in a note — add one or several at once ("work, home"), remove one with a tap, or
  pick one already used elsewhere. On the home screen, ⋮ › Filter by tag. Never on a vault note: its
  tags would stay outside the vault's encryption.
- **Note templates**: ⋮ › New note from a template — To-do, Shopping list, Meeting, Journal, Recipe.
  **Duplicate** (⋮ in a note) copies the text on screen into the same folder.
- **Formatting bar** under the note while writing: bold, italic, heading, bulleted list, checklist — a
  second tap takes the first back —, with **Undo** and **Redo** (Ctrl+Z, Ctrl+Y on a keyboard).
- **Print or save as PDF** (⋮ in a note), through Android's print screen, laid out as the note reads.
  A PDF is not encrypted: it is saved where you choose.
- **Earlier versions of a note** (⋮ › Earlier versions): the last 20, kept at the end of each writing session,
  restored with Undo still at hand; a vault note's are encrypted by its vault ([#10](https://github.com/gitubpatrice/notes_tech/issues/10)).
- **Titles in an open vault** (Settings › Security, off by default): while a vault is open, its notes
  show their title in the lists instead of "Locked note" ([#10](https://github.com/gitubpatrice/notes_tech/issues/10)).
- **Filter by color** (⋮ › Filter by color) and **export of the selected notes** as a ZIP.
- **A home-screen widget**: New note, Dictate, Quick drop — it shows none of your notes.
- **Hardening from a full security audit** (December 2026, five low findings, all fixed): a quick drop's
  draft is erased when the screen turns off or after a minute away; a note with a lifetime can no longer
  be exported on its own; a deleted note's text no longer lingers in the database file; a restore first
  copies the chosen file, within a time and size limit, then reads the copy; copying from the link sheet
  of a vault note goes through the protected clipboard.
- Still no network permission: the same four permissions.

## What's new in 3.6.0

- **Brazilian Portuguese and Dutch**, chosen in Settings › Language, with the privacy policy, the
  terms and the store listing. The Brazilian Portuguese interface and store listing were translated
  by [TraduxBR](https://github.com/TraduxBR) ([#81](https://github.com/gitubpatrice/notes_tech/pull/81)),
  thank you! Dutch, and the Brazilian Portuguese legal pages, were translated with machine
  assistance and are not yet reviewed by a native speaker: corrections are welcome in the
  [issues](https://github.com/gitubpatrice/notes_tech/issues). The legal pages say, in every
  language, that the French version prevails.
- **Build**: Android Gradle Plugin 9.5.3, Gradle 9.9.3, KSP 2.3.14. Nothing else changes: still no
  network permission, the same four permissions.

## What's new in 3.5.0

- **Checklists**: a box is ticked with a tap while reading; ⋮ › Checklist puts boxes in front of the
  lines, or takes them away; Enter continues a list, Enter on an empty item ends it.
- **Home screen**: Settings › Home screen opens the app on All notes or on the Inbox
  ([#59](https://github.com/gitubpatrice/notes_tech/issues/59)).
- **A search of its own in the Archive**
  ([#72](https://github.com/gitubpatrice/notes_tech/issues/72)); Back in the Archive returns to the
  list shown before, instead of closing the app.
- **Fixed**: export and backup say they leave out notes with a lifetime; the quick drop says when a
  paste or a title is too long; a text or file shared to Notes Tech is read within a time limit.

## What's new in 3.4.0

- **Notes with a lifetime**: ⋮ › Lifetime… — a note is erased for good after 1 hour, 24 hours, 7 or 30
  days, or when it is closed after its next reading. Its card shows what is left. The erasing happens at
  the next opening of the app or on the list, not to the second, and such a note goes into neither the
  backup nor the export.
- **Share a note sealed**: ⋮ › Share sealed… — the note is encrypted (Argon2id, AES-256-GCM) into a
  `.ntnote` file that only a 24-sign code opens, shown once and kept nowhere. Send the file by any app and
  the code another way; it can be "read once" by its recipient. A sealed note received opens with "Open
  with" or ⋮ › Open a sealed note, and lands in the Inbox once its code is typed — never in a vault.
- **Quick drop**: write a note without unlocking Notes Tech, from a quick settings tile or a long press
  on the app's icon. It only writes, to the Inbox: nothing the app holds can be read there.
- **Shortcuts on the icon**: New note, Dictate, Quick drop.
- **Keyboard without learning** (Settings › Security, on by default): every field asks the keyboard not
  to learn what is typed; secret fields always do.
- Under the hood: AGP 9.5.0, Gradle 9.8.2, SQLCipher 4.20.0; DataStore, never used, removed.

## What's new in 3.3.0

Suggested in [#48](https://github.com/gitubpatrice/notes_tech/issues/48).

- **Archive**: a new entry in the menu, next to the Trash. An archived note leaves its folder, "All
  notes" and the search, and stays in the archive, where it opens and is edited like any
  other. Its notes are grouped by month, by the date the chosen sort orders them by. Archive and
  Unarchive are also in a note's ⋮ menu.
- **Select several notes**: a long press selects a note, a tap adds others — or "Select all". Then
  archive, move, trash (with Undo), pin, mark as favourite, colour or delete permanently, all at once.
  One gesture writes all the selected notes or none of them. A vault note is selected only once its
  vault is open; moving sealed notes out of their vault asks the same question as the editor.
- **Back closes the open drawer** instead of leaving the app.
- **The cursor where you write**: a new note, or one opened with Edit, gets the cursor in its body and
  the keyboard at once, without a tap.
- The long press of 3.1.0 (edit, trash, delete permanently) is now the selection's: with one note
  selected, "Edit" is in its ⋮ menu.

## What's new in 3.2.2

- **Fixed**: the selection toolbar of the title, search and vault fields offered the text actions of
  other installed apps, which received the selected text. They are gone on every Android version, as
  they already were in the note body; Cut, Copy, Paste and Select all remain. ("Translate" was
  turned off in 3.1.1.)

## What's new in 3.2.1

- **Fixed**: two quick taps on a note's back arrow left a blank white screen — the second tap, during
  the closing animation, left the note list too (also in 3.1.1 and 3.2.0; Back closed the app, nothing
  was lost). A screen that is leaving no longer navigates.
- **Fixed**: a quick double tap on "New note" created a second, empty note, and a double tap on a
  note opened it twice.

## What's new in 3.2.0

- **Encrypted backup** (Settings → Encrypted backup): your notes and folders, trash included, in one
  `.ntbackup` file, encrypted (Argon2id, AES-256-GCM) by a generated code or a passphrase you choose.
  A passphrase vault travels as it is, still sealed by its own passphrase; an open PIN vault travels
  inside the backup's encryption and gets a new PIN when restored. Restoring adds and never
  overwrites: the whole file is checked first, then written in one transaction.
- **Import** Markdown or text files, or a ZIP of them — a Notes Tech export, an Obsidian vault:
  folders kept, frontmatter read, never into a vault. At most 500,000 characters per note.
- **Find in note**: matches highlighted, "3 / 12", previous and next, while reading and writing; a
  note opened from a search result opens with its search.
- **Share to Notes Tech** from another app: a text becomes a note in the Inbox, text files are
  imported — after the app lock, when it is on.
- **Long notes**: the body is now written in Android's own text field, which draws only the lines on
  screen — on a Galaxy S9, from about 1 s per keystroke at 100,000 characters to about 20 ms. The
  keyboard reads only the text around the cursor, scrolling flings, and reading a very long note no
  longer freezes.

## What's new in 3.1.1

- **Fixed**: in 3.1.0, a long press inside a note being edited closed the app, so text could not be
  pasted, copied or selected from the menu ([#36](https://github.com/gitubpatrice/notes_tech/issues/36)).
  What a vault note copies still goes the protected way.
- **No more "Translate" in the selection menu.** Android added it, and one tap sent the selected text
  to another app (Google's, which searched it online). The app now turns Android's text classifier
  off; Cut, Copy, Paste and Select all remain.
- **Fixed**: the Whisper Tiny dictation model could not be imported — the fingerprint the app checks it
  against was wrong. Whisper Base, the recommended one, was not affected.
- **Support the project**: a link in About to the donation page, opened in your browser (the app still
  has no Internet permission).
- Legal texts clarified: the liability clause, and what happens to an e-mail you send.

## What's new in 3.1.0

- **Reading**: tapping a note opens it to be read, drawn as a card in its colour — its title, the
  rendered text, its date — with an **Edit** button; the ✓ tick saves and goes back to reading. A blank
  note opens to be written.
- **Long press on a note**: edit, move to trash (with Undo) or delete permanently. A vault note's
  actions are offered only once its vault is open.
- **Colours**: eight pastel colours per note, from the ⋮ menu, shown in the lists. A vault note shows its
  colour only while its vault is open; like its tags, the colour is stored outside the vault's own
  encryption (in the encrypted database) — the privacy policy says so.
- **"+" in a closed vault** creates the note once the vault is unlocked.
- One blue for the main buttons; legal pages dated and checked against the code; build toolchain moved
  to AGP 9. The database moves to schema 10 (one column added, every note kept).

## What's new in 3.0.0

**Notes Tech is rewritten in Kotlin.** Versions 1.x and 2.x were built with Flutter. The 3.0.0 keeps
your data: installed over a 2.0.x, it opens the same encrypted database and the same vaults —
measured over 2.0.3, 2.0.4 and the published 2.0.9, passphrase and PIN vaults included.

- **App lock**: a PIN asked when Notes Tech opens, plus fingerprint (or face, where the phone rates
  it as strong) if you wish; a relock delay; its content is hidden in the recent-apps screen.
- **German, Italian and Spanish**, on top of English and French.
- **A much smaller app**: the arm64 APK is about **8 MB**, down from 27 MB.
- **Hardening from a full security audit** (September 2026):
  - closing a vault clears the note open on screen;
  - deleted text, and text moved into a vault, is also erased from the search index;
  - copying from a vault note goes through the protected clipboard, and the keyboard is asked not
    to learn what you type in it;
  - other apps' text actions no longer appear in the selection menu, and no emoji font is requested
    from Google services;
  - a panic wipe that was interrupted completes at the next launch;
  - plain-text files left in the cache by 2.x are erased at the first launch.
- **Before Android 9, no new PIN vault**: Android cannot bind its key to the phone's unlock there.
  An existing PIN vault still opens and says so.

⚠️ **This update is one-way.** Android refuses to reinstall a 2.x over the 3.0.0, and uninstalling
erases your notes along with their key. Export what you want to keep before updating if in doubt.

⚠️ **F-Droid and GitHub copies do not update each other**: F-Droid signs Notes Tech with its own key.
A copy installed from F-Droid receives the 3.0.0 through F-Droid.

---

## Privacy promise

- **No `INTERNET` permission.** The merged release manifest holds exactly four permissions:
  - `RECORD_AUDIO` — asked at run time, only if you turn on dictation;
  - `USE_BIOMETRIC` and `USE_FINGERPRINT` — added by AndroidX Biometric for the app lock; granted at
    install, they give access to no data;
  - `com.filestech.notes_tech.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` — added by AndroidX,
    `signature` level, internal to the app.

  [`tools/check-manifest-permissions.py`](tools/check-manifest-permissions.py) checks the merged
  manifest, not the source one, which declares `INTERNET` only to remove it.
- No account, no sign-up, no tracker, no ads, no telemetry.
- Open source under Apache 2.0: the whole code can be inspected.
- `allowBackup=false` and full `dataExtractionRules`: nothing leaves through Android backup or a
  device-to-device transfer.
- The Whisper model is imported by you through the system file picker — never bundled, never
  downloaded by the app.

---

## Features

### Markdown editing
- Create, edit, autosave.
- **Reading and writing**: a note opens to be read — headings, lists, emphasis and links rendered —,
  and **Edit** writes it. A `[[Title]]` link
  opens the note it points to; an `http`, `https` or `mailto` link opens in the system app, any
  other scheme is ignored. Images are never loaded: their alternative text stands in.
- **Checklists** (3.5.0): a `- [ ]` task box is ticked with a tap while reading, and a done task is
  greyed. While writing, ⋮ › **Checklist** puts boxes on the lines of the cursor or the selection, and
  Enter continues any list — a box, a bullet, the next number —; Enter on an empty item ends it.
- **Formatting bar** (3.7.0): bold, italic, heading, lists, checklist; **Undo / Redo**; the **last 20
  versions** of a note; **templates** and **Duplicate**; **print or save as PDF**.
- **Tags** and a tag filter, a color filter (3.7.0).
- Pin, favourites, colours, archive, trash (30-day retention), sort order, light / dark / system theme;
  the list the app opens on, **All notes** or the **Inbox** (3.5.0).
- **Search**: the home screen's looks through the notes that are not archived; the **Archive** has its own,
  through its notes alone (3.5.0, [#72](https://github.com/gitubpatrice/notes_tech/issues/72)).

### Per-folder vaults
- **Passphrase mode** — Argon2id (64 MiB, t = 3) and AES-256-GCM. The vault key (32 random bytes) is
  wrapped by the key derived from the passphrase and stored in the SQLCipher database.
- **PIN mode** — 4 to 6 digits, lighter Argon2id (32 MiB, t = 2) plus a dedicated Keystore key per
  vault; **5 failed attempts wipe the vault key**. Requires Android 9 or later.
- Authenticated encryption bound to its context (the folder for the key, the note for the content),
  and a constant-time verifier that detects a wrong secret without decrypting the notes.
- **Auto-lock** when the app goes to the background, and after a delay you choose (5, 15, 30 or 60
  minutes, or never; 15 by default).

### App lock
- PIN of 4 to 6 digits, verified through Argon2id and a Keystore-held HMAC key; growing delays after
  five wrong attempts.
- Optional strong (class 3) biometric unlock, backed by its own Keystore key.
- Relock immediately, or after 15 seconds, 1 minute or 5 minutes in the background.

### Search
- Instant **FTS5** full-text search (`unicode61` tokenizer, diacritics folded). Deleted text is
  erased from the index too (`secure-delete`).
- **Find in note**: the matches of a search highlighted in the note on screen, one after the other.

### Backup, import and sharing
- **Encrypted backup** to a `.ntbackup` file you keep, restored on this phone or another one.
- **Import** of Markdown or text files and ZIP archives; **share** text or files from other apps.

### Whisper voice dictation
- **whisper.cpp 1.8.3**, compiled into the app from source and run on the device.
- Whisper Base q5_1 (57 MB) or Tiny q5_1 (32 MB), downloaded by your browser from the official source
  and imported; checked by SHA-256 before use.
- Recordings are deleted once transcribed.

### Backlinks
- `[[Title]]` links with autocompletion, a Mentions / outgoing links panel; dangling links resolve
  when the target note appears.

### Markdown export
- One note as `.md` with a frontmatter readable by Obsidian, Logseq, Bear, Foam or Dendron.
- Everything as a ZIP: one folder per notes folder, plus a README.

### Panic mode
- Settings → Panic mode, confirmed by typing the word it asks for (`WIPE` in English).
- An ordered sequence, where a failing step does not stop the next ones: secure window, dictation
  stopped and forbidden, clipboard cleared, vaults locked, vault PIN keys and app lock keys deleted,
  **database key destroyed**, exports and recordings erased, database header overwritten and files
  deleted, voice model, preferences and cache erased. Interrupted, it resumes at the next launch.

### Screen protection
- On by default: no screenshots and no preview in the recent-apps screen.

---

## Installation

1. **Published APK** — from [GitHub Releases](https://github.com/gitubpatrice/notes_tech/releases),
   the universal APK (`notes-tech-universel-3.2.2.apk`, any phone), or the lighter one for your device
   (`arm64-v8a` fits almost every phone since 2016). Check the SHA-256 published in the release notes.
2. **F-Droid** — [f-droid.org/packages/com.filestech.notes_tech](https://f-droid.org/packages/com.filestech.notes_tech/),
   built and signed by F-Droid.
3. **Local build** — next section.

No Play Store: no account is needed to install.

---

## Local build

Requirements: JDK 17, Android SDK 37, NDK `27.0.12077973` and CMake 3.22.1 (pinned in
`app/build.gradle.kts`). Gradle 9.8.2 comes with the wrapper.

```bash
./gradlew testDebugUnitTest lintDebug
./gradlew assembleRelease -Pnotestech.replaceInstalledApp=true
```

⚠️ Without `-Pnotestech.replaceInstalledApp=true`, the build is installed **beside** Notes Tech under
`com.filestech.notes_tech.next`, with its own empty storage: it cannot see, nor replace, an installed
copy. That is how the port was developed without ever touching real data.

The version lives in [`version.properties`](version.properties); each ABI split gets
`versionCode × 10 + ABI` (1 = armeabi-v7a, 2 = arm64-v8a, 3 = x86_64), the scheme F-Droid requires,
and the universal APK `versionCode × 10`.

## Stack

- Kotlin 2.4, Jetpack Compose (Material 3), Hilt, Room on **SQLCipher** 4.20
- Bouncy Castle (Argon2id), Android Keystore, AES-256-GCM from the platform
- `org.jetbrains:markdown` (preview), whisper.cpp through JNI (dictation)
- **No network library**

Third-party components and their licences: [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

## Targets

- minSdk 24 (Android 7.0), targetSdk 36
- Tested on Samsung Galaxy S9 (Android 10) and S24 FE (Android 16)

## How it was built

The port's design notes, decisions, traps and security audit are in [`docs/`](docs/) and
[`audits/`](audits/), in French — start with [`docs/README-PORTAGE.md`](docs/README-PORTAGE.md).

---

## License

[Apache License 2.0](LICENSE) — see also [`NOTICE`](NOTICE) and
[`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

## Files Tech suite

Notes Tech is part of the [Files Tech](https://files-tech.com/en/) suite of privacy-focused Android
apps:
- [PDF Tech](https://github.com/gitubpatrice/PDF-TECH)
- [Read Files Tech](https://github.com/gitubpatrice/READ-FILES-TECH)
- [Pass Tech](https://github.com/gitubpatrice/pass_tech)
- [Agenda Tech](https://github.com/gitubpatrice/AGENDA-TECH)
- [SMS Tech](https://github.com/gitubpatrice/SMS-TECH)
- [App Manager Tech](https://github.com/gitubpatrice/APP-MANAGER-TECH)
