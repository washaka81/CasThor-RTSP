# Build/Lint/Test Commands
- Build: `./gradlew assembleDebug`
- Lint: `./gradlew lintDebug`
- Release verification (F-Droid style): `./gradlew assembleRelease` with no `~/.android/keystore.properties` and no `KEYSTORE_*` env vars; signing is conditional and produces `app-release-unsigned.apk`.
- Test: `./gradlew test` (no unit tests yet; validate with build/lint/release and manual/emulator checks)
- Single test (when tests exist): `./gradlew test --tests <TestClassName>`

# Local Environment
- JDK 17, Android SDK Platform 34, Build-Tools 34.0.0.
- SDK path goes in gitignored `local.properties` (`sdk.dir=...`).
- Gradle wrapper is pinned to 8.7 with `distributionSha256Sum` in `gradle/wrapper/gradle-wrapper.properties`.
- R8/lint may print Kotlin metadata version warnings from RootEncoder/RTSP-Server dependencies (compiled with newer Kotlin); builds still pass.
- Never commit `local.properties`, `*.keystore`, `keystore.properties`, `.env*`, API tokens or signing secrets.

# Code Style Guidelines
## Imports
- Use `@Nullable`/`@NonNull` annotations consistently
- Follow Android's import ordering (core, libraries, project)

## Formatting
- 4-space indentation matching surrounding Java/XML (no tabs, no trailing spaces)
- 1 blank line between imports and package declaration
- Spacing around operators (`a + b`, not `a+b`)
- No auto-imports in IDEs

## Naming
- ClassNamesCamelCase
- METHOD_NAME() for functions
- UPPER_CASE_FOR_CONSTANTS

## Error Handling
- Use custom exceptions when appropriate
- Comprehensive `Logger`/`Log` setup with tag constants (`"CastThor"`)
- Show user-visible warnings for invalid auth input (Toast + log)

