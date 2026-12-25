# Protocolo de cierre de sesión — CasThor RTSP

El cierre de una sesión deja el proyecto en siete pasos, en este orden:

1. **Acta numerada** `docs/NNN-cierre-sesion-YYYY-MM-DD.md` (siguiente
   correlativo libre) con: qué se hizo, estado verificado al cerrar,
   verificación ejecutada con números, pendientes con criterio congelado y
   documentos/artefactos. No se reescriben actas anteriores.
2. **CHANGELOG** actualizado en la misma sesión (`CHANGELOG.md`): bajo
   `[Unreleased]` o en la versión publicada, entradas cortas que enlazan al
   acta, al tag o a la release correspondiente.
3. **README al día**: sección «Estado operativo», versión/release actual y
   lista de documentación con la entrada del acta nueva. Sincronizar también
   `AGENTS.md` si cambian comandos, arquitectura o reglas, y `avances.txt`
   como resumen operativo en texto plano.
4. **Verificación ejecutada y pegada con números**: `./gradlew assembleDebug`,
   `./gradlew lintDebug`, `./gradlew assembleRelease` con `signingConfig`
   eliminado (estilo F-Droid cuando el cambio toque código/build), estado y
   jobs de la pipeline de F-Droid si se tocó metadata, `git status` (limpio,
   o lista explícita de lo pendiente de commit) y revisión de que no hay
   secretos, keystores, `local.properties` ni tokens en el diff. Los warnings
   preexistentes se anotan con causa, no se ocultan.
5. **Bucles autónomos y esperas externas declarados**: cada timer/servicio
   que quede corriendo solo se lista con su cadencia y próxima ejecución; en
   este proyecto no hay timers propios. Las esperas externas (cola de prueba
   del MR de F-Droid, revisión de un maintainer) se listan con la acción
   siguiente. Nada del cierre puede depender de una sesión abierta.
6. **Invariantes y pendientes congelados**: cerrar una sesión no cambia el
   estado del MR ni publica una release nueva sin tag/metadata/pipeline; los
   invariantes de seguridad siguen intactos (credenciales nunca persistidas,
   autenticación con usuario y contraseña, permiso FGS `camera|microphone`).
   Los pendientes se formulan como criterios medibles con fecha o umbral
   (por ejemplo capturas reales en `phoneScreenshots/`, prueba térmica de
   30 min a 1080p, estabilidad 1440p en Moto G85, FPS persistido validado;
   merge del MR `!52694` en estado `merged` por un maintainer).
7. **Commits de la sesión**: un commit por pieza con mensaje
   conventional-commits y el acta en el último (o entremezclado si es
   documentación). Si al cerrar queda trabajo sin commitear, el acta lo dice
   expresamente en la sección de estado/verificación en vez de darlo por
   integrado. Nunca se commitean secretos ni artefactos ignorados.

## Artefactos de cierre

- `docs/NNN-cierre-sesion-YYYY-MM-DD.md` — acta de la sesión.
- `CHANGELOG.md` — cambios de la versión/release.
- `README.md` — estado operativo, features y lista de documentos.
- `docs/F-DROID.md` — estado del MR, pipeline, incidencias y próximos pasos.
- `avances.txt` — resumen operativo (logros, pendientes, notas técnicas).
- `AGENTS.md` — comandos, arquitectura y reglas para agentes.
