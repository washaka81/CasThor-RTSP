# Inclusión en F-Droid — CasThor RTSP

Estado de la solicitud de inclusión en F-Droid a 2026-12-27: MR `!52694`
**fusionado** por `linsui` (`merged`), squash commit `350c698b`; pendiente
la publicación en el índice de F-Droid.

## Enlaces

- Merge Request: https://gitlab.com/fdroid/fdroiddata/-/merge_requests/52694 (merged)
- Merge commit: https://gitlab.com/fdroid/fdroiddata/-/commit/350c698b0e452a3f0db370c948db569f4cef9d7f
- Pipeline verde previa al merge: https://gitlab.com/washaka81/fdroiddata/-/pipelines/3252466204
- Pipeline del merge (cancelada al fusionar): https://gitlab.com/fdroid/fdroiddata/-/pipelines/3252794548
- RFP: https://gitlab.com/fdroid/rfp/-/work_items/4580 (Done)
- Fork: https://gitlab.com/washaka81/fdroiddata
- Rama: `com.casthor` → `master` de `fdroid/fdroiddata`

## Políticas F-Droid explícitas (obligatorias)

Estas reglas son vinculantes para cualquier cambio en el repositorio, la
metadata, Fastlane o el MR; el detalle operativo está también en
`AGENTS.md` (sección **F-Droid Policies (Mandatory)**):

1. **Licencia y fuente**: `GPL-3.0-or-later`; todo artefacto se compila
   desde fuente en el buildserver de F-Droid. Prohibido commitear APKs,
   AABs, JARs, blobs nativos o binarios precompilados.
2. **Dependencias externas**: RootEncoder 2.7.2 y RTSP-Server 1.4.1 son
   `srclibs`; los parches de build viven versionados en
   `fdroid/patches/` y se aplican en `prebuild` con `patch -p1` antes de
   publicarlos en Maven Local. Sin `sed` ni reescritura inline en
   `prebuild`.
3. **Buildserver**: no instalar ni descargar JDK. Se usa el JDK 21 del
   buildserver con `compilerOptions.jvmTarget = JVM_17` y sin
   `jvmToolchain(17)`. En `prebuild`/srclibs se invoca `gradle`
   (`gradlew-fdroid`, verifica el SHA-256 del wrapper), no `./gradlew`.
4. **Metadata**: `metadata/com.casthor.yml` es YAML válido, LF, formato
   exacto de `fdroid rewritemeta`; hash de commit completo; solo la
   última versión publicada; sin versiones deshabilitadas; `AutoName`,
   `AuthorName`, `SourceCode`, `IssueTracker`; `AutoUpdateMode: Version`;
   `UpdateCheckMode: Tags`; sin `Summary`/`Description`/changelog/imágenes
   duplicados (vienen de Fastlane upstream). Cada cambio se replica en la
   rama `com.casthor` del fork y en este repo.
5. **Fastlane**: descripción corta/larga, icono 512×512, changelogs
   (`<versionCode>.txt`) y capturas reales de móvil en
   `images/phoneScreenshots/`. Capturas editadas para privacidad: sin IP
   real, credenciales, datos personales ni EXIF.
6. **Descripciones veraces**: Fastlane, README, HUD y código deben
   coincidir; no anunciar features no implementadas. Permisos mínimos y
   sin permisos sin uso; sin anuncios, analytics, telemetría, trackers ni
   dependencias propietarias.
7. **Firma y secretos**: nunca commitear keystores, `local.properties`,
   `.env*`, tokens ni contraseñas. La firma release es condicional: sin
   `~/.android/keystore.properties` ni `KEYSTORE_*`, `assembleRelease`
   produce `app-release-unsigned.apk`. F-Droid firma sus propios builds.
8. **Proceso MR**: plantilla `.gitlab/merge_request_templates/Default.md`,
   título `New app: CasThor RTSP`, una app por MR; fork
   `washaka81/fdroiddata` rama `com.casthor` público y sin protección,
   pipeline verde; no rebasar sin conflictos ni tocar `master` protegida
   de `fdroid/fdroiddata`.
9. **CI obligatoria**: `fdroid lint`, `fdroid rewritemeta`,
   `fdroid build`, `check apk`, `check source code`, `checkupdates`,
   `schema validation`, `tools check scripts` y `git redirect` en verde;
   todo warning/error se corrige o se explica en la descripción del MR.
