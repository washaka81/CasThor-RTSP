# CasThor RTSP 🦫⚡

**CasThor RTSP 1.0.3 (Security Edition)** turns an Android phone or tablet into a self-hosted RTSP surveillance camera. It publishes one H.264/H.265 video track and one AAC audio track, with no cloud account, ads, telemetry or vendor services.

## 📌 Estado operativo

- **Release actual:** `1.0.3` (`versionCode 7`), tag `v1.0.3`, commit `d70984a0` — publicado en GitHub; la metadata de F-Droid compila el commit `57ac7e5` (parches directos y tres capturas editadas, misma versión 1.0.3/7).
- **F-Droid:** MR `!52694` abierto, `mergeable`, sin conflictos y con pipeline vigente (`3248027560`, `success`) del commit de metadata `0dd3e90` / app `57ac7e5`; etiquetas `New App`, `review-requested`. Retest automático del 2026-12-27: los 6 hallazgos previos resueltos; **bug nuevo «Stop stream» corregido localmente** (`ddcc23b`, verificado en Moto G85 5G Android 16) y **pendiente de publicar** (release 1.0.4/8, push, metadata del fork y re-test). Pendiente además prueba funcional y merge por un maintainer.
- **Verificación al cierre:** `assembleDebug` + `lintDebug` correctos; `assembleRelease` estilo F-Droid (`-Duser.home` aislado sin keystore) correcto → `app-release-unsigned.apk`; fix probado en dispositivo real (Stop stream en notificación → START → Home: notificación y servicio foreground persisten, `ffprobe` confirma vídeo H.264 1080×1920 y audio AAC); política F-Droid explícita en `AGENTS.md` y `docs/F-DROID.md`.
- **Pendientes no bloqueantes:** validación térmica/2K/FPS en hardware; H.265 en retrato y crashes de cierre atribuidos al emulador; `srclibs` y reproducible builds explicados en el MR.

## 📚 Documentación

- [`docs/F-DROID.md`](docs/F-DROID.md) — estado del MR, historial de revisión y cómo actualizarlo.
- [`docs/PROTOCOLO-CIERRE-SESION.md`](docs/PROTOCOLO-CIERRE-SESION.md) — protocolo de cierre de sesión del proyecto.
- [`docs/001-cierre-sesion-2026-12-25.md`](docs/001-cierre-sesion-2026-12-25.md) — acta de cierre de la sesión de release 1.0.3.
- [`docs/002-cierre-sesion-2026-12-25.md`](docs/002-cierre-sesion-2026-12-25.md) — acta de la sesión de parches directos de F-Droid tras el comentario de linsui.
- [`docs/003-cierre-sesion-2026-12-25.md`](docs/003-cierre-sesion-2026-12-25.md) — acta de la sesión de capturas reales editadas para privacidad y actualización del MR.
- [`docs/004-cierre-sesion-2026-12-27.md`](docs/004-cierre-sesion-2026-12-27.md) — acta de la sesión de políticas F-Droid explícitas y revisión de mensajes de GitLab (retest con bug nuevo pendiente).
- [`docs/005-cierre-sesion-2026-12-27.md`](docs/005-cierre-sesion-2026-12-27.md) — acta de la corrección del bug «Stop stream» en la notificación y verificación en dispositivo.
- [`CHANGELOG.md`](CHANGELOG.md) — cambios por versión.
- [`AGENTS.md`](AGENTS.md) — comandos, arquitectura y reglas para agentes.
- [`avances.txt`](avances.txt) — resumen operativo en texto plano.

## 🚀 Features

* **Background Streaming:** keeps the RTSP stream running when the app is hidden or the screen is off. The foreground notification includes a **Stop stream** action.
* **Security Profile Streaming:** 1-second GOP for fast recovery after packet loss.
* **On-Screen Display:** HUD with the live RTSP URL and current IP, ready for VLC, OBS Studio or an NVR. Every request path (for example `/stream` or `/live`) resolves to the same single stream.
* **Portrait and Landscape:** the stream is encoded as landscape video (for example `1920x1080`) or portrait video (for example `1080x1920`) depending on the device orientation when streaming starts. Orientation is locked while streaming.
* **True Edge-to-Edge UI:** immersive landscape mode using `FLAG_LAYOUT_NO_LIMITS` without black bars.
* **Stealth Mode / Dimmer:** one-tap screen brightness reduction (5%) to save battery and reduce visibility during continuous recording.
* **High-Quality Audio:** 44.1 kHz / 128 kbps AAC with echo cancellation and noise suppression, plus hardware/UI mute control.
* **Persistent Configuration:** remembers resolution, FPS and port across sessions. Credentials are deliberately **not** stored.
* **Credential Safety:** RTSP credentials are held in memory only and never written to disk; `android:allowBackup="false"` blocks ADB backup extraction, and credential fields are excluded from Android saved state.
* **Safe Authentication:** authentication requires both user and password. If only one field is filled, the app refuses to start the stream and shows a warning.

