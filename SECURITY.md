# Security policy — Notes Tech

*Version française : [SECURITY.fr.md](SECURITY.fr.md)*

**Current version: v3.8.0 — December 2026** (biometric unlock on Android 7 and 8, a backup no longer written over, Polish). Notes Tech 3.0 is a rewrite in Kotlin. The security log
of the Flutter versions 1.x and 2.x is kept as it was, in
[`SECURITY.md` at tag v2.0.9](https://github.com/gitubpatrice/notes_tech/blob/v2.0.9/SECURITY.md).

## v3.8.0 — the fingerprint dialog below Android 9, and a backup that is no longer written over (2026-12)

- **Biometric unlock on Android 7 and 8.** Android has no fingerprint dialog of its own below Android 9,
  so androidx.biometric shows one of its own, an AppCompat dialog, which refused the app's theme:
  turning on "Unlock with biometrics" closed the app. The option never got turned on, and the PIN kept
  working. The theme now names an AppCompat style for that dialog; the key, the prompt's settings
  (strong biometrics, the key bound to the enrolled fingers) and the PIN are unchanged. AppCompat was
  already in the APK, brought in by androidx.biometric; it is now declared. **The note field stays a
  platform `EditText`**, as in 3.7.0: AppCompat's would hand paste and drop to a content receiver and
  rewrite the text through EmojiCompat, code of its own around the clipboard and drag closures of the
  field that holds a vault note's plaintext.
- **A backup's name holds the time.** Nextcloud's document provider gives back the file that already
  has the name instead of making a new one, so a second backup the same day overwrote the first. The
  earlier backup was then also lost to any failure of the second one: the app deletes a document it
  could not fill. Each backup now gets its own name, down to the second. And a document that held
  bytes before is never deleted unless it was opened for writing: the user may pick the file of an
  earlier backup to replace it, and if the app closed while the picker was open, or the file would
  not open, that intact backup was deleted with nothing written in its place.
- **Search: an l also finds an ł.** A word that holds `l` or `ł` is searched under both spellings. Every
  word stays a quoted phrase: what the user types is still never read as FTS5 syntax.
- **SQLCipher 4.22.0** (SQLite 3.55.0). Its changes since 4.20 are in features Notes Tech does not use
  (`rekey`, `cipher_migrate`, `sqlcipher_export`, plaintext headers).
- Still the same four permissions, none for the network.

## v3.7.0 — the December audit, and new ways out kept narrow (2026-12)

A full security audit of 3.6.0 ([report, in French](audits/securite-2026-12-06.md), 2026-12-06) found
nothing critical, high or medium, and five LOW findings. All five are fixed:

- **Quick drop**: a draft not yet dropped is erased as soon as the screen turns off, or after more than
  a minute away from the foreground; reopening the tile gave it back to whoever held the phone. A short
  detour (copying a number from another app) still keeps it, and the screen says so.
- **A note with a lifetime** can no longer be exported on its own, as it already could not be in an
  archive: the exported copy, in the clear, outlived the note.
- **Permanent deletion** is followed by a WAL checkpoint (`TRUNCATE`) — one note, a selection, the
  trash, the lifetimes' purge, a deleted folder —, and so is every move of notes into a vault: an image
  of the note could stay in the database's files until SQLite reused their pages.
- **Restore** first copies the chosen file into the app's private cache, within 120 seconds and 64 MB,
  then reads the copy: no byte of another app's provider is read inside the database transaction any
  more. Copies left behind are purged at the next start.
- **In a vault note**, copying from the "insert a link" sheet goes through the protected clipboard, like
  the editor; the sheet, a window of its own, had lost that protection.

What the new features keep:

- **Earlier versions** (the last 20 per note), in a vault, are sealed like the note — the vault's key,
  with `note-version/<note>/<version>` as associated data, so a version opens neither in place of
  another nor of a note — and readable only while the vault is open; the dialog closes with the vault and
  its window is protected from the first frame. A note with a lifetime keeps none. Versions are erased
  whenever their note crosses a vault's boundary, in either direction, and are in neither the backup
  nor the export.
- **Undo / Redo** keeps its history in memory only — never in the saved state —, forgotten when a note
  is loaded and when its vault closes.
- **Titles in an open vault** (a setting, off by default): the title only — never the excerpt or the
  tags —, never in the list's cached state, gone at the next frame when the vault closes; while the list
  shows one, the window is protected from screenshots and the recent-apps thumbnail.
- **Exporting a selection** leaves out the notes of a closed vault and the notes with a lifetime, and
  says how many.
- **Print or save as PDF**: the text goes to Android's print system, then to the print service and the
  printer the user picks (a network printer receives it from the print service, not from Notes Tech,
  which still has no network permission), or into an unencrypted PDF where the user saves it. The print
  preview is a system screen, not protected from screenshots. No WebView: the text is laid out on the
  page by the app. The job's name, which the system shows (lock screen included) and gives to the PDF,
  is a neutral one for a vault or sealed note. A note with a lifetime is never printed. The panic
  reaches neither a saved PDF nor a job already handed to Android. No permission.
- **Tags** are never added to a vault note: they would stay in the clear, outside the vault's
  encryption. Tags such a note carries from before are shown nowhere — card, suggestions, filter.
- **Home-screen widget**: three buttons, nothing from the notes. A widget is drawn by the launcher, out
  of reach of the app lock, the panic and the protected window. Explicit, immutable `PendingIntent`s to
  the shortcuts' non-exported activities, a non-exported receiver, home screen only — never the lock
  screen —, no periodic update.
- Still the same four permissions, none for the network; the privacy policy says all of the above, in
  the seven languages.

## v3.5.0 — the incoming share held like the sealed notes (2026-11)

- **Incoming share**: another app's provider is now read as the sealed notes have been since 3.4.0 — on a
  thread of its own, one share at a time, and every stream it opened CLOSED when the 20-second delay runs
  out. Until then the delay gave up waiting but left a blocked read holding a thread of the shared IO
  pool. A stream answering 0 bytes for ever is refused: it made the reading loop spin a core.
- **Ticking a task box from the reading** writes three characters, `[ ]` ↔ `[x]`, at the box's offset in
  the note, and only if those three characters are still a box; through the same path as a keystroke, so
  a vault note is saved encrypted. The legal pages' boxes stay inert.
- No new permission, no network, no new stored data: the home screen choice is one setting, reset by the
  panic with the others.

## v3.4.0 — new doors, kept narrow (2026-11-09)

- **Quick drop writes without the app lock.** The lock is a gate on reading — the database opens with no
  user secret, as since 3.0.0. The drop's activity is not exported (the tile and the shortcut start it as
  this app), reads nothing, writes one note to the Inbox — never a vault —, holds a protected window, cuts
  the other apps' text actions and the classifier itself (it can be the first activity of its process),
  keeps its text out of the saved state, and writes nothing while a panic is pending. The tile asks the
  phone to be unlocked first.