10. **Hallazgos de revisión**: comentarios de maintainers (`linsui`) y
    tests automáticos (`zengtao227`) son accionables hasta corregirlos y
    re-testearlos, o documentarlos como pendiente con criterio medible.
    No declarar comportamiento runtime verificado sin evidencia de
    dispositivo/emulador o CI.
11. **Desviaciones aceptadas** (no cambiar sin petición del
    maintainer): `srclibs` en lugar de submódulos (RootEncoder/RTSP-Server
    exigen AGP 8.13/Gradle 8.14 frente a AGP 8.5.2/Gradle 8.7 de la app);
    reproducible builds no habilitado (sin `Binaries`/`AllowedAPKSigningKeys`,
    firma con clave de F-Droid). Ambas explicadas en el MR.
12. **Criterio de inclusión**: MR `!52694` en estado `merged` por un
    maintainer y app publicada en el índice de F-Droid.

## Estado

- MR **fusionado (`merged`)** por `linsui` el **2026-12-27 17:25:34 UTC**;
  squash commit `350c698b0e452a3f0db370c948db569f4cef9d7f` («New app:
  CasThor RTSP») en `fdroid/fdroiddata` `master`, que añade
  `metadata/com.casthor.yml`, `srclibs/RootEncoder.yml` y
  `srclibs/RTSP-Server.yml`.
- **2026-12-27 17:15 UTC — retest automático de 1.0.4 (8) favorable**
  (`zengtao227`, nota `4582840683`, APK del job `fdroid build` SHA-256
  `86fa4c5c…d25c`, emulador Android 15 limpio, ffmpeg): bug «Stop stream»
  → START → Home resuelto (3/3); 2 min 40 s en segundo plano con pantalla
  apagada 2/2; control normal 2/2; stop en segundo plano → reabrir → START
  → Home 2/2; sin crashes ni bugs nuevos. H.265 en retrato no probado (sin
  dispositivo físico); login, H.265, landscape y deslizar fuera de
  recientes no re-testeados; cámara/micrófono reales, VLC, OBS, NVR, horas
  de streaming y dispositivo físico no probados.
- **2026-12-27 17:25 UTC — sugerencia de `linsui` aplicada**: eliminó la
  línea `WebSite: https://github.com/washaka81/CasThor-RTSP` de
  `metadata/com.casthor.yml` (duplicaba `SourceCode`), commit
  `311d4f5465577d329839320e3a44b1381b1aa30f` («Apply 1 suggestion(s) to 1
  file(s)») en la rama del fork; espejo local sincronizado. Sin cambios en
  `Builds`, `prebuild`, srclibs ni commit de la app (`8fcf856`).
- **2026-12-27 17:25:35 UTC — RFP `#4580`** marcado **Done** por `linsui`.
- **Publicación en el índice F-Droid: pendiente** al cierre (consulta
  2026-12-27 18:40 UTC): `https://f-droid.org/en/packages/com.casthor/`
  responde HTTP 404, `com.casthor` no está en `index-v2.json` ni en
  `api/v1/packages/com.casthor`; falta el ciclo de build/publicación de
  F-Droid.
- **Pipelines**: última verde previa al merge `3252466204` `success` (9/9
  jobs, sha `7394a9c2`, metadata previa al ajuste de `WebSite`); pipeline
  del commit `311d4f54` (`3252793807`) `canceled` con 9/9 jobs cancelados
  al fusionar; pipeline de `master` para el squash commit (`3252794548`)
  `canceled`; ninguna `failed`.
- **Hilo resoluble sin resolver**: 1 (retest `9e1870d4…`, con el «Thanks!»
  de `linsui` y el retest favorable de 1.0.4); sin acción pendiente.
- Etiquetas actuales del MR: `New App`, `review-requested` (MR ya
  fusionado).
- Título: `New app: CasThor RTSP`.
- Descripción: plantilla oficial de F-Droid completa y actualizada a 1.0.3.
- **2026-12-27** — publicada la release **`1.0.4` (`versionCode 8`)**,
  commit `2c8942d26d0fb87e795fbb39305264137f13e174`, tag anotado
  `v1.0.4` y GitHub Release
  <https://github.com/washaka81/CasThor-RTSP/releases/tag/v1.0.4>; `main`
  subido a `origin` (`db12595..2c8942d`). Incluye el fix `ddcc23b`
  (`ensureForeground()`) verificado en Moto G85 5G (Android 16) 3/3 y el
  changelog Fastlane `8.txt`.
