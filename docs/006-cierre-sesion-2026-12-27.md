# 006 — Cierre de sesión (27/12/2026)

> Sesión de release `1.0.4` (`versionCode 8`) y actualización del MR de
> F-Droid: se publicó la corrección del bug «Stop stream» reportada por
> `zengtao227`, se subió `main` + tag anotado `v1.0.4` + GitHub Release,
> se actualizó la metadata del espejo y del fork `washaka81/fdroiddata`
> apuntando al commit de release, y se lanzó la pipeline
> `3252438227`. Sin JDK blobs ni descargas de JDK: la metadata mantiene
> `prebuild` solo con `patch -p1` de `fdroid/patches/` y
> `gradle`/`gradlew-fdroid`, con el JDK 21 del buildserver y `jvmTarget
> 17`, siguiendo las políticas F-Droid explícitas.

## 0. Protocolo de fin de sesión

Seguido el protocolo documentado en
[`docs/PROTOCOLO-CIERRE-SESION.md`](PROTOCOLO-CIERRE-SESION.md):
acta numerada, CHANGELOG actualizado, README con estado operativo e
índice de documentación, verificación ejecutada con números, bucles
autónomos y esperas externas declarados, invariantes y pendientes
congelados con criterio medible, y commits conventional por pieza con
esta acta al final.

## 1. Qué se hizo

1. **Release 1.0.4 (8)**:
   - `app/build.gradle`: `versionCode 8`, `versionName "1.0.4"`.
   - `MainActivity.APP_VERSION = "1.0.4"`.
   - `fastlane/metadata/android/en-US/changelogs/8.txt`.
   - `CHANGELOG.md` con `[1.0.4] - 2026-12-27` y enlace de release.
   - `README.md` y `avances.txt` actualizados a `1.0.4` (8).
   - Commit `2c8942d26d0fb87e795fbb39305264137f13e174`, tag anotado
     `v1.0.4` (objeto `2b86fb298e496a01be56f8c8d079ee4196ceedea`),
     push `origin/main` (`db12595..2c8942d`) y GitHub Release
     <https://github.com/washaka81/CasThor-RTSP/releases/tag/v1.0.4>.
2. **Metadata F-Droid**:
   - `metadata/com.casthor.yml`: `versionName 1.0.4`, `versionCode 8`,
     `commit 2c8942d26d0fb87e795fbb39305264137f13e174`,
     `CurrentVersion 1.0.4`, `CurrentVersionCode 8`.
   - `fdroid rewritemeta com.casthor` sin cambios de formato (solo las 5
     líneas de versión/commit).
   - Espejo del repo actualizado (commit `e7b156a`) y fork
     `washaka81/fdroiddata` rama `com.casthor` actualizado (commit
     `6d4e05b6e01fe5df59942acd14c04a08e1e8d347`), pipeline
     `3252438227` lanzada.
   - **Sin JDK blobs**: no se añadió instalación/descarga de JDK ni
     binarios; `prebuild` mantiene `patch -p1 -d $$RootEncoder$$` y
     `patch -p1 -d $$RTSP-Server$$` + `gradle ...publishToMavenLocal`
     (`gradlew-fdroid`), usando el JDK del buildserver.
3. **MR `!52694`**:
   - Descripción actualizada (changelogs 4-8, tags `v1.0.4`, pipeline
     `3252438227`).
   - Comentario de respuesta a `zengtao227` con el fix, verificación y
     petición de re-test de `1.0.4` (8).
4. **Prueba en el móvil del APK 1.0.4 (debug, `versionCode 8`)** —
   Moto G85 5G (`ZN3223PZC8`, Android 16, 1080×2400, `adb install -r` →
   `Success`; `dumpsys package`: `versionCode=8 versionName=1.0.4`):
   - START STREAM → servicio foreground (`isForeground=true`,
     `startRequested=true`, `lastStartId=2`), notificación «CasThor RTSP -
     Streaming» y `ffprobe` H.264 1080×1920 + AAC.
   - STOP STREAM desde la notificación con la app en pantalla → servicio
     bound-only (`startRequested=false`, sin foreground, notificación 0,
     UI «START STREAM», log «Stream Stopped»).
   - START STREAM de nuevo → notificación reaparece, `isForeground=true`,
     `startRequested=true`, `lastStartId=4`; `ffprobe` OK.
   - Home (11:13:10) + 8 s, pantalla apagada 10 s (`mWakefulness=Dozing`)
     y nuevo `ffprobe`: servicio foreground, `startRequested=true`,
     notificación presente y stream H.264 1080×1920 + AAC; a las 11:16:00
     (2 min 50 s tras Home) seguía igual con `ffprobe` OK.
   - Limpieza final: `adb shell am force-stop com.casthor` → sin
     servicios ni notificaciones de la app.