- **Launcher shortcuts** land on a non-exported activity that deposits the request in memory;
  `MainActivity` keeps ignoring what an intent carries; the request runs only once the app is unlocked.
- **Sealed notes** use the backup's container (Argon2id m=64 MiB t=3, AES-256-GCM, the header as AAD)
  under their own magic. Only a generated code of 24 signs (120 bits) opens one; it is shown once, kept
  nowhere, copied only through the sensitive clipboard; the file's name says nothing of the note.
  Receiving: an exported `VIEW` activity reads only a `content://` of another app, bounded in size
  (4 MiB) and in time, the magic checked first; nothing is decrypted before the app is unlocked; the
  typed code never reaches a Bundle; a wrong code and a damaged file look the same; a received note goes
  to the Inbox, never a vault.
- **Notes with a lifetime** are erased by the very DELETE of "Delete permanently" (FTS index,
  `secure-delete`, links); they are left out of the backup and the export. A lifetime follows the phone's
  clock: moving the date forward erases the notes whose time it passes. "After reading" erases when the
  editor closes — going back, or the app closed —, never on a rotation; if Android ends the app first, the
  note goes at its next closing.
- **Keyboard**: `IME_FLAG_NO_PERSONALIZED_LEARNING` on every field by default, always on secret fields.

## v3.3.0 — archive and selection: the vault rules, for many notes at once (2026-11-09)