- **2026-12-27** — `metadata/com.casthor.yml` actualizado a `1.0.4` (8),
  commit `2c8942d`, sin cambios de formato tras `fdroid rewritemeta`, en
  el espejo del repo (`e7b156a`) y en la rama `com.casthor` del fork
  `washaka81/fdroiddata` (`6d4e05b6e`); pipeline `3252438227` en
  `success` (9/9 jobs, incluidos `fdroid build` y `check apk`).
  Después el commit de metadata se actualizó al commit de `main`
  `8fcf8569e839120acc4e0a6f301a932942bd3573` (docs/acta sobre el release
  `2c8942d`): fork `7394a9c22483d4147304372994ae9e6122d3c22a`, espejo
  `576fc45`, pipeline `3252466204` `success` (9/9 jobs).
  `prebuild` sin JDK ni blobs: solo `patch -p1` y `gradle`
  (`gradlew-fdroid`) para publicar los srclibs en Maven Local.
  Comentario de respuesta a `zengtao227` publicado (nota `4582315805`).
- **2026-12-27 (08:12 UTC)** — `zengtao227` publicó el **retest
  automático de 1.0.3 (7)** (APK del job `fdroid build`, SHA-256
  `28d6bb85…0aff2`, emulador Android 15 limpio): los 6 puntos del primer
  informe quedan resueltos, pero aparece **un bug nuevo** (ver
  «Mensajes de GitLab» y «Pendientes»), corregido en `ddcc23b` y
  publicado en `1.0.4`.
- **2026-12-25 (19:07 UTC)** — el maintainer **linsui** abrió la
  discusión `79902bca` sobre `metadata/com.casthor.yml`:
  «Can you put these patches in your repo directly?». Se movieron los
  parches propios al repositorio, los de srclibs externos a
  `fdroid/patches/`, y el hilo queda respondido y resuelto.
- Pipeline del fork en la rama `com.casthor` (commit `7633dafe`,
  pipeline `3247952293`) con `fdroid build` y `check apk`: verde 9/9.
- **2026-12-25** — añadidas tres capturas reales editadas para
  privacidad en `fastlane/metadata/android/en-US/images/phoneScreenshots/`
  (commit `57ac7e5` en `main`); metadata actualizada al commit `57ac7e5`
  en la rama `com.casthor` del fork (`0dd3e909`). Pipeline
  `3248027560`: <https://gitlab.com/washaka81/fdroiddata/-/pipelines/3248027560>
  (estado al cierre: success, 9/9 jobs en verde).
- **2026-12-25** — publicada la versión `1.0.3` (`versionCode 7`), que
  resuelve los 6 hallazgos del hilo de prueba automatizada de GitLab
  (`discussion 4914d228`). El hilo queda respondido y resuelto.
- Los 9 hilos resolubles del MR están cerrados, incluidos
  «Don't install jdk» y el de los parches directos.
- **2026-11-20 (09:08 UTC)** — el maintainer **linsui** respondió:

  > This MR is mostly ready. We'll test it later. If everything works well
  > we'll merge it. Meantime if you release a new version please update this
  > MR. Currently we have lots of MRs waiting for test, so it will take a
  > long time.

## Mensajes de GitLab (consulta 2026-12-27)

Consultadas las notas del MR `!52694` (`fdroid/fdroiddata`), sus
discusiones, pipelines y el RFP `fdroid/rfp#4580` con `glab api`:

- **2026-12-27 17:15 UTC — `zengtao227`, retest automático de 1.0.4 (8)**
  (nota `4582840683`, APK del job `fdroid build` SHA-256
  `86fa4c5c…d25c`, emulador Android 15 limpio, visor ffmpeg):
  - **Bug «Stop stream» → START → Home resuelto**: vídeo y audio en 3/3
    intentos; 2 min 40 s en segundo plano con pantalla apagada (revisado
    cada 30 s) en 2/2 runs, también tras reabrir la app; control normal
    2/2; «Stop stream» en segundo plano → reabrir → START → Home 2/2.
  - Tras el stop el servicio no estaba iniciado y la notificación había
    desaparecido; tras el nuevo START, `dumpsys` mostró
    `isForeground=true` y `startRequested=true`, y la notificación volvió.
    «Stop stream» seguido de Home sin nuevo START detuvo el servicio.
  - **Sin crashes y sin bugs nuevos** esta ronda. En la anterior hubo 3
    crashes en el driver gráfico del emulador.
  - **Información adicional**: en una ejecución larga un segundo emulador
    sobrecargó la máquina y solo llegó audio; al apagarlo no volvió a
    ocurrir (atribuido a la máquina). H.265 en retrato no probado (sin
    dispositivo físico). No re-testeados: login, H.265, landscape y
    deslizar fuera de recientes. No probados: cámara/micrófono reales,
    VLC, OBS, NVR, horas de streaming ni dispositivo físico.
