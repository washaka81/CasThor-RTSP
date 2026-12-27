# Changelog — CasThor RTSP

Todos los cambios relevantes del proyecto. El formato sigue Keep a Changelog
y las versiones usan [Semantic Versioning](https://semver.org/).

## [1.0.4] - 2026-12-27

Release `v1.0.4` (`versionCode 8`), commit `2c8942d` (tag `v1.0.4`, GitHub
Release publicada); acta de cierre:
[`docs/006-cierre-sesion-2026-12-27.md`](docs/006-cierre-sesion-2026-12-27.md).
Corrige el bug «Stop stream» reportado en el retest de F-Droid e incluye los
cambios de build y capturas posteriores a `1.0.3`
(`docs/002-cierre-sesion-2026-12-25.md`, `docs/003-cierre-sesion-2026-12-25.md` y
`docs/005-cierre-sesion-2026-12-27.md`).

### Añadido
- Tres capturas reales del Moto G85 5G editadas para privacidad en `fastlane/metadata/android/en-US/images/phoneScreenshots/`: `01-stream-rtsp-hud.png`, `02-fullscreen-landscape.png` y `03-auth-validation.png` (preview de cámara desenfocada, IP local sustituida por `192.168.1.50` y usuario `admin` cambiado a `user`); commit `57ac7e5`.
- Políticas F-Droid explícitas y obligatorias en `AGENTS.md` (sección **F-Droid Policies (Mandatory)**) y `docs/F-DROID.md` (sección «Políticas F-Droid explícitas»).
- Registro en `docs/F-DROID.md` de los mensajes de GitLab al 2026-12-27: retest automático de 1.0.3 (6 hallazgos resueltos, bug nuevo «Stop stream» + Home 3/3), aviso de `linsui`, etiquetas actuales (`New App`, `review-requested`) y estado de pipelines/RFP; acta `docs/004-cierre-sesion-2026-12-27.md`.
- Inclusión en F-Droid: MR `!52694` fusionado por `linsui` el 2026-12-27 (squash commit `350c698b`; añade `metadata/com.casthor.yml` y `srclibs/RootEncoder.yml`/`srclibs/RTSP-Server.yml`), RFP `#4580` en `Done` y retest automático de 1.0.4 (8) favorable (bug «Stop stream» + Home resuelto, sin bugs nuevos ni crashes); pendiente publicación en el índice de F-Droid. Acta `docs/009-cierre-sesion-2026-12-27.md`.

### Corregido
- Foreground service tras «Stop stream» en la notificación: `RtspServerService.startServer()` vuelve a promover el servicio a foreground (`ensureForeground()`) para que la notificación reaparezca y el stream sobreviva a Home aunque el servicio se hubiera detenido con `stopSelf()` mientras la Activity seguía enlazada. Verificado en Moto G85 5G (Android 16); commit `ddcc23b`, incluido en `1.0.4`.

### Cambiado
- Parches de F-Droid aplicados directamente en el repositorio: `mavenLocal()` en `build.gradle`, firma release condicional en `app/build.gradle` (sin keystore genera `app-release-unsigned.apk`) y parches de `RootEncoder`/`RTSP-Server` versionados en `fdroid/patches/`.
- `metadata/com.casthor.yml`: `prebuild` sin `sed`; solo aplica los parches de `fdroid/patches/` y publica los srclibs en Maven Local. En `1.0.4` (8) la metadata apunta al commit `8fcf856` (release `2c8942d` + docs) en el fork (`7394a9c224`) y el espejo (`576fc45`), con pipeline `3252466204` en `success` (9/9 jobs); sin JDK blobs. Actas `docs/007-cierre-sesion-2026-12-27.md` y `docs/008-cierre-sesion-2026-12-27.md`.
- `metadata/com.casthor.yml`: eliminada la línea `WebSite` para sincronizar el espejo con `fdroid/fdroiddata` `master` tras la sugerencia de `linsui` (commit del fork `311d4f54`); sin cambios en `Builds`, `prebuild`, srclibs ni commit de la app. Acta `docs/009-cierre-sesion-2026-12-27.md`.

## [1.0.3] - 2026-12-25

Release `v1.0.3` (`versionCode 7`), commit `d70984a0`; acta de cierre:
[`docs/001-cierre-sesion-2026-12-25.md`](docs/001-cierre-sesion-2026-12-25.md).

### Añadido
- Streaming en segundo plano con `RtspServerStream`/`GlStreamInterface` offscreen: el vídeo continúa al ocultar la app o apagar la pantalla y la vista previa se reengancha al volver.
- Acción **Stop stream** en la notificación del foreground service y limpieza del servicio/cámara al salir sin stream o con `onTaskRemoved`.
- `FOREGROUND_SERVICE_MICROPHONE` y tipo de servicio `camera|microphone` para audio en segundo plano.
- Changelog Fastlane `7.txt` y metadata F-Droid de `1.0.3 (7)`.

### Corregido
- Autenticación: se rechaza iniciar si solo se rellena usuario o contraseña, con aviso visible (Toast + log).
- Credenciales: ya no se persiste el usuario; se eliminan `last_user`/`last_pass` legacy y los campos tienen `saveEnabled=false`.
- Retrato: `prepareVideo` con rotación 90 y tamaño de encoder coherente (1080x1920 para 1080p), sin banda negra del 44 %.
- HUD y descripción de un único stream: se retiran `MAIN:`/`SUB:`; `/live` y cualquier ruta sirven el mismo stream.
- Permisos sin uso eliminados (`WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`); mensajes y cadenas pasados a inglés.
- F-Droid: MR `!52694` actualizado, pipeline `3247526446` verde y los 8 hilos resolubles resueltos.

## [1.0.2] - 2026-10-19

Release `v1.0.2` (`versionCode 6`), commit `05497ac`.

### Corregido
- La contraseña RTSP ya no se escribe en `SharedPreferences`; se borra el valor legacy `last_pass`.
- Se rechaza el stream con usuario sin contraseña en lugar de publicarlo abierto.
- `POST_NOTIFICATIONS` deja de ser requisito para previsualizar/emitir en Android 13+.
- `proguard-rules.pro` termina en newline y aplica `-dontwarn` de `StaticLoggerBinder`; R8 release verificada.

## [1.0.1] - 2026-10-15

Release `v1.0.1` (`versionCode 5`), commit `f6fb958`.

### Corregido
- Gradle wrapper 8.7 fijado con `distributionSha256Sum` y wrapper regenerado.

## [1.0.0] - 2026-10-15

Release inicial `v1.0.0` (`versionCode 4`), commit `2efc2b7`.

### Añadido
- App de cámara RTSP con H.264/H.265, audio AAC 44.1 kHz/128 kbps, HUD con URL, GOP de 1 s, configuración de resolución/FPS/puerto y metadata Fastlane/F-Droid inicial.

[1.0.4]: https://github.com/washaka81/CasThor-RTSP/releases/tag/v1.0.4
[1.0.3]: https://github.com/washaka81/CasThor-RTSP/releases/tag/v1.0.3
[1.0.2]: https://github.com/washaka81/CasThor-RTSP/releases/tag/v1.0.2
[1.0.1]: https://github.com/washaka81/CasThor-RTSP/releases/tag/v1.0.1
[1.0.0]: https://github.com/washaka81/CasThor-RTSP/releases/tag/v1.0.0