5. **Documentación** — `README.md`, `CHANGELOG.md`, `avances.txt`,
   `docs/F-DROID.md` y esta acta.

## 2. Estado verificado al cierre

| Elemento | Estado |
|---|---|
| App | `com.casthor` `1.0.4` (`versionCode 8`) con fix `ddcc23b` (`ensureForeground()`) |
| Commit de release | `2c8942d26d0fb87e795fbb39305264137f13e174` |
| Tag / release | `v1.0.4` anotado → `2b86fb298e496a01be56f8c8d079ee4196ceedea`; GitHub Release publicada |
| GitHub `main` | Release `2c8942d` subida con tag `v1.0.4`; commits documentales de la sesión subidos a `origin/main` al cierre |
| Metadata F-Droid | `com.casthor.yml` 1.0.4 (8), commit `2c8942d`, en espejo `e7b156a` y fork `6d4e05b6e` |
| Pipeline F-Droid | `3252438227` `success` (9/9 jobs, fork `washaka81/fdroiddata`, rama `com.casthor`) |
| MR `!52694` | Abierto; descripción actualizada y comentario de respuesta publicado (nota `4582315805`) |
| JDK blobs | Ninguno: sin JDK instalado/descargado, sin binarios añadidos; `jvmTarget 17` con JDK 21 del buildserver y `gradle`/`gradlew-fdroid` |
| Dispositivo de prueba | Moto G85 5G (`ZN3223PZC8`, Android 16): APK debug 1.0.4 (8) probado OK (Stop stream notificación → START → Home ≥2,5 min, pantalla apagada y `ffprobe` H.264 1080×1920 + AAC) |
| Secretos | Sin tokens, keystores, `local.properties` ni `.env*` en el diff |

## 3. Verificación ejecutada con números

- **`./gradlew assembleDebug lintDebug`** — `BUILD SUCCESSFUL in 8s`,
  44 tareas accionables (19 ejecutadas, 25 up-to-date);
  `app-debug.apk` 9.099.477 bytes; `aapt dump badging`:
  `versionCode='8' versionName='1.0.4'`, `sdkVersion:'24'`.
- **`./gradlew --no-daemon -Duser.home=/tmp/opencode/casthor-nohome
  assembleRelease`** (sin `KEYSTORE_*`, estilo F-Droid) —
  `BUILD SUCCESSFUL in 1m 35s`, 40 tareas accionables (17 ejecutadas, 23
  up-to-date); `app-release-unsigned.apk` 4.536.270 bytes.
- **GitHub** — `git push origin main` (`db12595..2c8942d`) y
  `git push origin v1.0.4`; `git ls-remote`: `refs/heads/main` en
  `2c8942d26d0fb87e795fbb39305264137f13e174`, tag `v1.0.4` →
  `2b86fb298e496a01be56f8c8d079ee4196ceedea`; GitHub Release `v1.0.4`
  no draft/pre-release.
- **F-Droid** — `fdroid rewritemeta com.casthor`: sin cambios de formato
  (diff de 5 líneas en versión/commit); `fdroid lint com.casthor` sin
  incidencias; metadata 1.0.4/8/commit `2c8942d` verificada en espejo y
  fork; `prebuild` sin JDK/instalación (`False`), sin `sed` y con
  `gradle`; fork commit `6d4e05b6e01fe5df59942acd14c04a08e1e8d347`.
- **Pipeline F-Droid `3252438227`** — `success` (9/9 jobs): `fdroid build`
  7m 40s, `check apk` 2m 19s, `check source code` 2m 53s, `schema
  validation` 1m 58s, `tools check scripts` 2m 42s, `fdroid rewritemeta`
  2m 37s, `fdroid lint` 2m 43s, `git redirect` 1m 59s, `checkupdates`
  3m 03s.
- **MR `!52694`** — descripción actualizada y comentario `4582315805`
  publicado (2026-12-27T14:18:42Z) respondiendo a `zengtao227` con el
  fix, la verificación en Moto G85 y la petición de re-test de `1.0.4`.