- **2026-12-27 17:25 UTC — `linsui` aplicó una sugerencia** en
  `metadata/com.casthor.yml` (nota `4582870989`, resuelta): eliminó
  `WebSite: https://github.com/washaka81/CasThor-RTSP` (línea 6);
  commit `311d4f5465577d329839320e3a44b1381b1aa30f` («Apply 1
  suggestion(s) to 1 file(s)»), empujado a la rama del fork.
- **2026-12-27 14:35 UTC — `linsui`** respondió «Thanks!» (nota
  `4582364174`) al comentario de `washaka81` sobre el fix de 1.0.4.
- **2026-12-27 17:25:34 UTC — `linsui` fusionó el MR `!52694`**: squash
  commit `350c698b0e452a3f0db370c948db569f4cef9d7f` en `fdroid/fdroiddata`
  `master`; añade `metadata/com.casthor.yml`, `srclibs/RootEncoder.yml` y
  `srclibs/RTSP-Server.yml`.
- **2026-12-27 17:25:35 UTC — RFP `#4580`**: `linsui` cambió el estado a
  **Done** (nota de sistema); sin mensajes nuevos desde 2026-10-16 (solo
  el aviso de actualización a 1.0.1).
- **2026-12-27 08:12 UTC — `zengtao227`, retest automático de 1.0.3 (7)**
  (nota `4581331948`, APK del job `fdroid build` SHA-256
  `28d6bb85…0aff2`, emulador Android 15 limpio, visor ffmpeg):
  - **Resueltos los 6 puntos** del primer informe: (1) contraseña sin
    usuario no arranca y avisa, con ambos campos login incorrecto/sin
    login → 401; (2) vídeo en segundo plano 3/3 tras Home, 2/2 con
    pantalla apagada, sigue a los 2,5 min y tras deslizar la app fuera de
    recientes; (3) cámara liberada y servicio detenido al salir sin
    stream o con «Stop stream»; (4) retrato 1080×1920 llena el encuadre;
    (5) descripción de un solo stream y preferencias sin usuario ni
    contraseña; (6) permisos sin uso eliminados y textos en inglés.
  - **Bug nuevo (3/3 intentos)**: tras pulsar **Stop stream** en la
    notificación con la app en pantalla, el siguiente START emite pero
    la notificación no vuelve; al pulsar Home el stream termina sin
    aviso. Causa sugerida por el tester: `shutdownService()` llama a
    `stopForeground()`/`stopSelf()`, la Activity mantiene el servicio
    solo por binding y `startServer()` no lo arranca de nuevo como
    foreground; al desligar `onStop()` Android destruye el servicio.
  - **Información adicional**: H.265 funciona en landscape (1920×1080);
    en retrato falla en el emulador con «Unsupported video resolution»
    (1080p y 720p) por el encoder software del emulador; 3 crashes al
    cerrar un stream, atribuidos al driver gráfico del emulador
    (`libOpenglCodecCommon`). No probados: otras resoluciones/FPS H.264,
    orientación en landscape, calidad real de cámara/micrófono, VLC,
    OBS, NVR, horas de streaming ni dispositivo físico.
- **2026-12-26 15:54 UTC — `linsui`** (nota `4578689509`): repite que
  el MR está casi listo, que lo probarán más tarde y que hay una cola
  larga de MRs; pide mantener el MR actualizado si se publica una versión
  nueva.
- **Pipelines**: `3252466204` `success` (9/9 jobs, sha `7394a9c2`,
  última verde previa al merge); `3252793807` `canceled` (9/9 jobs
  cancelados, commit `311d4f54`, rama del MR) al fusionar;
  `3252794548` `canceled` (pipeline de `master` para el squash commit).
  Ninguna `failed`.
- **Hilos resolubles**: 1 sin resolver (discusión `9e1870d4…` del retest,
  con el «Thanks!» de `linsui` y el retest favorable de 1.0.4); sin
  acción pendiente. **Etiquetas**: `New App`, `review-requested`.

## Contenido enviado

