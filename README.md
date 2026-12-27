# CasThor RTSP 🦫⚡

**CasThor RTSP 1.0.4 (Security Edition)** turns an Android phone or tablet into a self-hosted RTSP surveillance camera. It publishes one H.264/H.265 video track and one AAC audio track, with no cloud account, ads, telemetry or vendor services.

## 📌 Estado operativo

- **Release actual:** `1.0.4` (`versionCode 8`), tag `v1.0.4`, commit `2c8942d` — publicado en GitHub (<https://github.com/washaka81/CasThor-RTSP/releases/tag/v1.0.4>); corrige el bug «Stop stream» en la notificación.
- **F-Droid:** MR `!52694` **fusionado** (`merged`) por `linsui` el 2026-12-27 17:25:34 UTC; squash commit `350c698b` en `fdroid/fdroiddata` `master` (añade metadata y srclibs), RFP `#4580` en `Done`. Retest automático de 1.0.4 (8) favorable (`zengtao227`, nota `4582840683`): bug «Stop stream» + Home resuelto, sin bugs nuevos ni crashes. Metadata espejo sincronizada con `master` (sin `WebSite`); última pipeline verde previa al merge `3252466204` `success` (9/9 jobs). **Pendiente:** publicación en el índice de F-Droid (página HTTP 404 y `com.casthor` aún ausente de `index-v2.json` al cierre).
- **Verificación al cierre (acta 009):** `assembleDebug` + `lintDebug` correctos (`BUILD SUCCESSFUL in 11s`, 44 tareas, 1 ejecutada); `assembleRelease` estilo F-Droid (`-Duser.home` aislado sin keystore) correcto (`BUILD SUCCESSFUL in 10s`, 40 tareas, 3 ejecutadas) → `app-release-unsigned.apk` 4.536.270 bytes; metadata local idéntica a `fdroid/fdroiddata` `master`; sin secretos en el diff. **APK 1.0.4 (8) probado en Moto G85 5G (Android 16)** con el flujo del tester (Stop stream en notificación → START → notificación reaparece → Home ≥2,5 min y pantalla apagada; `ffprobe` H.264 1080×1920 + AAC); política F-Droid explícita en `AGENTS.md` y `docs/F-DROID.md`.
- **Pendientes no bloqueantes:** publicación en el índice de F-Droid (ciclo de build); validación térmica/2K/FPS en hardware; H.265 en retrato y crashes de cierre atribuidos al emulador; `srclibs` y reproducible builds explicados y aceptados en el merge.

## 📚 Documentación

- [`docs/F-DROID.md`](docs/F-DROID.md) — estado del MR, historial de revisión y cómo actualizarlo.
- [`docs/PROTOCOLO-CIERRE-SESION.md`](docs/PROTOCOLO-CIERRE-SESION.md) — protocolo de cierre de sesión del proyecto.
- [`docs/001-cierre-sesion-2026-12-25.md`](docs/001-cierre-sesion-2026-12-25.md) — acta de cierre de la sesión de release 1.0.3.
- [`docs/002-cierre-sesion-2026-12-25.md`](docs/002-cierre-sesion-2026-12-25.md) — acta de la sesión de parches directos de F-Droid tras el comentario de linsui.
- [`docs/003-cierre-sesion-2026-12-25.md`](docs/003-cierre-sesion-2026-12-25.md) — acta de la sesión de capturas reales editadas para privacidad y actualización del MR.
- [`docs/004-cierre-sesion-2026-12-27.md`](docs/004-cierre-sesion-2026-12-27.md) — acta de la sesión de políticas F-Droid explícitas y revisión de mensajes de GitLab (retest con bug nuevo pendiente).
- [`docs/005-cierre-sesion-2026-12-27.md`](docs/005-cierre-sesion-2026-12-27.md) — acta de la corrección del bug «Stop stream» en la notificación y verificación en dispositivo.
- [`docs/006-cierre-sesion-2026-12-27.md`](docs/006-cierre-sesion-2026-12-27.md) — acta de la release 1.0.4 (8) y actualización del MR de F-Droid sin JDK blobs.
- [`docs/007-cierre-sesion-2026-12-27.md`](docs/007-cierre-sesion-2026-12-27.md) — acta de la actualización de metadata del fork a `8fcf856` y pipeline `3252466204` verde.
- [`docs/008-cierre-sesion-2026-12-27.md`](docs/008-cierre-sesion-2026-12-27.md) — acta de la auditoría final de cierre de sesión (CHANGELOG, verificación y estado limpio).
- [`docs/009-cierre-sesion-2026-12-27.md`](docs/009-cierre-sesion-2026-12-27.md) — acta del merge del MR `!52694`, retest favorable de 1.0.4 y sincronización de metadata/documentación.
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

The app was accepted into F-Droid (application ID `com.casthor`): MR `!52694` was merged by `linsui` on 2026-12-27 (squash commit `350c698b`) and RFP `#4580` is `Done`. Publication in the F-Droid index is pending the F-Droid build cycle. Current metadata is in `metadata/com.casthor.yml` (synchronized with `fdroid/fdroiddata` `master`, without `WebSite`) and released as version `1.0.4` (`versionCode 8`).

* Merge Request (merged): <https://gitlab.com/fdroid/fdroiddata/-/merge_requests/52694>
* Merge commit: <https://gitlab.com/fdroid/fdroiddata/-/commit/350c698b0e452a3f0db370c948db569f4cef9d7f>
* Last green pipeline before merge: <https://gitlab.com/washaka81/fdroiddata/-/pipelines/3252466204>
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