## 📱 Requirements

* Android 7.0 (API 24) or higher, `targetSdk 34` / `compileSdk 34`
* Camera with hardware video encoding support and microphone
* Local network connectivity (WiFi or mobile data)
* Build environment: JDK 17, Android SDK Platform 34 and Build-Tools 34.0.0, Gradle wrapper 8.7

## 🛠️ Build and Verification

```bash
# Debug build
./gradlew assembleDebug

# Android lint
./gradlew lintDebug

# Release build with R8; signingConfig is applied only when a keystore is configured
# (~/.android/keystore.properties or KEYSTORE_* env). Without it, the output is
# app-release-unsigned.apk, matching the F-Droid build.
./gradlew assembleRelease
```

`build.gradle` includes `mavenLocal()` before JitPack. For F-Droid-style source builds, apply `fdroid/patches/rootencoder.patch` and `fdroid/patches/rtsp-server.patch` to the tagged srclib clones and publish them to Maven Local (the metadata `prebuild` does this); the app resolves those local artifacts first and falls back to JitPack on normal checkouts.

The project is 100% Java (no Kotlin source files). Dependencies are declared in `app/build.gradle`: AndroidX AppCompat 1.7.0, Material 1.12.0, ConstraintLayout 2.2.0, RootEncoder 2.7.2 and RTSP-Server 1.4.1.

For local builds, point `local.properties` (gitignored) to your SDK:

```properties
sdk.dir=/path/to/android-sdk
```

### Release Signing

To build a locally signed release, configure `~/.android/keystore.properties` or the `KEYSTORE_*` environment variables used by `app/build.gradle`. Never commit keystores or passwords.

## 📡 Usage (VLC / NVR)

1. Install the app and grant camera and microphone permissions.
2. Choose resolution, FPS, port and optional credentials.
3. Press **START STREAM** and open the displayed URL in VLC, OBS Studio or an NVR:

```
rtsp://[user]:[pass]@[ip]:[port]/stream
```

Example: `rtsp://admin:1234@192.168.1.100:8554/stream`

If both user and password are empty, the stream is published without authentication. If only one of them is filled, the app refuses to start. When streaming, the foreground notification stays available with **Stop stream**.

## 🛡️ Privacy and Security

* No network traffic other than the RTSP server itself.
* No ads, analytics, telemetry, Google Play Services, Firebase or third-party tracker libraries.
* RTSP credentials are never persisted; legacy `last_pass`/`last_user` entries are removed on upgrade.
* Unused permissions (`WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`) were removed in 1.0.3. The app requests only Internet, camera, microphone, notifications and the foreground-service camera/microphone permissions.

## 📦 F-Droid

The app is submitted for inclusion in F-Droid (application ID `com.casthor`). Current metadata is in `metadata/com.casthor.yml` and released as version `1.0.3` (`versionCode 7`).

* Merge Request: <https://gitlab.com/fdroid/fdroiddata/-/merge_requests/52694>
* Pipeline actual: <https://gitlab.com/washaka81/fdroiddata/-/pipelines/3248027560>
* Inclusion notes: [`docs/F-DROID.md`](docs/F-DROID.md)

## 📁 Project Structure

* `app/src/main/java/com/casthor/ui/MainActivity.java` — UI, permissions, preview surface lifecycle, auth validation and settings
* `app/src/main/java/com/casthor/server/RtspServerService.java` — foreground service, `RtspServerStream`/`GlStreamInterface` offscreen streaming, preview attach/detach and notification stop action
* `app/src/main/java/com/casthor/utils/NetworkUtils.java` — local IP discovery
* `docs/F-DROID.md` — F-Droid MR status, review history and update instructions
* `fastlane/metadata/android/en-US/` — store metadata, changelogs, icono y tres capturas editadas en `images/phoneScreenshots/`
* `metadata/com.casthor.yml` — F-Droid build metadata copy
* `fdroid/patches/` — patches de build para los srclibs externos aplicados en F-Droid

## 💖 Support the development

<https://ko-fi.com/washaka81>

---
*Built with power, designed for security.*