- `metadata/com.casthor.yml`
- `srclibs/RootEncoder.yml`
- `srclibs/RTSP-Server.yml`
- `fastlane/metadata/android/en-US/images/phoneScreenshots/` (desde el
  commit `57ac7e5` del repo de la app): `01-stream-rtsp-hud.png`,
  `02-fullscreen-landscape.png`, `03-auth-validation.png`

Metadata de la app:

- Versión: `1.0.4` (`versionCode 8`).
- Commit en metadata: `8fcf8569e839120acc4e0a6f301a932942bd3573`
  (`main`; incluye el release `2c8942d` con el fix `ddcc23b`, changelog
  Fastlane `8.txt` y capturas, más docs/acta posteriores); el tag anotado
  `v1.0.4` apunta a `2b86fb298e496a01be56f8c8d079ee4196ceedea`.
- `AutoUpdateMode: Version`, `UpdateCheckMode: Tags`.
- `AutoName: CasThor RTSP`.
- Sin `WebSite` (eliminada por sugerencia de `linsui` antes del merge;
  duplicaba `SourceCode`); espejo local idéntico a `fdroid/fdroiddata`
  `master`.
- Sin `Summary` ni `Description` duplicados: se usan los de Fastlane en
  `fastlane/metadata/android/en-US/`.
- `prebuild` sin `sed`: aplica `fdroid/patches/rootencoder.patch` y
  `fdroid/patches/rtsp-server.patch` a los srclibs y los publica en
  Maven Local.

## Correcciones aplicadas durante la revisión

1. **Plantilla del MR**: la descripción original era texto libre. Los
   revisores cerraron el MR por no usar
   `.gitlab/merge_request_templates/Default.md`; no era un problema del
   archivo `metadata/com.casthor.yml`, que ya existía.
2. **Título**: `New App: CasThor RTSP (com.casthor)` →
   `New app: CasThor RTSP`.
3. **Metadata duplicada**: se eliminaron `Summary` y `Description` del
   YAML y se añadió `AutoName`; el texto viene del repositorio upstream.
4. **`AutoUpdateMode`**: `Version v%v` no es válido para el esquema; debe
   ser `Version`.
5. **`fdroid rewritemeta`**: se aplicó el formato exacto que genera la
   herramienta, incluidas las líneas largas de `sed` y los espacios
   finales que conserva el emisor YAML.
6. **JDK de los srclibs**: el buildserver de F-Droid (trixie) solo trae
   JDK 21, pero `RootEncoder` y `RTSP-Server` declaran
   `jvmToolchain(17)`. Se elimina esa referencia y se fija únicamente
   `compilerOptions.jvmTarget = JVM_17`; Gradle usa el JDK 21 del
   buildserver y genera bytecode 17. No se instala ni descarga ningún JDK.
7. **Comentario inline de linsui (línea 45)**: `./gradlew` →
   `gradle` en los dos srclibs. El buildserver expone `gradlew-fdroid`
   como `gradle`, que lee la versión del wrapper y verifica el SHA-256
   de la distribución; no se usa el JAR del wrapper.
8. **Sin rutas de JDK en el proyecto**: se eliminó
   `org.gradle.java.home=/usr/lib/jvm/java-17-openjdk` de
   `gradle.properties` en `main`; el `sed` del `prebuild` se eliminó al
   aplicar los parches directamente en el repo (punto 10).
9. **Hallazgos del test automatizado (1.0.3 / 7)**: se atendieron los 6
   puntos del hilo `4914d228`:
   - **Credenciales**: si solo se rellena usuario o contraseña, la app
     rechaza iniciar el stream y avisa; ya no se persiste el usuario (se
     limpia `last_user` de versiones anteriores) y los campos de
     credenciales no se guardan en el estado de la actividad.
   - **Stream en segundo plano**: el servicio usa `RtspServerStream` con
     salida EGL offscreen; al ocultar la app o apagar la pantalla solo se
     desacopla la vista previa y el vídeo sigue transmitiendo. La
     notificación incluye la acción **Stop stream** y el servicio se
     detiene si no hay stream activo.
   - **Cámara al salir**: al salir sin stream o tras «STOP STREAM» se
     libera la vista previa, el servicio y la cámara; se añade
     `onTaskRemoved`.
   - **Retrato**: `prepareVideo` se prepara con rotación 90 cuando el
     dispositivo está en vertical, eliminando la banda negra del 44 %.
   - **Descripción y HUD**: HUD de un único stream (`RTSP:` y aviso de
     misma ruta para `/live`); Fastlane y README actualizados; changelog
     `7.txt`.
   - **Permisos y textos**: eliminados `WAKE_LOCK`,
     `ACCESS_NETWORK_STATE` y `ACCESS_WIFI_STATE`; añadido
     `FOREGROUND_SERVICE_MICROPHONE` para audio en segundo plano;
     mensajes de error y cadenas traducidos a inglés.
   - Verificación local: `assembleDebug`, `lintDebug` y
     `assembleRelease` (con `signingConfig` eliminado como en F-Droid)
     completados correctamente.
