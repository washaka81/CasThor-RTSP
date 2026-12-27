# 005 — Cierre de sesión (27/12/2026)

> Sesión de corrección del bug reportado por Tao Zeng (`zengtao227`) en
> el retest automático del MR `!52694` (correo reenviado + nota
> `4581331948` del 2026-12-27 08:12 UTC): tras «Stop stream» en la
> notificación con la app en pantalla, el siguiente START no volvía a
> arrancar el foreground service y el stream moría al pulsar Home.
> Corregido en `RtspServerService` (`ddcc23b`) y verificado en Moto G85
> 5G con Android 16 (3/3). La versión sigue siendo `1.0.3` (`versionCode
> 7`): la publicación de `1.0.4` (8) y la actualización del MR quedan
> pendientes.

## 0. Protocolo de fin de sesión

Seguido el protocolo documentado en
[`docs/PROTOCOLO-CIERRE-SESION.md`](PROTOCOLO-CIERRE-SESION.md):
acta numerada, CHANGELOG actualizado, README con estado operativo e
índice de documentación, verificación ejecutada con números, bucles
autónomos y esperas externas declarados, invariantes y pendientes
congelados con criterio medible, y commits conventional por pieza con
esta acta al final.

## 1. Qué se hizo

1. **Revisión del correo de Tao Zeng (`zengtao227`)** — coincide con la
   nota `4581331948` ya registrada en `docs/F-DROID.md` (retest de
   `1.0.3 (7)`, APK SHA-256 `28d6bb85…0aff2`, emulador Android 15):
   los 6 hallazgos previos están resueltos y el único bug nuevo es el
   de «Stop stream» + START + Home (3/3), con causa sugerida
   `shutdownService()` (`stopForeground()` + `stopSelf()`) y
   `startServer()` sin volver a promover foreground.
2. **Corrección de código (`ddcc23b`)** en
   `app/src/main/java/com/casthor/server/RtspServerService.java`:
   - Nuevo `ensureForeground()` que llama a `startForegroundService()`
     (API 26+) o `startService()` y a `startForeground(NOTIFICATION_ID,
     createNotification("CasThor RTSP - Streaming"))`.
   - `startServer()` lo invoca tras arrancar el stream y fijar
     `isRunning = true`, de modo que si el servicio quedó solo enlazado
     a la Activity tras `stopSelf()` vuelve a estar `startRequested` y
     foreground antes de que `onStop()` desligue la Activity.
3. **Verificación en dispositivo físico** (Moto G85 5G, `ZN3223PZC8`,
   Android 16, 1080×2400) con `adb install -r` del APK debug:
   - Reproducido el camino completo: STOP STREAM desde la notificación
     con la app en pantalla dejó el servicio sin foreground y
     `startRequested=false`; START STREAM volvió a mostrar la
     notificación «CasThor RTSP - Streaming», `isForeground=true` y
     `startRequested=true`; Home mantuvo servicio y stream
     (`ffprobe`: H.264 1080×1920 + AAC) durante ≥2,5 min.
   - Repetidos dos ciclos adicionales del camino del tester: 3/3
     intentos correctos.
   - `am force-stop com.casthor` al terminar: sin servicios ni
     notificaciones residuales de la app.
4. **Verificación de build** — `assembleDebug` + `lintDebug` y
   `assembleRelease` estilo F-Droid (`-Duser.home` aislado sin
   `keystore.properties`).
5. **Documentación** — `CHANGELOG.md`, `README.md`, `avances.txt`,
   `docs/F-DROID.md` y esta acta.

## 2. Estado verificado al cierre

| Elemento | Estado |
|---|---|
| App | `com.casthor` `1.0.3` (`versionCode 7`) + fix local `ddcc23b`; sin bump de versión |
| Release/tag | `v1.0.3` → `d70984a0` sin tocar; `1.0.4` (8) pendiente |
| Bug «Stop stream» | Corregido en `ddcc23b`, verificado en Moto G85 5G Android 16 3/3 |
| GitHub `main` | Commits locales de la sesión (`ddcc23b`, `9e6694d` y esta acta); **no subidos** a `origin/main` |
| Metadata F-Droid | Sin cambios: sigue apuntando a `57ac7e5` (`1.0.3/7`) |
| Fork `washaka81/fdroiddata` | Sin cambios: rama `com.casthor` en `0dd3e909`, pipeline `3248027560` `success` |
| MR `!52694` | Abierto, etiquetas `New App`/`review-requested`; pendiente publicar 1.0.4, actualizar metadata y re-test |
| Dispositivo de prueba | Limpio tras `am force-stop com.casthor` |
| Secretos | Sin tokens, keystores, `local.properties` ni `.env*` en el diff |

## 3. Verificación ejecutada con números

- **`./gradlew assembleDebug lintDebug`** — `BUILD SUCCESSFUL in 11s`,
  44 tareas accionables (12 ejecutadas, 32 up-to-date);
  `app-debug.apk` 9.110.555 bytes.
- **`./gradlew --no-daemon -Duser.home=/tmp/opencode/casthor-nohome
  assembleRelease`** (sin `KEYSTORE_*`, estilo F-Droid) —
  `BUILD SUCCESSFUL in 1m 23s`, 40 tareas accionables (10 ejecutadas, 30
  up-to-date); `app-release-unsigned.apk` 4.536.274 bytes.
