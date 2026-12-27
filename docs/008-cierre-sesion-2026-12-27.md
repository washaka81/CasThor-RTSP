# 008 — Cierre de sesión (27/12/2026)

> Auditoría final de cierre de sesión conforme a
> [`docs/PROTOCOLO-CIERRE-SESION.md`](PROTOCOLO-CIERRE-SESION.md): se
> completó el CHANGELOG con la metadata `8fcf856` y la pipeline
> `3252466204`, se actualizó el índice del README y `avances.txt`, y se
> re-ejecutó la verificación de builds, secretos y estado de git. Sin
> cambios de código, versión ni metadata; sin JDK blobs.

## 0. Protocolo de fin de sesión

Seguido el protocolo documentado en
[`docs/PROTOCOLO-CIERRE-SESION.md`](PROTOCOLO-CIERRE-SESION.md):
acta numerada (no se reescribieron las actas 001-007), CHANGELOG
actualizado, README con estado operativo e índice de documentación,
verificación ejecutada con números, bucles autónomos y esperas externas
declarados, invariantes y pendientes congelados con criterio medible, y
commits conventional con esta acta al final.

## 1. Qué se hizo

1. **Auditoría de los 7 pasos del protocolo**:
   - Acta numerada: existe `docs/007-cierre-sesion-2026-12-27.md`; esta
     acta `008` cierra la auditoría sin modificar actas anteriores.
   - CHANGELOG: actualizada la entrada de `metadata/com.casthor.yml` en
     `1.0.4` con el commit `8fcf856`, fork `7394a9c224`, espejo
     `576fc45`, pipeline `3252466204` `success` y enlaces a las actas
     007/008.
   - README: añadida la entrada de esta acta al índice de documentación;
     «Estado operativo» ya reflejaba `1.0.4`, metadata `8fcf856`,
     pipeline `3252466204` y prueba en Moto G85.
   - `docs/F-DROID.md`: sin cambios necesarios; ya contiene el estado de
     la pipeline `3252466204`, metadata `8fcf856` y pendientes.
   - `AGENTS.md`: sin cambios (no cambiaron comandos, arquitectura ni
     reglas).
   - `avances.txt`: añadido el cierre auditado y el estado de la
     metadata/pipeline.
2. **Verificación** — builds debug/lint/release F-Droid-style,
   comprobación de que el diff desde el release `2c8942d` solo toca
   documentación/metadata, revisión de secretos y `git status`.
3. **Commits y push** — commit documental y esta acta como último commit
   de la sesión; `main` sincronizado con `origin/main`.

## 2. Estado verificado al cierre

| Elemento | Estado |
|---|---|
| App / release | `1.0.4` (`versionCode 8`), release commit `2c8942d26d0fb87e795fbb39305264137f13e174`, tag anotado `v1.0.4` → `2b86fb298e496a01be56f8c8d079ee4196ceedea`; GitHub Release publicada |
| Metadata F-Droid | `8fcf8569e839120acc4e0a6f301a932942bd3573`; fork `com.casthor` `7394a9c22483d4147304372994ae9e6122d3c22a`; espejo repo `576fc4553f048247a30979ddde8431f913e9dedc` |
| Pipeline F-Droid | `3252466204` `success` (9/9 jobs) |
| MR `!52694` | Abierto; descripción con pipeline `3252466204`; comentario `4582315805`; pendiente re-test del APK `1.0.4` y merge |
| JDK blobs / `sed` | Ninguno; `prebuild` solo con `patch -p1` de `fdroid/patches/` y `gradle`/`gradlew-fdroid`, JDK del buildserver con `jvmTarget 17` |
| Dispositivo | Moto G85 5G (Android 16): flujo Stop stream → START → Home verificado, 2 min 50 s en segundo plano con `ffprobe` H.264 1080×1920 + AAC |
| Secretos | Sin tokens, keystores, `local.properties` ni `.env*` en el diff |
| `git status` | Limpio tras el commit y push de esta acta |

## 3. Verificación ejecutada con números

- **`./gradlew assembleDebug lintDebug`** — `BUILD SUCCESSFUL in 1s`,
  44 tareas accionables (1 ejecutada, 43 up-to-date); `app-debug.apk`
  9.099.477 bytes (sin cambios de código desde el release).