10. **Parches directos en el repo (comentario de linsui, 25/12
    19:07 UTC)**: se eliminaron todos los `sed` del `prebuild`:
    - En el repo propio: `mavenLocal()` antes de JitPack en
      `build.gradle` y firma release condicional en `app/build.gradle`
      (sin `~/.android/keystore.properties` ni `KEYSTORE_*` genera
      `app-release-unsigned.apk`; el build normal sigue usando JitPack
      si no hay artefactos locales).
    - En srclibs externos (`RootEncoder@2.7.2`, `RTSP-Server@1.4.1`):
      parches versionados en `fdroid/patches/rootencoder.patch` y
      `fdroid/patches/rtsp-server.patch` (grupo local
      `com.github.pedroSG94.RootEncoder`, artifact `RTSP-Server`,
      `mavenLocal()` en `settings.gradle.kts` y `jvmTarget` 17 sin
      `jvmToolchain(17)`); el `prebuild` solo los aplica y publica en
      Maven Local. El commit de metadata pasa a `1dc68e0`.
11. **Capturas reales editadas para privacidad**: se añadieron tres PNG
    del Moto G85 5G en `fastlane/metadata/android/en-US/images/phoneScreenshots/`
    (commit `57ac7e5`): `01-stream-rtsp-hud.png` (1080×2400, streaming
    con HUD), `02-fullscreen-landscape.png` (2400×1080, pantalla
    completa) y `03-auth-validation.png` (1080×2400, validación de
    credenciales). Preview de cámara difuminada con blur gaussiano,
    IP local sustituida por `192.168.1.50` en HUD y log, usuario `admin`
    cambiado a `user`; PNG RGB sin EXIF. Metadata del fork actualizada
    al commit `57ac7e5` (`0dd3e909`).
12. **Release 1.0.4 (8) — fix «Stop stream» del retest**: se corrigió
    `RtspServerService.startServer()` con `ensureForeground()` para
    re-promover el foreground service si `shutdownService()` había hecho
    `stopForeground()`/`stopSelf()` con la Activity aún enlazada. Bump a
    `versionCode 8`/`versionName 1.0.4`, `MainActivity.APP_VERSION`,
    changelog Fastlane `8.txt`, tag `v1.0.4` y GitHub Release. Metadata
    del mirror (`e7b156a`) y del fork (`6d4e05b6e`) apunta al commit
    `2c8942d`; sin JDK ni blobs añadidos (`prebuild` sigue usando solo
    `patch -p1` y `gradle`/`gradlew-fdroid`).
13. **Ajuste final y merge (27/12/2026)**: `linsui` eliminó la línea
    `WebSite` de `metadata/com.casthor.yml` (commit `311d4f54` en la rama
    del fork); el retest automático de 1.0.4 (8) fue favorable (bug
    «Stop stream» + Home resuelto, sin bugs nuevos); el MR `!52694` se
    fusionó como squash commit `350c698b` con metadata y srclibs, y el
    RFP `#4580` pasó a Done. Espejo local sincronizado y documentación
    actualizada (acta `009`).

## Pendientes que puede plantear el revisor

Quedaron explicados en la descripción del MR y no bloquearon el merge:

- **Submódulos**: la plantilla pide repos externos como submódulos en
  lugar de `srclibs`. `RootEncoder` y `RTSP-Server` siguen como `srclibs`
  porque deben publicarse en Maven Local antes de compilar la app.
- **Reproducible builds**: no habilitado. F-Droid firmaría el APK con su
  clave; no hay `Binaries` ni `AllowedAPKSigningKeys`.
- **Etiqueta `waiting-on-response`**: ya no está puesta en el MR a
  2026-12-27 (etiquetas actuales: `New App`, `review-requested`).

## Bug del retest (2026-12-27): corregido y publicado en 1.0.4