- **Moto G85 5G (`ZN3223PZC8`, Android 16, 1080×2400)** — `adb install
  -r app-debug.apk` → `Success`; `dumpsys package`:
  `versionCode=8 versionName=1.0.4`. Flujo del tester: START →
  `isForeground=true startRequested=true lastStartId=2` + notificación +
  `ffprobe` H.264 1080×1920/AAC; STOP desde notificación →
  `startRequested=false`, notificación 0, UI START STREAM, log «Stream
  Stopped»; START de nuevo → notificación y `isForeground=true
  startRequested=true lastStartId=4`; Home (11:13:10) + 8 s y pantalla
  apagada (`mWakefulness=Dozing`) + 10 s → servicio foreground y
  `ffprobe` OK; a las 11:16:00 (2 min 50 s tras Home) seguía
  `isForeground=true`, `startRequested=true`, notificación «CasThor RTSP
  - Streaming» y `ffprobe` H.264 1080×1920 + AAC; `am force-stop
  com.casthor` al terminar (0 servicios/notificaciones).
- **`git status`** — limpio tras el commit y push del acta;
  `local.properties` y `SESSION_DOCUMENTATION.md` siguen ignorados.

## 4. Pendientes con criterio congelado

- **Re-test del APK 1.0.4 en el MR** — criterio: re-test de
  `zengtao227`/maintainer sobre el APK del job `fdroid build` sin el bug
  «Stop stream» + Home.
- **Inclusión F-Droid** — criterio: MR `!52694` en estado `merged` por
  un maintainer y app publicada en el índice de F-Droid.
- **H.265 en retrato** — criterio: validar en dispositivo físico con
  encoder hardware a 1080p/720p; si no, documentar límite.
- **Crashes al cerrar stream en emulador** — atribuidos a
  `libOpenglCodecCommon`; criterio: confirmar en dispositivo físico que
  no ocurren.
- **Validación térmica** — criterio: 30 min continuos a 1080p sin caída
  ni sobrecalentamiento en dispositivo físico.
- **Soporte 2K/1440p y persistencia FPS** — criterios: estabilidad
  empírica en Moto G85 (o documentar límite) y FPS 15/25/30/60
  aplicados y persistidos entre sesiones.
- **No bloqueantes de F-Droid** — `srclibs` y reproducible builds
  explicados en el MR; no se cambian sin petición del maintainer.

## 5. Documentos y artefactos

- `app/build.gradle`, `MainActivity.java`, `fastlane/.../changelogs/8.txt`
- `metadata/com.casthor.yml` (espejo y fork)
- `CHANGELOG.md`, `README.md`, `avances.txt`, `docs/F-DROID.md`
- `docs/006-cierre-sesion-2026-12-27.md` (esta acta)
- GitHub Release `v1.0.4`; fork commit `6d4e05b6e`; pipeline `3252438227`

## 6. Bucles autónomos y esperas externas

- **Bucles propios del proyecto**: ninguno permanente; las dos esperas
  de shell en segundo plano (pipeline `glab ci status --wait` y
  comprobación del stream a los 2 min 50 s) terminaron solas.
- **Espera externa**: re-test del APK `1.0.4` en el MR y cola de prueba
  de maintainers. Próxima acción permitida: vigilar el MR y responder
  hallazgos.

## 7. Invariantes intactos

- **Seguridad**: credenciales RTSP nunca persistidas; autenticación exige
  usuario y contraseña; el fix no toca esas rutas.
- **F-Droid**: licencia GPL-3.0-or-later, build desde fuente, `srclibs`
  parcheados en `fdroid/patches/`, `prebuild` sin `sed`, sin JDK
  instalado/descargado ni blobs, `gradle` en vez de `./gradlew`, metadata
  con formato de `rewritemeta`, Fastlane con changelog `8.txt`, sin
  deshabilitar builds; `master` de `fdroid/fdroiddata` intacta.
- **Secretos**: sin keystores, tokens, `local.properties` ni `.env*` en
  los commits.

## 8. Commits de la sesión

- `2c8942d26d0fb87e795fbb39305264137f13e174` — `fix: release 1.0.4 (8)
  con foreground service tras Stop stream` (subido a GitHub con tag
  `v1.0.4`).
- `e7b156a6a6d376c4046bcc9811023b7525a2c829` — `F-Droid: actualizar
  metadata a 1.0.4 (8)`.
- `3949add0bec42c0aaf2468ce7e6aff478057a5c1` — `docs: cerrar estado
  release 1.0.4, pipeline F-Droid y prueba en móvil` (README, CHANGELOG,
  avances, `docs/F-DROID.md`).
- Commit de esta acta — último de la sesión
  (`docs: añadir acta de cierre de sesión 2026-12-27 (006)`); árbol
  limpio y `main` sincronizado con `origin/main`.
- Fuera del repo de la app: `6d4e05b6e01fe5df59942acd14c04a08e1e8d347`
  en `washaka81/fdroiddata` (rama `com.casthor`); pipeline
  `3252438227`.