- **`env -u KEYSTORE_* ./gradlew --no-daemon
  -Duser.home=/tmp/opencode/casthor-nohome assembleRelease`** —
  `BUILD SUCCESSFUL in 14s`, 40 tareas accionables (3 ejecutadas, 37
  up-to-date); `app-release-unsigned.apk` 4.536.270 bytes (estilo
  F-Droid, sin keystore).
- **Pipeline `3252466204`** (`success`, sha `7394a9c224`) — 9/9 jobs:
  `fdroid build` 7m 31s, `check apk` 2m 20s, `check source code` 2m 59s,
  `schema validation` 2m 00s, `tools check scripts` 3m 04s, `fdroid
  rewritemeta` 2m 48s, `fdroid lint` 2m 53s, `git redirect` 2m 04s,
  `checkupdates` 2m 57s.
- **Alcance del diff `2c8942d..HEAD`** — solo `CHANGELOG.md`,
  `README.md`, `avances.txt`, `docs/F-DROID.md`, actas `006`/`007`/`008`
  y `metadata/com.casthor.yml`; ningún archivo de `app/` ni build.
- **Secretos** — `git diff --check` sin errores; búsqueda en el diff sin
  credenciales, tokens ni keystores reales (solo texto documental).
- **`git status`** — limpio; `local.properties` y
  `SESSION_DOCUMENTATION.md` siguen ignorados; `origin/main` al día.

## 4. Pendientes con criterio congelado

- **Re-test del APK 1.0.4 en el MR** — criterio: re-test de
  `zengtao227`/maintainer sobre el APK del job `fdroid build` sin el bug
  «Stop stream» + Home.
- **Inclusión F-Droid** — criterio: MR `!52694` en estado `merged` por
  un maintainer y app publicada en el índice de F-Droid.
- **H.265 en retrato** — criterio: validar en dispositivo físico con
  encoder hardware a 1080p/720p; si no, documentar límite.
- **Crashes del emulador al cerrar stream** — atribuidos a
  `libOpenglCodecCommon`; validar en dispositivo físico que no ocurren.
- **Validación térmica** — criterio: 30 min continuos a 1080p sin caída
  ni sobrecalentamiento en dispositivo físico.
- **2K/1440p y persistencia FPS** — estabilidad empírica en Moto G85 (o
  documentar límite) y FPS 15/25/30/60 aplicados y persistidos entre
  sesiones.
- **No bloqueantes F-Droid** — `srclibs` y reproducible builds
  explicados en el MR; no cambiar sin petición del maintainer.

## 5. Documentos y artefactos

- `CHANGELOG.md`, `README.md`, `avances.txt`, `docs/F-DROID.md`
- `docs/008-cierre-sesion-2026-12-27.md` (esta acta)
- `metadata/com.casthor.yml` (espejo y fork)
- Fork commit `7394a9c224`; pipeline `3252466204`

## 6. Bucles autónomos y esperas externas

- **Bucles propios del proyecto**: ninguno; no quedan timers, daemons ni
  jobs en segundo plano.
- **Espera externa**: re-test del APK `1.0.4` en el MR y cola de prueba
  de maintainers. Próxima acción permitida: vigilar el MR y responder
  hallazgos.

## 7. Invariantes intactos

- **Seguridad**: credenciales RTSP nunca persistidas; autenticación exige
  usuario y contraseña; permiso FGS `camera|microphone`; sin cambios de
  código en la app en esta sesión.
- **F-Droid**: GPL-3.0-or-later, build desde fuente, `srclibs` con
  parches versionados en `fdroid/patches/`, `prebuild` sin `sed`, sin JDK
  instalado/descargado ni blobs, `gradle`/`gradlew-fdroid`, metadata con
  formato de `rewritemeta`; sin nueva release ni cambio de estado del MR;
  `master` de `fdroid/fdroiddata` intacta.
- **Secretos**: sin keystores, tokens, `local.properties` ni `.env*` en
  los commits.

## 8. Commits de la sesión

- `577b6b24c7ef0034f7e436452225fafda8718d96` — `docs: completar cierre
  de sesión con CHANGELOG y verificación` (CHANGELOG, README, avances).
- Commit de esta acta — último de la sesión
  (`docs: añadir acta de cierre de sesión 2026-12-27 (008)`); árbol
  limpio y `main` sincronizado con `origin/main`.
- Referencia de la sesión anterior: `576fc45` (metadata espejo `8fcf856`),
  `d815d9f` (estado docs), `217a150` (acta 007); fuera del repo de la
  app: `7394a9c224` en `washaka81/fdroiddata`.