The selection acts on many notes at once — archive, move, trash, pin, favourite, colour, permanent
deletion — under the rules one note had:

- **A vault note of a closed vault is selected only once its vault is opened**, and the gesture checks
  every note again when it runs, on a fresh read: one protected note of a closed vault holds back the
  whole gesture until its secret is given. Trashing, deleting or archiving needs no key, so this check
  is what keeps whoever gets past the app lock from touching a closed vault's notes from the list.
- **Sealed notes leave their vault only after the editor's question**, asked again by the database
  layer inside the move's transaction; a closed vault as destination asks for its own secret first.
- **One gesture writes all the selected notes or none** (one transaction): a vault closing halfway
  rolls back what was already written.
- Archiving writes one flag; it touches neither a note's content nor its sealed blob.

Permissions, storage and encryption are those of 3.2.2.

## v3.2.2 — other apps' text actions in Compose fields (2026-10-31)

Compose foundation 1.12 adds to the selection toolbar of its text fields every app visible to Notes
Tech that declares an `ACTION_PROCESS_TEXT` action — any app may, under any name — and hands it the
selected text. Before Android 11 every installed app is visible. The note body, a native field,
already kept editing entries only; the title, search and vault fields did not. `MainActivity` now
turns `ComposeFoundationFlags.isSmartSelectionEnabled` off before the first composition, on every
Android version. The text classifier ("Translate") has been off since 3.1.1. Permissions, storage
and encryption are those of 3.2.1.

## v3.2.1 — no security change (2026-10-30)

A navigation fix: two quick taps on a note's back arrow left an empty screen, a double tap on "New
note" created a second note. Permissions, storage and encryption are those of 3.2.0.

## v3.2.0 — encrypted backup, import, incoming share, the body field (2026-10-30)

- **Encrypted backup** (`.ntbackup` v1): a 48-byte header authenticated as associated data (format
  version, Argon2id parameters — t = 3, m = 64 MiB, p = 1, refused before any derivation if different —,
  salt, nonce), then AES-256-GCM in streaming mode; the content is read to the end of its stream, so the
  tag is always checked. Bounded to 64 MiB on what is really read. The file is written in the app's
  cache BEFORE the system picker opens — every vault locks when the app goes to the background —, then
  copied and read back, compared by SHA-256; the cache copy is deleted on every way out, at each start
  and by the panic mode. Restoring is a trial pass, then a writing pass in one Room transaction, bound
  to the trial's bytes by SHA-256; the Keystore keys a failed pass created for PIN vaults are deleted
  only when their vault is not in the database. The panic mode cannot reach a backup saved outside the
  app, and the screen says so. Two external reviews (GPT-5.6), of the design and of the code; every
  finding handled.
- **Import and incoming share**: strict UTF-8, at most 500,000 characters per note; 5,000 files and
  100 MiB inflated per import (a ZIP bomb stops it), 20 files and 16 MiB per share, read one file at a
  time; never into a vault. The share activity is exported but has no interface: it bounds what it
  receives and hands it in memory to the app. `MainActivity` still drops every extra, and the note is
  created only after the app lock.
- **The note's body is an `EditText`** — Compose draws every line of a text at each frame, and a long
  note could not be written in. What an `EditText` opens, closed: the selection toolbar keeps cut, copy,
  paste and select all (no Share, no Autofill, no `PROCESS_TEXT` app — Android 10 and below list them
  all); Copy and Cut go through a vault note's protected clipboard, and a Cut removes its text only
  once written; no autofill, no content capture (Android 11 and later; a vault note's window is
  `FLAG_SECURE`), no spell checker, nothing in the saved state. A vault note asks the keyboard not to
  learn, and its selection cannot be dragged to another app. The keyboard reads 5,000 characters
  around the cursor, never the whole note — a long selection, nothing. Reviewed by GPT-5.6; every new
  defence seen failing when removed.