- **Bug «Stop stream» en notificación** — **corregido en `ddcc23b`** y
  publicado en **`1.0.4` (`versionCode 8`, commit `2c8942d`)**
  (`RtspServerService.startServer()` llama a `ensureForeground()`:
  `startForegroundService`/`startService` + `startForeground` con
  notificación «CasThor RTSP - Streaming» para re-promover el servicio
  tras `stopForeground()`/`stopSelf()` de `shutdownService()`).
  Verificado en Moto G85 5G (`ZN3223PZC8`, Android 16) con el camino del
  tester: «Stop stream» desde la notificación con la app en pantalla →
  servicio bound-only sin foreground/`startRequested=false` → START
  STREAM → notificación reaparece (`isForeground=true`,
  `startRequested=true`) → Home → servicio foreground y `ffprobe`
  H.264 1080×1920 + AAC tras ≥2,5 min; 3/3 intentos correctos.
  **Re-test resuelto**: retest automático de 1.0.4 (8) del 2026-12-27
  17:15 UTC favorable (3/3, 2/2, 2/2 y 2/2; sin bugs nuevos ni crashes);
  ver «Mensajes de GitLab».
- **H.265 en retrato** — criterio: validar en dispositivo físico con
  encoder hardware si funciona a 1080p/720p; si no, documentar límite.
- **Crashes del emulador al cerrar stream** — atribuidos al driver
  gráfico del emulador; validar en dispositivo físico que no ocurren.

## Auditoría de políticas (2026-12-27)

| Punto | Estado |
|---|---|
| Plantilla del MR y título | ✅ |
| Pipeline `fdroid build` + `check apk` | ✅ pipeline `3252466204` `success` (9/9 jobs, previa al merge); pipelines del merge `canceled`, ninguna `failed` |
| Sin instalar JDK adicional | ✅ sin toolchain JDK; JDK 21 del buildserver, target 17 |
| `gradle` en vez de `./gradlew` en los srclibs | ✅ `gradlew-fdroid` con checksum |
| Metadata válida, última versión, commit completo | ✅ 1.0.4 (8), commit `8fcf856`; `WebSite` eliminada por `linsui` (`311d4f54`); espejo idéntico a `master` |
| Prebuild sin `sed`; parches versionados en `fdroid/patches/` | ✅ |
| Sin JDK blobs ni descargas de JDK | ✅ solo JDK del buildserver, `jvmTarget 17`, `gradle`/`gradlew-fdroid` |
| Fastlane: resumen, descripción, icono 512×512, changelog 8 | ✅ |
| Capturas de móvil | ✅ 3 PNG editadas para privacidad en `phoneScreenshots/` |
| Repos externos como submódulos | ⚠️ `srclibs` justificados por las versiones de Gradle; aceptado en el merge |
| Reproducible builds | ⚠️ sin APKs de referencia; F-Droid firmaría con su clave; aceptado en el merge |
| Hallazgos del retest automático | ✅ 6/6 resueltos; bug «Stop stream» + Home corregido en 1.0.4 (`ddcc23b`/`2c8942d`) y re-test de 1.0.4 favorable (2026-12-27 17:15 UTC, sin bugs nuevos ni crashes) |
| MR `!52694` fusionado | ✅ `merged` por `linsui` el 2026-12-27 17:25:34 UTC; squash commit `350c698b`; añade metadata y srclibs |
| RFP `#4580` | ✅ `Done` por `linsui` el 2026-12-27 17:25:35 UTC |
| Publicación en el índice F-Droid | ⏳ pendiente del ciclo de build/publicación; página HTTP 404 y `com.casthor` ausente de `index-v2.json`/API al cierre (18:40 UTC) |

## Próximos pasos

- **Inclusión F-Droid**: esperar el ciclo de build/publicación; criterio
  medible: `https://f-droid.org/en/packages/com.casthor/` responde 200 y
  `com.casthor` aparece en `index-v2.json` con `versionCode 8` (1.0.4). Si
  el build falla, corregir metadata/código solo según lo que pida F-Droid.
- **No abrir una versión nueva** (bump en `app/build.gradle`, tag, release,
  metadata y pipeline) hasta que exista un cambio de código o una petición
  concreta del maintainer.
- **Mantener el espejo** `metadata/com.casthor.yml` idéntico a
  `fdroid/fdroiddata` `master`; ya sincronizado tras eliminar `WebSite`.
- **Validaciones de hardware pendientes**: H.265 en retrato en dispositivo
  físico; crashes de cierre en dispositivo físico; térmica 30 min a 1080p,
  estabilidad 2K/1440p y persistencia de FPS en Moto G85.
