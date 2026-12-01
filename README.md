# ADB WiFi QS Switcher

A tiny Android app that adds a **Quick Settings tile** and a **home screen shortcut**
to switch **Wireless debugging** on or off — no root required.

- ~12 KB APK, zero third-party dependencies (Android framework only)
- No internet permission, no analytics, no ads
- Tile toggles instantly from the panel (Android 13+), plus an app activity for the home screen
- Package: `com.ziachi.adbtile`

## How it works

Android 11+ stores the Wireless debugging state in a global setting:

```
adb shell settings get global adb_wifi_enabled    # 1 = on, 0 = off
adb shell settings put global adb_wifi_enabled 1
```

Android's `AdbDebuggingManager` observes that setting, so writing `0`/`1`
effectively starts/stops the wireless ADB server — the same switch you see in
Developer options.

To allow the app to write that setting, `WRITE_SECURE_SETTINGS` must be granted
once over adb:

```
adb shell pm grant com.ziachi.adbtile android.permission.WRITE_SECURE_SETTINGS
```

## Requirements

- Android 11+ (wireless debugging / `adb_wifi_enabled`)
- Android SDK `build-tools;34.0.0` and `platforms;android-34` (build only)
- JDK 11+ (build only)

## Install

Download `adbtile.apk` from the [latest release](../../releases/latest), then:

```
adb install -r adbtile.apk
adb shell pm grant com.ziachi.adbtile android.permission.WRITE_SECURE_SETTINGS
```

Then swipe down the notification panel → edit (pencil) → find **ADB WiFi** and add the tile.
The **ADB WiFi QS Switcher** icon can also be dragged to the home screen.

## Build

```
.\build.ps1                    # outputs adbtile.apk
.\build.ps1 -Install           # build + adb install + grant permission
.\build.ps1 -Install -Adb path\to\adb.exe
```

No Gradle: the script calls the SDK tools directly (aapt2, javac, d8, zipalign,
apksigner). A `debug.keystore` is generated on first build and is ignored by git.

## Project structure

```
AndroidManifest.xml                        manifest (minSdk 26, target 34)
res/drawable/ic_tile.xml                   vector icon
res/values/strings.xml                     app + tile labels
src/com/ziachi/adbtile/AdbWifi.java        read/write the setting
src/com/ziachi/adbtile/AdbTileService.java Quick Settings tile
src/com/ziachi/adbtile/ToggleActivity.java UI + home screen shortcut
build.ps1                                  manual build script
```

## Caveats

- Turning Wireless debugging **off also kills the current adb connection**.
  Turn it back on from the tile on the phone.
- While Wireless debugging is enabled, Android shows a system notification
  ("Wireless debugging connected"). That notification channel is protected and
  cannot be disabled without root — turn Wireless debugging off when unused.
- After re-enabling, the adb port changes; use mDNS discovery
  (`adb mdns services`) or re-pair from the Wireless debugging screen.
- Toggling a global setting may behave differently on heavily customized OEM
  ROMs — test before relying on it.

## Security

- `WRITE_SECURE_SETTINGS` is a powerful permission. This app writes exactly one
  key (`adb_wifi_enabled`); the source is small enough to audit in a few minutes.
- The provided APK is signed with a **debug keystore** — fine for sideloading,
  not intended for the Play Store.

## License

MIT — see [LICENSE](LICENSE).