# Architecture
- `MainActivity.java`: UI, permissions, settings, preview `SurfaceView` lifecycle, auth validation. Starts/binds `RtspServerService` on `onStart`, unbinds on `onStop`; keeps the service only while a stream is active.
- `RtspServerService.java`: foreground service (`camera|microphone`) built on `RtspServerStream`/`GlStreamInterface` with offscreen EGL. Preview is attached/detached independently from the encoder, so streaming survives the app being hidden or the screen turning off. Notification has a **Stop stream** action; idle service/camera is released on leaving the app.
- `NetworkUtils.java`: local IPv4 discovery for the displayed RTSP URL.
- Stream orientation is locked during streaming; portrait calls `prepareVideo(..., rotation = 90)` with matching encoder size (1080x1920 for 1080p), landscape uses rotation 0 (1920x1080).
- Credentials: authentication requires both user and password. Neither is persisted; legacy `last_pass`/`last_user` preferences are removed on upgrade and credential fields have `saveEnabled=false`.
- Manifest: minSdk 24, targetSdk 34; permissions `INTERNET`, `CAMERA`, `RECORD_AUDIO`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_CAMERA`, `FOREGROUND_SERVICE_MICROPHONE`, `POST_NOTIFICATIONS`.

# Project Dependencies
- AndroidX AppCompat 1.7.0+
- Material Components 1.12.0
- ConstraintLayout 2.2.0
- RootEncoder 2.7.2 (JitPack locally; srclibs in F-Droid metadata with `fdroid/patches/rootencoder.patch`)
- RTSP-Server 1.4.1 (srclibs in F-Droid metadata with `fdroid/patches/rtsp-server.patch`)
- `build.gradle` includes `mavenLocal()` before JitPack; F-Droid prebuild publishes patched srclibs to Maven Local and the app resolves them from there.
- ProGuard rules in `app/proguard-rules.pro`

# Key Files
- `MainActivity.java`: UI and navigation logic
- `RtspServerService.java`: RTSP stream handling and background service
- `AndroidManifest.xml`: permissions and foreground service types
- `app/build.gradle`: version (`1.0.3` / `7`), Java 17, dependencies
- `metadata/com.casthor.yml`: F-Droid metadata copy
- `fdroid/patches/`: patches applied in F-Droid prebuild to external srclibs (`rootencoder.patch`, `rtsp-server.patch`)
- `fastlane/metadata/android/en-US/`: descriptions, changelogs and icon
- `docs/F-DROID.md`: F-Droid MR status, review history and update instructions

# Session Close Protocol
- Follow `docs/PROTOCOLO-CIERRE-SESION.md` at the end of every work session: numbered acta in `docs/NNN-cierre-sesion-YYYY-MM-DD.md`, CHANGELOG update, README operational status/docs index, verification with numbers, autonomous loops declared, frozen measurable pending criteria, and conventional commits with the acta last.
- Do not rewrite previous actas. Record uncommitted work explicitly in the acta instead of hiding it.

# F-Droid Policies (Mandatory)
- **Free software and source build**: the app is `GPL-3.0-or-later` (LICENSE). F-Droid must build every artifact from source on its buildserver; never commit APKs, AABs, JARs, native blobs or precompiled binaries.
- **External libraries**: RootEncoder 2.7.2 and RTSP-Server 1.4.1 are F-Droid `srclibs`. Build patches live versioned in this repo under `fdroid/patches/` and are applied in the metadata `prebuild` (`patch -p1`) before `publishToMavenLocal`. No `sed`/inline source rewriting in `prebuild`.
- **Buildserver constraints**: never install or download a JDK. Use the buildserver JDK (21) with `compilerOptions.jvmTarget = JVM_17`; do not use `jvmToolchain(17)`. In `prebuild` and srclibs invoke `gradle` (buildserver `gradlew-fdroid`, verifies the wrapper SHA-256), not `./gradlew`.
- **Metadata (`metadata/com.casthor.yml`)**: valid YAML with LF endings, produced/validated with `fdroid rewritemeta` (preserve its exact whitespace). Full commit hash; only the latest published version; no disabled versions; `AutoName`, `AuthorName`, `SourceCode`, `IssueTracker`; `AutoUpdateMode: Version`; `UpdateCheckMode: Tags`; no duplicated `Summary`/`Description`/changelog/images (those come from upstream Fastlane). Mirror every metadata change in the fork branch `com.casthor` and in this repo.
- **Fastlane assets** (`fastlane/metadata/android/en-US/`): short/full description, 512x512 icon, changelogs (`<versionCode>.txt`), and real phone screenshots in `images/phoneScreenshots/`. Screenshots must be privacy-edited: no real IPs, credentials, personal data or EXIF metadata.
- **Truthful descriptions**: the Fastlane description, README, HUD and code must match. Do not claim features that are not implemented (for example dual-stream or persistent credentials). Permissions must be minimal and every unused permission removed; no ads, analytics, telemetry, trackers or proprietary dependencies.
- **Signing and secrets**: never commit keystores, `local.properties`, `.env*`, tokens or signing passwords. Release signing is conditional: without `~/.android/keystore.properties` or `KEYSTORE_*`, `assembleRelease` produces `app-release-unsigned.apk`. F-Droid signs its own builds.
- **Merge Request process**: open against `fdroid/fdroiddata` (MR `!52694`, RFP `#4580`) using `.gitlab/merge_request_templates/Default.md`, title `New app: CasThor RTSP`, one app per MR; fork `https://gitlab.com/washaka81/fdroiddata` branch `com.casthor` must stay public and unprotected with green pipeline. Do not rebase without conflicts and never modify protected `fdroid/fdroiddata` `master`.
- **Required CI checks**: `fdroid lint`, `fdroid rewritemeta`, `fdroid build`, `check apk`, `check source code`, `checkupdates`, `schema validation`, `tools check scripts`, `git redirect` must be green; fix or explain every warning/error in the MR description.
- **Review findings**: comments from maintainers (`linsui`) and automated AI tests/retests (`zengtao227`) on the MR must be treated as actionable until fixed and retested, or explicitly documented as pending with a measurable criterion. Do not claim runtime behavior as verified without device/emulator or CI evidence; build/lint/release and CI results are the available evidence.
- **Known accepted deviations** (do not change without a maintainer request): external repos as `srclibs` instead of submodules (RootEncoder/RTSP-Server require AGP 8.13/Gradle 8.14 vs app AGP 8.5.2/Gradle 8.7); reproducible builds not enabled (no `Binaries`/`AllowedAPKSigningKeys`, F-Droid signs the APK). Both are explained in the MR description.
- **Inclusion criterion**: MR `!52694` in state `merged` by a maintainer and the app published in the F-Droid index; only a maintainer can complete it.

# Release / F-Droid Workflow
- Release version changes require: `app/build.gradle` versionName/versionCode, `MainActivity.APP_VERSION`, README/avances, changelog in Fastlane, commit + annotated tag, GitHub release.
- After pushing the tag, update `metadata/com.casthor.yml` (full commit hash, versionName, versionCode, CurrentVersion, CurrentVersionCode) in the fdroiddata fork branch `com.casthor` **and** the mirror in this repo; preserve the exact `rewritemeta` whitespace/format used by CI.
- Do not open a new version (bump, tag, release, metadata, pipeline) without a code change or a maintainer request; if a release is published, the MR must be updated. Do not claim runtime behavior as verified without device/emulator evidence; build/lint/release and CI results are the currently available evidence.