## v3.1.1 — the long press that closed the editor (2026-10-29)

- **3.1.0 closed on every long press in the editor**, so no note could be pasted into, copied from or
  selected with the toolbar ([#36](https://github.com/gitubpatrice/notes_tech/issues/36)). The cause is
  the protected clipboard of the editor's fields (audit of 2026-09-26, F1): a plain Compose
  `Clipboard`, which Compose 1.12, shipped with 3.1.0, refuses before it shows the selection toolbar.
  It is now an `AndroidClipboard`. What a vault note copies still goes the protected way (marked,
  cleared after 60 s, purged by the panic mode): the F1 tests are unchanged and pass.
- An availability defect, not a leak: the app closed before anything was copied. New tests long-press
  a real field, ordinary note and vault note; they fail on the 3.1.0 code.
- **The selection toolbar offered Android's "Translate"**, added by the system's text classifier; one
  tap handed the selected text to another app — on the test emulator, the Google app, which searched it
  online. A vault note's text left that way too, outside the protected clipboard: the family the audit
  of 2026-09-26 closed by removing the `PROCESS_TEXT` queries, reached through another door. Likely
  present since 3.0.0: Compose 1.11 already carries these items (not measured); 3.1.0 hid them by
  crashing first. The activity now sets
  `TextClassifier.NO_OP` on its `TextClassificationManager`, the one Compose reads for every field of
  every window, dialogs and sheets included. Lost: smart selection and the classifier's actions.
  Tested on the real activity, with a control; measured on the release build.
- **The Whisper Tiny model could never be imported**: its SHA-256 in `SttModelCatalogue` matched no file
  ever published. The check itself held — it refused the genuine file. The hash is corrected from the
  file's LFS oid on Hugging Face, cross-checked against the SHA-1 the repository's README lists; the
  file has not changed upstream since 2023. Whisper Base's hash was right.

## v3.1.0 — long press, reading mode, note colours (2026-10-10)

- **Trashing or erasing a vault note needs no key** — the row goes, sealed blob and all. So the long
  press on a note, and the editor's new "Delete permanently", check the vault **at execution, on a fresh
  read of the note**: with its vault closed, the gesture asks for the secret and runs once it is open.
  Proved by sabotage: without the check, the refusal tests fail.
- **A note's colour is stored outside the vault's envelope**, like its tags (in the SQLCipher database).
  The lists show it on a vault note only while its vault is open, and hide it again at the automatic
  lock. The privacy policy now says it, for the tags too.
- **Reading mode** keeps a vault note's protections (FLAG_SECURE, session, automatic lock), opens no
  keyboard, and its rendering is not selectable — no copy path around the protected clipboard.
- **Schema 10**: one nullable column (`color_id`), added by a migration replayed in tests on a Flutter
  base and on a base adopted by 3.0.0; no note or sealed blob changes.
- Reviewed per change by two external models and a three-axis pre-release audit (no Critical, no High;
  one Medium fixed: a gesture waiting for a vault now dies with its unlock sheet).

## v3.0.0 — Kotlin rewrite and full security audit (2026-09-26)

The port was audited before release by a researcher-and-adversarial-panel method: five researchers,
one component and one angle each, then three verifiers per candidate whose job was to refute it.
**No critical and no high finding. 3 medium, 13 low — every one fixed, each with a test and a
negative control** (the defect put back to check that the test catches it). The full report, in
French, is in [`audits/securite-2026-09-26.md`](audits/securite-2026-09-26.md).

The three medium findings:

- **V1** — closing a vault left the decrypted note on screen in the editor. The editor now clears it
  and asks for the secret again.
- **K1** — deleted text, and text moved into a vault, stayed in the full-text index. FTS5 now runs in
  `secure-delete` mode, SQLite with `secure_delete = ON`, and existing indexes are purged once.
- **K4** — before Android 9, a PIN vault's key cannot be bound to the phone's unlock, so the
  five-attempt limit does not hold against a seized phone. No new PIN vault is created there any more;
  an existing one still opens and says so.

## Supported versions

Only the **latest published release** receives security fixes: the app has no network access and
never updates itself, so a fix only ships in a new version.

## Reporting a vulnerability

If you believe you've found a security issue in Notes Tech, please **do not open a public GitHub
issue**. Use GitHub private reporting — the repository's *Security* tab, then *Report a
vulnerability* (https://github.com/gitubpatrice/notes_tech/security/advisories/new) — or email:

📧 **contact@files-tech.com**

Subject: `[SECURITY] Notes Tech — <short summary>`

Include:
- A description of the issue and its potential impact.
- Steps to reproduce (or a proof-of-concept).
- Affected version (Settings → About Notes Tech).
- Your contact for follow-up.

You'll get an acknowledgement within **72 hours**. A coordinated disclosure timeline will be agreed
upon if the issue is confirmed.

## Scope

### In scope
- The app code (`app/src/main/`), including the JNI bridge `app/src/main/cpp/notes_stt_jni.cpp`
- Crypto: database key handling, vault and app lock keys, panic mode irreversibility
- Permission handling (`RECORD_AUDIO`, biometrics)
- File handling: model import, exports, path traversal

### Out of scope
- Issues in third-party code — including the vendored whisper.cpp sources — unless the app's use of
  it creates the issue (please report upstream too).
- Issues requiring a rooted device or pre-existing malware with elevated privileges.
- Social engineering against the user.
- Denial of service through deliberately oversized notes or files.

## Threat model

Notes Tech is designed for people who want **local-only** notes with strong cryptographic guarantees.
Three adversary classes are considered.

### 1. Loss or theft of the phone
- **Confidentiality at rest**: SQLCipher (AES-256) for the database, AES-256-GCM for the notes of a
  vault. The database key is sealed by the Android Keystore (hardware-backed on modern devices).
- A vault adds a second factor (passphrase or PIN) on top of the phone's screen lock; the app lock
  adds one in front of the whole app.

### 2. Coercion (search, "give me your phone", border check)
- **Panic mode**: a confirmed wipe that runs an ordered, deterministic sequence (below).
- **PIN auto-wipe**: 5 failed PIN attempts on a vault delete that vault's key, atomically, resumed at
  the next launch if interrupted.
- **No biometric factor on vault keys** (`setUserAuthenticationRequired(false)`): the PIN is the only
  factor — a finger can be forced onto a sensor. Biometrics exist only for the **app lock**, and they
  are off by default.

### 3. Malware in another app on the same phone
- No `INTERNET` permission: a compromised dependency has no standard network path to send notes.
- No foreground service, no notification, no boot receiver: minimal attack surface.
- `FLAG_SECURE` (on by default) blocks screenshots and the recent-apps preview.
- `allowBackup=false` and `dataExtractionRules` block Android backup and device-transfer copies.
- In a vault note, copying goes through a clipboard entry marked sensitive, cleared after 60 seconds,
  and the keyboard is asked not to learn (`IME_FLAG_NO_PERSONALIZED_LEARNING`).

## Crypto building blocks

- **Argon2id** (RFC 9106, Bouncy Castle): `m = 64 MiB, t = 3, p = 1`, 32-byte output for a passphrase;
  `m = 32 MiB, t = 2` for a vault PIN and for the app lock PIN, whose Keystore keys and attempt limits
  are the main defence.
- **AES-256-GCM** for note content with **AAD = note id**, and for the vault key wrap with
  **AAD = folder id**: an encrypted blob cannot be replayed in another note or folder.
- **Constant-time verifier** to detect a wrong passphrase or PIN without trial-decrypting the notes.
- **Database key (KEK)**: 32 random bytes, sealed by an `AndroidKeyStore` AES-256-GCM key. SQLCipher 4
  (AES-256, HMAC-SHA512).
- **Vault PIN keys**: one `AndroidKeyStore` key per vault, bound to the phone's unlock
  (`setUnlockedDeviceRequired`, Android 9+).
- **App lock**: the PIN goes through Argon2id, then an HMAC-SHA256 key held by the Keystore; five free
  attempts, then delays doubling from 30 seconds up to one hour. The optional biometric unlock uses
  its own Keystore key, usable only through a strong (class 3) biometric in a `CryptoObject`.

## Panic mode — ordered, multi-step

Settings → Panic mode, confirmed by typing the word it asks for (`WIPE` in English). The sequence is deterministic and best-effort: a
failing step does not stop the next ones, it is recorded, and the final screen reports an incomplete
wipe. A journal written before the first step makes an interrupted sequence **resume at the next
launch**.

1. **Secure window** — `FLAG_SECURE` forced on
2. **Dictation** — recording forbidden and the current one abandoned, before anything else
3. **Clipboard** — cleared
4. **Vaults** — every open vault locked, keys erased from memory
5. **Vault PIN keys** — every `vault_pin_*` Keystore key deleted, orphans included
6. **App lock keys** — its PIN verifier key and its biometric key deleted
7. **Database key** — destroyed: from here on the database is noise
8. **Exports** — archives holding the full text of notes erased
9. **Recordings** — dictation recordings erased
10. **Database** — closed, header overwritten (16 MiB), file and sidecars deleted
11. **Voice model** — the imported model deleted
12. **Legacy models** — model files left by versions ≤ 1.1.6
13. **Preferences** — cleared, except `secure_window_enabled`, `db_encrypted_v1` and the panic journal
14. **Cache** — previews, temporary files, library leftovers

## Accepted limits

- **The database key is usable while the phone is locked**, by code running as the app. It is
  deliberately not bound to the phone's unlock: Android deletes such a key when the screen lock is
  removed, which would destroy the database with it. Vaults keep their own secret.
- **A copy of the database key kept by the 2.x versions** (`flutter_secure_storage`) is left in
  place: on Android 12 and later it is what recovers the database when Android has deleted the key
  the 2.x bridge created. Only panic mode removes it.
- **Removing the phone's screen lock deletes the keys of PIN vaults** (Android does this to keys bound
  to the unlock): their notes become unreadable. The mode chooser warns before a PIN vault is
  created; a passphrase vault does not depend on the screen lock.
- **A PIN vault created before Android 9** (by a 2.x version) does not hold its five-attempt limit
  against a seized phone. The app says so on that vault.
- A memory dump of an unlocked, rooted phone during use can reveal plaintext.
- A determined attacker with custom kernel exploits is out of scope.
- `FLAG_SECURE` is on by default but can be turned off in Settings.

## Responsible disclosure

We follow a 90-day disclosure window by default:
1. **Day 0**: your report received.
2. **Day 0-7**: initial triage, severity assigned.
3. **Day 7-60**: fix developed, tested, audited.
4. **Day 60-90**: release with patched version, public CVE if applicable.
5. **Day 90+**: you're free to publish your write-up.

Critical issues (key extraction, full data exfiltration) may be patched faster.

## Checks run before a release

- Unit tests (JVM) and instrumented tests on real phones (Android 10 and 16)
- Android lint, detekt, ktlint
- [`tools/check-manifest-permissions.py`](tools/check-manifest-permissions.py) on the **merged**
  release manifest: no network permission may appear
- Security audit with an adversarial panel for material changes, and external reviews

## Design decisions

- **Database header wipe capped at 16 MiB**: destroying the Keystore key just before already makes the
  whole database unreadable. Overwriting the full file brings nothing on flash storage with
  wear-leveling, where physical blocks no longer match logical ones.
- **No user authentication on vault PIN keys**: the in-app PIN is the vault's only factor; a biometric
  requirement would expose the user to a forced fingerprint, and a biometric-bound key survives a
  reboot.
- **AAD = folder id / note id**: no confusion is possible between distinct cryptographic contexts.
- **No unlocked-device binding on the database key** — see *Accepted limits*.

---

**Source code**: https://github.com/gitubpatrice/notes_tech
**License**: Apache License 2.0