- **Dispositivo (`adb devices` → `ZN3223PZC8 device`, Android 16,
  1080×2400)** — `adb install -r` → `Success`; `dumpsys package
  com.casthor`: `versionCode=7 versionName=1.0.3`.
  - Antes del fix (precondición tras STOP STREAM en notificación):
    `ServiceRecord com.casthor/.server.RtspServerService`,
    `startRequested=false`, sin notificación de `com.casthor`.
  - Tras START STREAM: `isForeground=true foregroundId=1 types=0x000000C0
    foregroundNoti=...`, `startRequested=true`, notificación
    `android.text=String (CasThor RTSP - Streaming)`.
  - Tras Home (11:01:51 -03, ≥2,5 min desde el inicio en segundo plano):
    `isForeground=true`, `startRequested=true`, notificación presente;
    `ffprobe -rtsp_transport tcp rtsp://192.168.1.25:8554/stream`:
    `stream|codec_name=h264|codec_type=video|width=1080|height=1920` y
    `stream|codec_name=aac|codec_type=audio`, rc=0.
  - Ciclos 2 y 3 completos (notificación STOP → START → Home → 6 s):
    3/3 con `isForeground=true`, `startRequested=true` y `ffprobe`
    H.264 1080×1920 + AAC.
  - Limpieza: `adb shell am force-stop com.casthor`;
    `dumpsys activity services` → `(nothing)`; notificaciones
    `com.casthor` → 0.
- **`git status`** — limpio tras el commit del acta;
  `local.properties` y `SESSION_DOCUMENTATION.md` siguen ignorados.

## 4. Pendientes con criterio congelado

- **Publicar 1.0.4 (8)** — criterio: bump en `app/build.gradle`
  (`versionName 1.0.4`, `versionCode 8`) y `MainActivity.APP_VERSION`;
  changelog Fastlane `8.txt`; commit + tag anotado `v1.0.4` + GitHub
  release; push a `origin/main`.
- **Actualizar MR F-Droid** — criterio: `metadata/com.casthor.yml` en
  fork `washaka81/fdroiddata` rama `com.casthor` y espejo del repo con
  commit nuevo, `CurrentVersion 1.0.4` / `CurrentVersionCode 8`,
  pipeline verde, comentario en `!52694` respondiendo a `zengtao227`, y
  re-test sin el bug «Stop stream».
- **H.265 en retrato** — criterio: validar en dispositivo físico con
  encoder hardware a 1080p/720p; si no, documentar límite.
- **Crashes al cerrar stream en emulador** — atribuidos a
  `libOpenglCodecCommon`; criterio: confirmar en dispositivo físico que
  no ocurren.
- **Inclusión F-Droid** — criterio: MR `!52694` en estado `merged` por
  un maintainer y app publicada en el índice.
- **Validación térmica** — criterio: 30 min continuos a 1080p sin caída
  ni sobrecalentamiento en dispositivo físico.
- **Soporte 2K/1440p y persistencia FPS** — criterios: estabilidad
  empírica en Moto G85 (o documentar límite) y FPS 15/25/30/60
  aplicados y persistidos entre sesiones.
- **No bloqueantes de F-Droid** — `srclibs` y reproducible builds
  explicados en el MR; no se cambian sin petición del maintainer.

## 5. Documentos y artefactos

- `app/src/main/java/com/casthor/server/RtspServerService.java` (fix)
- `CHANGELOG.md`, `README.md`, `avances.txt`, `docs/F-DROID.md`
- `docs/005-cierre-sesion-2026-12-27.md` (esta acta)

## 6. Bucles autónomos y esperas externas

- **Bucles propios del proyecto**: ninguno permanente; el único proceso
  en segundo plano fue una espera de shell de 100 s para comprobar el
  stream tras 2,5 min, ya finalizada.
- **Espera externa**: publicación/re-test del MR `!52694` en F-Droid y
  cola de prueba de maintainers. Próxima acción permitida: release
  `1.0.4` (8), push, metadata del fork y comentario de respuesta.

## 7. Invariantes intactos

- **Seguridad**: credenciales RTSP nunca persistidas; autenticación exige
  usuario y contraseña; el fix solo toca la promoción a foreground del
  servicio.
- **F-Droid**: sin cambios en metadata, fork, pipeline ni versión; no se
  publicó release ni tag; `master` de `fdroid/fdroiddata` intacta.
- **Secretos**: sin keystores, tokens, `local.properties` ni `.env*` en
  los commits.

## 8. Commits de la sesión

- `ddcc23bf370fec86f80574e01662874a6f8493cd` — `fix: reanudar
  foreground service tras Stop stream en la notificación`.
- `9e6694da16bd3be562c6c7e9a104139437e7af04` — `docs: registrar
  corrección y verificación del bug Stop stream`.
- Commit de esta acta — último de la sesión
  (`docs: añadir acta de cierre de sesión 2026-12-27 (005)`); árbol
  limpio, commits **solo locales** (sin push a `origin/main`).
