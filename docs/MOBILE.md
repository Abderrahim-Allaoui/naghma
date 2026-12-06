# Naghma on Android

The phone app lives in `android/`. Same engine as the desktop build (yt-dlp + ffmpeg),
different packaging. 100% free, no key, no ads — same as Windows since v0.1.3.

## What it does today

| | |
|---|---|
| Input | one link or many lines per run (batch) |
| Formats | MP3, M4A, OPUS, FLAC, MP4 (up to 4K) |
| Output | `Music/Naghma/` in the public library (MediaStore), so any player sees it |
| Extras | batch queue, playlists, auto-organize, duplicate detection |
| Ads | none |
| Key | none |
| Languages | English, العربية (RTL), Français |

## Play Store: not for this app

Google Play's Developer Program Policy, *Encouraging Infringement of Copyright*:

> "Streaming apps that allow users to download a local copy of copyrighted content
> without authorization."

A downloader cannot be listed, whatever the store description says. Two honest routes:

1. **Sideload / GitHub (what this build is for).** Ship `Naghma-<version>.apk` on the
   GitHub release next to the Windows zip, plus a "Get it for Android" button on the site.
   F-Droid is also an option later.
2. **A separate Play-safe app.** An *organizer* — reads the MP3s already on the phone,
   fixes tags, fetches cover art, renames to `Artist/Album/01 - Title`, dedupes, exports
   M3U. No downloading, so Play accepts it. Needs a Play account ($25), ID verification,
   and a closed test with 12 testers for 14 days before production.

## Ads: removed

The app shipped with AdMob (banner + rewarded) until v0.1.2. Everything is free now,
so the whole ads stack is gone: no `play-services-ads` dependency, no `APPLICATION_ID`
meta-data, no `AdView`. Do not re-add it before reading Play's sideload ad policy again.

## Build

```powershell
cd android
$env:JAVA_HOME = "C:\Users\abder\.jdks\jbr-17.0.14"   # or your Android Studio jbr
.\gradlew.bat :app:assembleDebug
# -> app\build\outputs\apk\debug\app-debug.apk
```

`local.properties` must point at the SDK (`sdk.dir=C\:\\Users\\abder\\AppData\\Local\\Android\\Sdk`).

Install on a connected phone or the `Pixel_7` emulator:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r app\build\outputs\apk\debug\app-debug.apk
```

Release build (needs a keystore, keep it with the backups):

```powershell
keytool -genkeypair -v -keystore naghma-android.jks -alias naghma -keyalg RSA -keysize 4096 -validity 10000
.\gradlew.bat :app:assembleRelease
```

## Layout

```
android/app/src/main/java/app/naghma/mobile/
  App.java           engine bootstrap (yt-dlp + ffmpeg extract on first run)
  Engine.java        download loop, options, MediaStore publish
  MainActivity.java  UI
```