- **Historial**: el MR ya está fusionado; conservar la rama `com.casthor`
  del fork y este documento como registro. No modificar `master` de
  `fdroid/fdroiddata` sin petición de un maintainer.

## Cómo actualizar el MR (referencia histórica)

El MR `!52694` ya está fusionado; estos comandos quedan como referencia si
F-Droid solicita seguimiento en un MR nuevo:

```bash
git clone --branch com.casthor https://gitlab.com/washaka81/fdroiddata.git
cd fdroiddata
# editar metadata/com.casthor.yml o srclibs/
git add metadata/com.casthor.yml
git commit -m "F-Droid: ..."
git push origin com.casthor
```

El push lanza una pipeline nueva en el fork. Para consultarla:

```bash
glab ci status --wait -R washaka81/fdroiddata --branch com.casthor
```

Para actualizar la descripción:

```bash
glab mr update 52694 -R fdroid/fdroiddata \
  --description-file <archivo.md>
```

## Entorno y credenciales

- `glab` instalado en `~/.local/bin/glab` (v1.131.0).
- Sesión de GitLab iniciada como `washaka81` mediante OAuth device flow;
  el token se guarda en el keyring del sistema, no en el repositorio.
- Git configurado para usar `glab auth git-credential` en `gitlab.com`:
  `git config --global credential.https://gitlab.com.helper '!glab auth git-credential'`.
- No hay tokens ni secretos en el repositorio.

## Historial de commits de la rama

- `073f8ae7` — descripción fiel a la implementación real.
- `a60480ec` — limpieza de metadata (`Summary`/`Description`, `AutoName`).
- `82b9a4dd` — corrección de esquema y primer intento de toolchain
  (superseded).
- `425334d6` — primer ajuste de toolchain (superseded).
- `f1c058fa` — JDK del buildserver con target 17, sin instalar nada;
  pipeline verde.
- `c1b1254a` — `gradle` en los srclibs (comentario de linsui) y sin
  referencias a toolchain JDK; `fdroid build` validado.
- `28b642f9` — conserva el formato de `rewritemeta` del CI (los `sed`
  largos vuelven a ir divididos); pipeline verde anterior.
- `d70984a0` — release 1.0.3 (7): correcciones de los 6 hallazgos del
  test automatizado de GitLab (streaming en segundo plano, cámara,
  retrato, autenticación, permisos y textos); tag `v1.0.3`.
- `f3ba5ccc` — metadata de `com.casthor` actualizada a 1.0.3 (7) y
  commit `d70984a0`; pipeline verde anterior.
- `1dc68e093` — `build: aplicar parches de F-Droid directamente en el
  repo` (`main`): `mavenLocal()`, firma condicional y `fdroid/patches/`.
- `7633dafe` — metadata de `com.casthor` con commit `1dc68e0` y
  `prebuild` solo con `patch` + publicación Maven Local; pipeline
  `3247952293`.
- `57ac7e50` — `docs: añadir tres capturas de pantalla editadas para
  privacidad` (`main`): PNG en `fastlane/.../phoneScreenshots/`.
- `0dd3e909` — metadata de `com.casthor` con commit `57ac7e5` y
  capturas en el repo de la app; pipeline `3248027560`.
- `2c8942d26` — release `1.0.4` (8): fix `ddcc23b`
  (`ensureForeground()`), `versionCode 8`/`versionName 1.0.4`, changelog
  Fastlane `8.txt` y GitHub Release `v1.0.4`.
- `6d4e05b6e` — metadata de `com.casthor` a `1.0.4` (8), commit
  `2c8942d26d0fb87e795fbb39305264137f13e174`; pipeline `3252438227`.
- `7394a9c224` — metadata de `com.casthor` al commit de `main`
  `8fcf8569e839120acc4e0a6f301a932942bd3573`; pipeline `3252466204`
  `success`.
- `311d4f546` — «Apply 1 suggestion(s) to 1 file(s)» (`linsui`, 17:25
  UTC): elimina la línea `WebSite` de `metadata/com.casthor.yml`; cabeza
  de la rama `com.casthor` del fork antes del merge.
- `350c698b0` — «New app: CasThor RTSP» (squash merge de `linsui` en
  `fdroid/fdroiddata` `master`, 17:25:34 UTC): añade
  `metadata/com.casthor.yml`, `srclibs/RootEncoder.yml` y
  `srclibs/RTSP-Server.yml`.
