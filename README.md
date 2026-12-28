# NSBanner

[![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/about/versions/10)
[![Material You](https://img.shields.io/badge/Material_You-dynamic_colors-6750A4)](https://m3.material.io/)
[![License MIT](https://img.shields.io/badge/license-MIT-green)](LICENSE)
[![No network](https://img.shields.io/badge/network-none-brightgreen)](#privacy)
[![No ads or trackers](https://img.shields.io/badge/ads%20%26%20trackers-none-brightgreen)](#privacy)
[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-shardana23-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/shardana23)

**One switch for Android's system notification pop-ups.**

NSBanner is a small Android app that turns the system **heads-up notification banners** on or off. If you use a Dynamic Island app (for example JamWorks Dynamic Spot), notifications already show up in the island; NSBanner stops the duplicate pop-up at the top without touching the notification itself: it still lands in the status bar, in the notification panel and in your Dynamic Island.

- No notifications posted in the background: NSBanner never shows a persistent notification.
- No network access, no ads, no analytics, no telemetry.
- Follows the system language: **English by default**, Italian on Italian devices (and per-app language on Android 13+).
- Follows the system light/dark theme and, on Android 12+, the Material You wallpaper colors.
- Free and open source (MIT).

## Features

- **One switch** to enable or disable system heads-up banners, applied immediately.
- **State survives reboots**: it is a system setting, no background service or boot receiver required.
- **Quick Settings tile** (Android 10+; in-app "Add to Quick Settings" button on Android 13+) to toggle banners from the quick panel.
- **Test notification** button to check the result right away. NSBanner asks for notification permission only if you press it, and the test disappears when tapped.
- **Guided permission setup**: when the one-time ADB permission is missing, the app explains it, shows the command, copies it with one tap and offers a "Check again" button.
- **Italian and English**, following the system language; per-app language selector on Android 13+.
- **Light and dark theme** with the system palette; **Material You** dynamic colors on Android 12+.
- **Adaptive icon** with a monochrome layer for themed icons on Android 13+.
- **Edge-to-edge** layout on Android 15, scalable to large fonts.
- **Zero unnecessary permissions**: no Internet, no notification listener, no accessibility service, no location.
- **Buy me a coffee**: an optional support button opens [buymeacoffee.com/shardana23](https://buymeacoffee.com/shardana23) in your browser; the app itself has no network access.

## Screenshots

| Light (Italian) | Dark (Italian) | English |
| --- | --- | --- |
| [![NSBanner light theme](docs/screenshots/nsbanner-1.3.0-light.png)](docs/screenshots/nsbanner-1.3.0-light.png) | [![NSBanner dark theme](docs/screenshots/nsbanner-1.3.0-dark.png)](docs/screenshots/nsbanner-1.3.0-dark.png) | [![NSBanner in English](docs/screenshots/nsbanner-1.3.0-english.png)](docs/screenshots/nsbanner-1.3.0-english.png) |

| Permission setup | Quick Settings tile |
| --- | --- |
| [![NSBanner permission panel](docs/screenshots/nsbanner-1.3.0-setup.png)](docs/screenshots/nsbanner-1.3.0-setup.png) | [![NSBanner Quick Settings tile](docs/screenshots/nsbanner-1.3.0-quick-settings.png)](docs/screenshots/nsbanner-1.3.0-quick-settings.png) |

Shown from a Samsung Galaxy A52s 5G (Android 14, One UI 6).

## Who it is for

- You use a Dynamic Island or other notification listener app and see every notification **twice**: once in the island and once as a system banner.
- You want notifications to keep arriving in the status bar and notification panel, just without the pop-up at the top.
- You want a tiny, open-source app with no background process, no ads and no network.
- You do not mind running one ADB command once to grant the permission.

## FAQ

**Does NSBanner show a persistent notification?** No. It never posts notifications on its own. The only notification it can create is the optional "Test notification", which disappears when tapped and is only created when you press the button.

**Does the setting survive a phone restart?** Yes. NSBanner writes the Android global setting `heads_up_notifications_enabled`; the system keeps it across reboots. The app does not need to run in the background, and the one-time ADB permission also persists.

**Does it silence notifications?** No. Sounds, vibration, badges, the notification panel, the lock screen and the Dynamic Island keep working. Only the heads-up pop-up is hidden.

**Will calls and alarms still take over the screen?** Yes. Full-screen intents (calls, alarms) and system dialogs are not heads-up notifications and are not affected.

**Why do I need an ADB command?** Changing a global system setting requires `WRITE_SECURE_SETTINGS`, a development permission that cannot be obtained with a normal install dialog. After `adb shell pm grant ...` the switch works forever until you uninstall the app or revoke the permission.

**Why is NSBanner not on Google Play?** Google Play does not accept apps requesting `WRITE_SECURE_SETTINGS` for normal distribution. NSBanner is published as a signed APK on GitHub Releases.

**Does it work on Android 10 and 11?** Yes. Dynamic colors need Android 12+; older versions use the fixed light/dark palette.

**Does the Quick Settings tile work without opening the app?** Yes, once the permission is granted. If the permission is missing, tapping the tile opens NSBanner to show the setup instructions. The in-app "Add to Quick Settings" button needs Android 13+; on Android 10–12 the tile can be added manually from the Quick Settings edit screen.

**Does NSBanner conflict with Dynamic Island apps?** No. It does not read or modify notifications; it only asks Android not to show the system pop-up.

**Which devices are tested?** Samsung Galaxy A52s 5G (Android 14, One UI 6). The setting is part of AOSP and should work on Android 10+ devices that honor it; some OEM skins may behave differently.

---

## Requirements

- Android 10 (API 29) or later. Tested on Samsung Galaxy A52s 5G, Android 14 / One UI 6.
- A one-time ADB grant from a computer with [Android platform-tools](https://developer.android.com/tools/releases/platform-tools), over USB or wireless debugging.
- Android 12+ for Material You dynamic colors; Android 13+ for the in-app tile button and per-app language; Android 15 edge-to-edge is supported.

## Install

1. Download `NSBanner-1.3.0.apk` from the Releases page.
2. Install it with ADB (or copy it to the phone and open it, allowing installs from that source):

   ```bash
   adb install -r NSBanner-1.3.0.apk
   ```

3. Grant the one-time permission:

   ```bash
   adb shell pm grant io.github.shardana23.nsbanner android.permission.WRITE_SECURE_SETTINGS
   ```

4. Open **NSBanner** and flip the switch.

> **The APK is signed with the project's release key.** Future releases use the same key, so they install as updates. The self-test checks both APK Signature Scheme v2 and v3.

## First run

- Without the ADB permission, the main card is still visible but the switch is disabled. The red panel at the bottom contains the exact command, a **Copy command** button and **Check again**.
- Run the command on your computer, then tap **Check again** (or reopen the app): the panel disappears and the switch becomes active.
- Toggle the switch. On Android 13+ the first **Test notification** asks for notification permission; this is used only to show the test.
- **Add to Quick Settings** (Android 13+) opens the system dialog to place the NSBanner tile in your quick panel. On older versions, add it manually by editing the Quick Settings tiles.

## Usage

- **Main card** — shows the current system state (`Attivi`/`Disattivati`, or `On`/`Off`), the switch and the status pill. The state also updates if the setting is changed by ADB or the Quick Settings tile.
- **Quick actions** — *Test notification* sends a temporary high-priority notification so you can see a heads-up banner when banners are on (and a silent entry in the panel when they are off). *Add to Quick Settings* adds the tile.
- **Permission panel** — only shown when the permission is missing; copy the command, run it, then check again.
- **Quick Settings tile** — label `Banner`/`Banners` with subtitle `Attivi`/`Disattivati` (or `On`/`Off`). Tap to toggle.
- **What changes** — a short explanation of what stays untouched.

## Privacy

NSBanner is built to need as little as possible:

- **No `INTERNET` permission.** There is no networking code at all: no ads, no analytics, no telemetry, no update checker.
- **No notification listener and no accessibility service.** NSBanner cannot read your notifications.
- **Only two permissions are declared:**
  - `WRITE_SECURE_SETTINGS` — to write `heads_up_notifications_enabled`; granted once over ADB.
  - `POST_NOTIFICATIONS` — only for the optional Test notification button. If you never press it, NSBanner still works. The test channel is created only on first use.
- **No storage, no accounts, no history.** The only thing the app changes is the system setting; it stores nothing itself.
- **Support link.** The "Buy me a coffee" button only asks Android to open `https://buymeacoffee.com/shardana23` in your browser. NSBanner itself has no `INTERNET` permission and sends nothing.
- **No background services, no boot receiver.** After a reboot Android keeps the setting and NSBanner does nothing until you open it or tap its tile.

## How it works

Android stores the heads-up setting in `Settings.Global.HEADS_UP_NOTIFICATIONS_ENABLED` (hidden constant, key `heads_up_notifications_enabled`):

- `1` — the system shows heads-up banners (switch **on**).
- `0` — the system suppresses heads-up banners (switch **off**).

The app reads the value, changes it with `Settings.Global.putInt` and watches it with a `ContentObserver`, so the UI stays in sync when the value changes outside the app. SystemUI reads the same setting the next time a notification arrives; no app process needs to stay alive.

The **Test notification** posts a notification on a high-importance channel (`IMPORTANCE_HIGH`) from NSBanner itself, which is the standard way to produce a heads-up banner. With banners off, the notification is still delivered to the panel but no pop-up is shown; the toast explains this.

The **Quick Settings tile** is a `TileService` that toggles the same setting. The **in-app add button** uses `StatusBarManager.requestAddTileService` on Android 13+.

The UI uses Android framework resources only: `values/strings.xml` (English default), `values-it/strings.xml` (Italian), `values-night/` for dark mode, and `values-v31/` + `values-night-v31/` for the `@android:color/system_accent1_*` / `system_neutral1_*` Material You palette. No AndroidX or third-party libraries are used.

## Known limitations

- It changes **heads-up pop-ups only**. Status bar icons, notification panel entries, lock-screen notifications, sounds, vibration, Do Not Disturb and third-party notification listeners (Dynamic Island apps) are not touched.
- **Full-screen intents** (incoming calls, alarms) and some OEM system dialogs are not heads-up notifications and are not affected.
- The switch needs the **one-time ADB permission**. If you uninstall the app or run `pm revoke io.github.shardana23.nsbanner android.permission.WRITE_SECURE_SETTINGS`, grant it again.
- **OEM skins** that ignore or override the AOSP global setting are not supported (only Samsung One UI 6 on Android 14 was tested on real hardware).
- **Material You colors** need Android 12+; Android 10–11 use the built-in blue palette with light/dark variants.
- The **"Add to Quick Settings" button** needs Android 13+; the tile itself is available from Android 10 by editing the quick panel manually.
- **Not on Google Play** because of `WRITE_SECURE_SETTINGS`.
- The **test notification** needs NSBanner's notification permission on Android 13+; if notifications are blocked for NSBanner, the test will not appear (the app shows a toast).

## Command line

Useful commands if you prefer ADB over the app UI:

```bash
# Read the current value (1 = banners on, 0 = banners off)
adb shell settings get global heads_up_notifications_enabled

# Turn system banners off / on
adb shell settings put global heads_up_notifications_enabled 0
adb shell settings put global heads_up_notifications_enabled 1

# Grant or revoke the one-time permission
adb shell pm grant io.github.shardana23.nsbanner android.permission.WRITE_SECURE_SETTINGS
adb shell pm revoke io.github.shardana23.nsbanner android.permission.WRITE_SECURE_SETTINGS

# Open NSBanner
adb shell am start -n io.github.shardana23.nsbanner/.MainActivity
```

The app keeps its switch in sync with values changed this way.

## Build from source

No Gradle and no Android Studio are required: the build uses only the Android SDK build-tools and platform jar, through `build.sh`.

Requirements: JDK 11+ (JDK 17 recommended) and Android SDK packages `platforms;android-35` and `build-tools;35.0.0`. By default the SDK is looked up in `$ANDROID_SDK_ROOT`, `$ANDROID_HOME` or `~/.local/share/android-sdk`.

```bash
git clone https://github.com/Shardana23/NSBanner.git
cd NSBanner
./build.sh
```

The script:

- compiles resources with `aapt2` and links the manifest;
- compiles the Java sources and dexes them with `d8`;
- aligns and signs the APK with **v2 + v3** signatures;
- runs `scripts/selftest.sh`, which checks package name, version, min/target SDK, permissions (including **no INTERNET**), locales, localeConfig, Quick Settings service and both signatures.

The signed APK is written to `NSBanner-1.3.0.apk`.

**Signing key:** the first build creates a local key at `~/.config/nsbanner/release.keystore` and stores its password in `release.keystore.pass` (mode 0600). Both are ignored by git. You can override them with `NSBANNER_KEYSTORE`, `NSBANNER_KEYSTORE_PASS`, `NSBANNER_KEY_PASS` and `NSBANNER_KEY_ALIAS`.

**Selective self-test:**

```bash
./scripts/selftest.sh NSBanner-1.3.0.apk
```

**GitHub Actions:** every push and pull request runs `.github/workflows/android.yml`, builds the APK and uploads it as artifact. Pushing a tag like `v1.3.0` publishes a GitHub Release. Configure the repository secrets `NSBANNER_KEYSTORE_BASE64`, `NSBANNER_KEYSTORE_PASS` and (optionally) `NSBANNER_KEY_ALIAS` with your release keystore:

```bash
base64 < ~/.config/nsbanner/release.keystore | pbcopy   # macOS
```

Repository layout:

```
AndroidManifest.xml              manifest: activity, tile service, permissions, locales
src/io/github/shardana23/nsbanner/
  MainActivity.java              UI, permission flow, test notification, edge-to-edge insets
  BannerTileService.java         Quick Settings tile
  SettingsRepository.java        read/write the global setting
res/                             layouts, drawables, strings (en/it), colors/themes, locales_config
scripts/selftest.sh              APK verification
build.sh                         SDK-only build script
.github/workflows/android.yml    CI build + tagged releases
.github/FUNDING.yml              GitHub Sponsor button (Buy Me a Coffee)
docs/screenshots/                README screenshots
```

## Uninstall

Uninstalling NSBanner does **not** reset the setting; the last chosen state stays active. Uninstall normally from Android settings or with `adb uninstall io.github.shardana23.nsbanner`. To restore the Android default (banners on), run:

```bash
adb shell settings put global heads_up_notifications_enabled 1
```

## Support

NSBanner is free, open source and has no ads or tracking. If it saves you from duplicate notifications and you want to support its development, you can buy me a coffee:

[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-shardana23-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/shardana23)

Thank you!

## License

MIT. See [LICENSE](LICENSE).

---

# Italiano

[![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com/about/versions/10)
[![Material You](https://img.shields.io/badge/Material_You-dynamic_colors-6750A4)](https://m3.material.io/)
[![Licenza MIT](https://img.shields.io/badge/licenza-MIT-green)](LICENSE)
[![Nessuna rete](https://img.shields.io/badge/rete-nessuna-brightgreen)](#privacy-1)
[![Niente pubblicità](https://img.shields.io/badge/pubblicit%C3%A0%20e%20tracker-nessuno-brightgreen)](#privacy-1)
[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-shardana23-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/shardana23)

**Un interruttore per i pop-up di notifica di Android.**

NSBanner è una piccola app Android che attiva o disattiva i **banner heads-up di sistema** (i pop-up in alto quando arriva una notifica). Se usi un'app Dynamic Island (per esempio JamWorks Dynamic Spot), le notifiche arrivano già nell'isola: NSBanner elimina il doppione in alto senza toccare la notifica, che continua ad arrivare nella barra di stato, nel pannello notifiche e nella tua Dynamic Island.

- Nessuna notifica mostrata in background: NSBanner non lascia mai una notifica fissa.
- Nessun accesso alla rete, nessuna pubblicità, nessuna analisi, nessuna telemetria.
- Segue la lingua di sistema: **inglese di default**, italiano sui telefoni in italiano (e lingua per-app su Android 13+).
- Segue il tema chiaro/scuro di sistema e, su Android 12+, i colori dinamici Material You dello sfondo.
- Gratis e open source (MIT).

## Funzioni

- **Un solo interruttore** per attivare o disattivare i banner heads-up, applicato subito.
- **Lo stato sopravvive ai riavvii**: è un'impostazione di sistema, non servono servizi in background o receiver di avvio.
- **Tile Quick Settings** (Android 10+; pulsante "Aggiungi al pannello rapido" nell'app da Android 13+) per cambiare stato dal pannello rapido.
- **Notifica di prova** per verificare subito l'effetto. NSBanner chiede il permesso notifiche solo se la premi, e la prova sparisce al tocco.
- **Configurazione permesso guidata**: se manca il permesso ADB una tantum, l'app lo spiega, mostra il comando, lo copia con un tocco e offre **Verifica**.
- **Italiano e inglese**, seguendo la lingua di sistema; scelta lingua per-app su Android 13+.
- **Tema chiaro e scuro** con la palette di sistema; **colori dinamici Material You** su Android 12+.
- **Icona adattiva** con livello monocromatico per le icone a tema di Android 13+.
- **Edge-to-edge** su Android 15, leggibile anche con font grandi.
- **Zero permessi inutili**: niente Internet, nessun notification listener, nessun servizio di accessibilità, nessuna posizione.
- **Offri un caffè**: un pulsante facoltativo apre [buymeacoffee.com/shardana23](https://buymeacoffee.com/shardana23) nel browser; l'app non ha accesso alla rete.

## Screenshot

| Chiaro (italiano) | Scuro (italiano) | Inglese |
| --- | --- | --- |
| [![NSBanner tema chiaro](docs/screenshots/nsbanner-1.3.0-light.png)](docs/screenshots/nsbanner-1.3.0-light.png) | [![NSBanner tema scuro](docs/screenshots/nsbanner-1.3.0-dark.png)](docs/screenshots/nsbanner-1.3.0-dark.png) | [![NSBanner in inglese](docs/screenshots/nsbanner-1.3.0-english.png)](docs/screenshots/nsbanner-1.3.0-english.png) |

| Permesso | Tile Quick Settings |
| --- | --- |
| [![Pannello permesso NSBanner](docs/screenshots/nsbanner-1.3.0-setup.png)](docs/screenshots/nsbanner-1.3.0-setup.png) | [![Tile Quick Settings NSBanner](docs/screenshots/nsbanner-1.3.0-quick-settings.png)](docs/screenshots/nsbanner-1.3.0-quick-settings.png) |

Catturati da un Samsung Galaxy A52s 5G (Android 14, One UI 6).

## Per chi è

- Usi un'app Dynamic Island o un'altra app che ascolta le notifiche e vedi ogni notifica **due volte**: nell'isola e come banner di sistema.
- Vuoi che le notifiche continuino ad arrivare nella barra di stato e nel pannello, ma senza il pop-up in alto.
- Cerchi un'app piccola, open source, senza processi in background, senza pubblicità e senza rete.
- Non ti dispiace eseguire una volta un comando ADB per concedere il permesso.

## Domande frequenti

**NSBanner mostra una notifica fissa?** No. Non pubblica notifiche da solo. L'unica notifica che può creare è la "Notifica di prova" facoltativa, che sparisce al tocco e nasce solo se premi il pulsante.

**L'impostazione sopravvive al riavvio del telefono?** Sì. NSBanner scrive l'impostazione globale Android `heads_up_notifications_enabled`; il sistema la conserva tra i riavvii. L'app non deve girare in background e anche il permesso ADB concesso una volta resta valido.

**Disattiva l'audio delle notifiche?** No. Suoni, vibrazione, badge, pannello notifiche, lockscreen e Dynamic Island continuano a funzionare. Spari(sce) solo il pop-up in alto.

**Chiamate e sveglie continuano a occupare lo schermo?** Sì. Le notifiche a schermo intero (chiamate, sveglie) e i dialoghi di sistema non sono banner heads-up e non vengono toccati.

**Perché serve un comando ADB?** Per cambiare un'impostazione globale di sistema serve `WRITE_SECURE_SETTINGS`, un permesso di sviluppo che non si ottiene con una normale finestra di installazione. Dopo `adb shell pm grant ...` l'interruttore funziona per sempre finché non disinstalli l'app o revochi il permesso.

**Perché NSBanner non è sul Play Store?** Google Play non accetta app normali che richiedono `WRITE_SECURE_SETTINGS`. NSBanner è distribuita come APK firmato su GitHub Releases.

**Funziona su Android 10 e 11?** Sì. I colori dinamici richiedono Android 12+; le versioni precedenti usano la palette fissa chiara/scura.

**Il tile Quick Settings funziona senza aprire l'app?** Sì, dopo aver concesso il permesso. Se il permesso manca, toccando il tile si apre NSBanner con le istruzioni. Il pulsante "Aggiungi al pannello rapido" nell'app richiede Android 13+; su Android 10–12 il tile si aggiunge a mano dalla modifica del pannello rapido.

**NSBanner va in conflitto con le app Dynamic Island?** No. Non legge e non modifica le notifiche; chiede solo ad Android di non mostrare il pop-up di sistema.

**Su quali dispositivi è stato provato?** Samsung Galaxy A52s 5G (Android 14, One UI 6). L'impostazione fa parte di AOSP e dovrebbe funzionare su Android 10+ che la rispettano; alcune interfacce di produttori diversi potrebbero comportarsi diversamente.

---

## Requisiti

- Android 10 (API 29) o successivo. Provato su Samsung Galaxy A52s 5G, Android 14 / One UI 6.
- Un permesso ADB una tantum da un computer con [Android platform-tools](https://developer.android.com/tools/releases/platform-tools), via USB o Debug wireless.
- Android 12+ per i colori dinamici Material You; Android 13+ per il pulsante tile e la lingua per-app; supportato edge-to-edge di Android 15.

## Installazione

1. Scarica `NSBanner-1.3.0.apk` dalla pagina Releases.
2. Installala con ADB (oppure copiala sul telefono e aprilo, consentendo l'installazione da quella sorgente):

   ```bash
   adb install -r NSBanner-1.3.0.apk
   ```

3. Concedi il permesso una tantum:

   ```bash
   adb shell pm grant io.github.shardana23.nsbanner android.permission.WRITE_SECURE_SETTINGS
   ```

4. Apri **NSBanner** e sposta l'interruttore.

> **L'APK è firmato con la chiave di release del progetto.** Le versioni future usano la stessa chiave, quindi si installano come aggiornamento. Il self-test controlla sia APK Signature Scheme v2 sia v3.

## Primo avvio

- Senza il permesso ADB la scheda principale è visibile ma l'interruttore è disabilitato. Il pannello rosso in basso contiene il comando esatto, **Copia comando** e **Verifica**.
- Esegui il comando sul computer, poi tocca **Verifica** (o riapri l'app): il pannello sparisce e l'interruttore si attiva.
- Sposta l'interruttore. Su Android 13+ la prima **Notifica di prova** chiede il permesso notifiche; serve solo a mostrare la prova.
- **Aggiungi al pannello rapido** (Android 13+) apre la finestra di sistema per mettere il tile di NSBanner nel pannello rapido. Su versioni precedenti aggiungilo a mano modificando i tile Quick Settings.

## Uso

- **Scheda principale** — mostra lo stato attuale (`Attivi`/`Disattivati`), l'interruttore e la pillola di stato. Lo stato si aggiorna anche se l'impostazione viene cambiata da ADB o dal tile Quick Settings.
- **Azioni rapide** — *Notifica di prova* invia una notifica temporanea ad alta priorità: con i banner attivi vedi il pop-up, con i banner disattivati resta solo nel pannello. *Aggiungi al pannello rapido* aggiunge il tile.
- **Pannello permesso** — visibile solo senza permesso; copia il comando, eseguilo, poi verifica.
- **Tile Quick Settings** — etichetta `Banner`/`Banners` con sottotitolo `Attivi`/`Disattivati` (o `On`/`Off`). Toccalo per cambiare stato.
- **Cosa cambia** — breve spiegazione di cosa resta intatto.

## Privacy

NSBanner è progettata per chiedere il minimo indispensabile:

- **Nessun permesso `INTERNET`.** Non c'è codice di rete: niente pubblicità, analisi, telemetria o controllo aggiornamenti.
- **Nessun notification listener e nessun servizio di accessibilità.** NSBanner non può leggere le tue notifiche.
- **Solo due permessi dichiarati:**
  - `WRITE_SECURE_SETTINGS` — per scrivere `heads_up_notifications_enabled`; concesso una volta via ADB.
  - `POST_NOTIFICATIONS` — solo per il pulsante facoltativo Notifica di prova. Se non lo premi, NSBanner funziona comunque. Il canale di prova viene creato solo al primo uso.
- **Nessuno storage, nessun account, nessuna cronologia.** L'unica cosa modificata è l'impostazione di sistema; l'app non salva nulla di proprio.
- **Link di supporto.** Il pulsante "Offri un caffè" chiede solo ad Android di aprire `https://buymeacoffee.com/shardana23` nel browser. NSBanner non ha il permesso `INTERNET` e non invia nulla.
- **Nessun servizio in background, nessun receiver di avvio.** Dopo un riavvio Android conserva l'impostazione e NSBanner non fa nulla finché non apri l'app o tocchi il tile.

## Come funziona

Android conserva l'impostazione dei banner in `Settings.Global.HEADS_UP_NOTIFICATIONS_ENABLED` (costante nascosta, chiave `heads_up_notifications_enabled`):

- `1` — il sistema mostra i banner heads-up (interruttore **attivo**).
- `0` — il sistema sopprime i banner heads-up (interruttore **disattivato**).

L'app legge il valore, lo modifica con `Settings.Global.putInt` e lo osserva con un `ContentObserver`, così l'interfaccia resta sincronizzata anche quando il valore cambia da fuori. SystemUI legge la stessa impostazione alla notifica successiva; nessun processo dell'app deve restare vivo.

La **Notifica di prova** pubblica una notifica su un canale ad alta importanza (`IMPORTANCE_HIGH`) dalla stessa NSBanner, il modo standard per ottenere un banner heads-up. Con i banner disattivati la notifica arriva comunque nel pannello ma non appare il pop-up; il messaggio toast lo spiega.

Il **tile Quick Settings** è un `TileService` che cambia la stessa impostazione. Il **pulsante nell'app** usa `StatusBarManager.requestAddTileService` da Android 13+.

L'interfaccia usa solo risorse del framework Android: `values/strings.xml` (inglese di default), `values-it/strings.xml` (italiano), `values-night/` per il tema scuro e `values-v31/` + `values-night-v31/` per la palette Material You `@android:color/system_accent1_*` / `system_neutral1_*`. Nessuna AndroidX e nessuna libreria di terze parti.

## Limiti noti

- Cambia **solo i pop-up heads-up**. Icone nella barra di stato, voci nel pannello notifiche, notifiche sulla lockscreen, suoni, vibrazione, Non disturbare e notification listener di terze parti (app Dynamic Island) non vengono toccati.
- Le **notifiche a schermo intero** (chiamate in arrivo, sveglie) e alcuni dialoghi di sistema del produttore non sono heads-up e non vengono influenzati.
- L'interruttore richiede il **permesso ADB una tantum**. Se disinstalli l'app o esegui `pm revoke io.github.shardana23.nsbanner android.permission.WRITE_SECURE_SETTINGS`, va concesso di nuovo.
- Le **interfacce dei produttori** che ignorano o sovrascrivono l'impostazione globale AOSP non sono supportate (su hardware reale è stato provato solo Samsung One UI 6 su Android 14).
- I **colori Material You** richiedono Android 12+; Android 10–11 usano la palette blu integrata con variante chiara/scura.
- Il **pulsante "Aggiungi al pannello rapido"** richiede Android 13+; il tile è comunque disponibile da Android 10 modificando manualmente il pannello rapido.
- **Non è sul Google Play Store** per via di `WRITE_SECURE_SETTINGS`.
- La **notifica di prova** richiede il permesso notifiche di NSBanner su Android 13+; se le notifiche di NSBanner sono bloccate, la prova non appare (l'app mostra un toast).

## Riga di comando

Comandi utili se preferisci ADB all'interfaccia dell'app:

```bash
# Leggi il valore attuale (1 = banner attivi, 0 = banner disattivati)
adb shell settings get global heads_up_notifications_enabled

# Disattiva / riattiva i banner di sistema
adb shell settings put global heads_up_notifications_enabled 0
adb shell settings put global heads_up_notifications_enabled 1

# Concedi o revoca il permesso una tantum
adb shell pm grant io.github.shardana23.nsbanner android.permission.WRITE_SECURE_SETTINGS
adb shell pm revoke io.github.shardana23.nsbanner android.permission.WRITE_SECURE_SETTINGS

# Apri NSBanner
adb shell am start -n io.github.shardana23.nsbanner/.MainActivity
```

L'interruttore dell'app resta sincronizzato anche con i valori cambiati così.

## Compilare dai sorgenti

Non servono Gradle né Android Studio: la build usa solo build-tools e platform jar dell'SDK Android tramite `build.sh`.

Requisiti: JDK 11+ (consigliato JDK 17) e i pacchetti SDK `platforms;android-35` e `build-tools;35.0.0`. Di default l'SDK viene cercato in `$ANDROID_SDK_ROOT`, `$ANDROID_HOME` o `~/.local/share/android-sdk`.

```bash
git clone https://github.com/Shardana23/NSBanner.git
cd NSBanner
./build.sh
```

Lo script:

- compila le risorse con `aapt2` e collega il manifest;
- compila i sorgenti Java e li converte in dex con `d8`;
- allinea e firma l'APK con firme **v2 + v3**;
- esegue `scripts/selftest.sh`, che verifica nome pacchetto, versione, SDK minimo/target, permessi (incluso **niente INTERNET**), lingue, localeConfig, servizio Quick Settings e entrambe le firme.

L'APK firmato viene creato in `NSBanner-1.3.0.apk`.

**Chiave di firma:** la prima build crea una chiave locale in `~/.config/nsbanner/release.keystore` e salva la password in `release.keystore.pass` (permessi 0600). Entrambi sono ignorati da git. Puoi sovrascriverli con `NSBANNER_KEYSTORE`, `NSBANNER_KEYSTORE_PASS`, `NSBANNER_KEY_PASS` e `NSBANNER_KEY_ALIAS`.

**Self-test singolo:**

```bash
./scripts/selftest.sh NSBanner-1.3.0.apk
```

**GitHub Actions:** ogni push e pull request esegue `.github/workflows/android.yml`, compila l'APK e lo carica come artifact. Il push di un tag tipo `v1.3.0` pubblica una GitHub Release. Configura i secret del repository `NSBANNER_KEYSTORE_BASE64`, `NSBANNER_KEYSTORE_PASS` e (opzionale) `NSBANNER_KEY_ALIAS` con la tua chiave di release:

```bash
base64 < ~/.config/nsbanner/release.keystore | pbcopy   # macOS
```

Struttura del repository:

```
AndroidManifest.xml              manifest: activity, tile service, permessi, lingue
src/io/github/shardana23/nsbanner/
  MainActivity.java              UI, flusso permesso, notifica di prova, insets edge-to-edge
  BannerTileService.java         tile Quick Settings
  SettingsRepository.java        lettura/scrittura dell'impostazione globale
res/                             layout, drawable, stringhe (en/it), colori/temi, locales_config
scripts/selftest.sh              verifica APK
build.sh                         build senza Gradle, solo SDK
.github/workflows/android.yml    build CI + release su tag
.github/FUNDING.yml              pulsante Sponsor su GitHub (Buy Me a Coffee)
docs/screenshots/                screenshot del README
```

## Disinstallazione

Disinstallare NSBanner **non** azzera l'impostazione: l'ultimo stato scelto resta attivo. Disinstalla normalmente dalle impostazioni Android oppure con `adb uninstall io.github.shardana23.nsbanner`. Per riportare Android allo stato predefinito (banner attivi):

```bash
adb shell settings put global heads_up_notifications_enabled 1
```

## Sostieni il progetto

NSBanner è gratuita, open source e senza pubblicità né tracciamento. Se ti evita le notifiche duplicate e vuoi sostenere lo sviluppo, puoi offrirmi un caffè:

[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-shardana23-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/shardana23)

Grazie!

## Licenza

MIT. Vedi [LICENSE](LICENSE).
