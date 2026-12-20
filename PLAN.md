# PLAN · Notarea — fases y pasos

Documento de fases de la app. Claude lo lee al empezar cada sesión, lo marca conforme avanza y lo actualiza con cada decisión nueva (regla del `CLAUDE.md` general). Las reglas del proyecto están en `CLAUDE.md`; el esquema, en `docs/esquema.sql`; las medidas, en `docs/rendimiento.md`.

Marcas: `[ ]` pendiente · `[~]` en curso · `[x]` hecho · `[!]` bloqueado.

---

## ⚠️ A medias

**F3.13 · Medición final en el Moto g14 (a medias, 20-12-2026).**
- Hecho: prueba manual en el móvil (18-12): crear con fecha y hora, crear con ✓ del teclado, completar/descompletar, deslizar para borrar + Deshacer, editar título. Funciona.
- Arreglado tras la prueba (commits b38421d y a8ea5be): cierre al abrir la hoja; Intro guarda; Deshacer 10 s; sin rojo en esquinas. 22 tests en verde, sin avisos.
- Falta: el móvil está DESCONECTADO. Cuando el usuario lo conecte y lo deje libre: comprobar que Notarea está delante antes de cada toque (`source /tmp/.../adbs.sh` ya no existe tras reiniciar: recrear el patrón «delante() antes de input»), `adb shell svc power stayon usb`, instalar `app/build/outputs/apk/release/app-release.apk`, comprobar visualmente los 3 arreglos, medir arranque en frío ×5 (esperar a que el sistema compile la app: `adb shell cmd package bg-dexopt-job` o medir tras varios arranques) y PSS, anotar en docs/rendimiento.md, `stayon false`, commit, push y pedir el PR.

## Dónde estamos (18-12-2026)

**Fase 2 cerrada** (PR #1 fusionado). **Fase 3 (tareas)**: código hecho; falta la prueba en el móvil y medir (F3.13).

---

## Cómo se trabaja
- Una rama por fase (`fase-N-nombre`) y pull request hacia `main`; `main` siempre compila.
- Nada está terminado sin `./gradlew test assembleRelease` en verde.
- Al final de cada fase: medir APK, PSS y arranque en frío en el Moto g14 → `docs/rendimiento.md` (sin inventar cifras).
- **Parar al final de cada fase**, enseñar el resultado y esperar el visto bueno.
- Entorno en Linux: `export JAVA_HOME=~/.local/opt/jdk-21.0.13.1+2 ANDROID_HOME=~/Android/Sdk`. No hay `gh`: el usuario abre y fusiona los PR desde el navegador.

---

## Fase 1 · Plan, estructura y esquema (sin código) — HECHA

- [x] **F1.01** Preguntar nombre, applicationId y visibilidad del repositorio — 18-12-2026
- [x] **F1.02** Presentar el plan: arquitectura, carpetas, esquema, pantallas, librerías, recordatorios, Git y firma — 18-12-2026
- [x] **F1.03** Decisiones del usuario: nombre **Notarea**, `io.github.lkboto.notarea`, repo público, licencia GPL-3.0, notas **con título** (opcional) — 18-12-2026
- [x] **F1.04** Primer commit en `main`: `CLAUDE.md`, `docs/esquema.sql`, `LICENSE`, `.gitignore` — 18-12-2026, b24d5de

## Fase 2 · Proyecto base que compile y se abra en el móvil (rama `fase-2-base`)

- [x] **F2.01** Instalar JDK 21 y Android SDK sin sudo (`~/.local/opt`, `~/Android/Sdk`) — 18-12-2026
- [x] **F2.02** Gradle: wrapper 9.9.4, AGP 9.5.3, Kotlin 2.5.0, Compose BOM 2026.12.00, R8 y reducción de recursos en release, `compileSdk` 37.2 — 18-12-2026, 161efcf
- [x] **F2.03** App mínima: `MainActivity`, tema claro/oscuro, pestañas Tareas | Notas con texto «No hay…», icono propio — 18-12-2026, 1089a15
- [x] **F2.04** Conectar el repositorio `github.com/Lkboto/Notarea` (el usuario añadió la clave SSH) y subir `main` y `fase-2-base` — 18-12-2026
- [x] **F2.05** Instalar en el Moto g14, comprobar que se abre; pestaña no elegida en gris — 18-12-2026, c5ec9d2
- [x] **F2.06** Medir y anotar en `docs/rendimiento.md`: APK 0,84 MB, PSS 28,3 MB, arranque 302 ms — 18-12-2026
- [x] **F2.07** README generado con la skill `generar-readme` — 18-12-2026, 5629974
- [x] **F2.08** El usuario abre el PR, lo revisa y lo fusiona — 18-12-2026, PR #1 (f4d97fd)
- [x] **F2.09** Visto bueno de la fase 2 — 18-12-2026 («comienza con la fase 3»)

## Fase 3 · Tareas (rama `fase-3-tareas`, sale de `main` tras F2.08)

- [x] **F3.01** `git switch main && git pull && git switch -c fase-3-tareas` — 18-12-2026
- [x] **F3.02** `domain/`: modelo `Task`, interfaces `Clock` e `IdGenerator` (Kotlin puro, sin Android) — 18-12-2026, 1d30a23
- [x] **F3.03** `data/local/`: `TaskEntity`, `TaskDao`, `NotareaDatabase` (Room, `exportSchema` a `app/schemas/`), conversión entidad ↔ modelo. Comprobar que coincide con `docs/esquema.sql` — 18-12-2026, 1d30a23
- [x] **F3.04** `AppContainer` (inyección manual) creado en `Application` — 18-12-2026, 1d30a23
- [x] **F3.05** `TaskRepository`: crear, editar, completar/descompletar (`completed_at`), borrar lógico (`deleted_at`) y deshacer; todo cambio actualiza `updated_at` — 18-12-2026, 1d30a23
- [x] **F3.06** Purga al abrir la app: borrar de verdad las filas con `deleted_at` de hace más de 30 días — 18-12-2026, e45b1d9
- [x] **F3.07** `TasksViewModel` con estado de la lista (pendientes arriba por fecha, sin fecha al final; completadas abajo, tachadas) — 18-12-2026, e45b1d9
- [x] **F3.08** Pantalla de lista: casilla para completar, borrar deslizando o con botón, Snackbar «Deshacer» — 18-12-2026, c65a5f8
- [x] **F3.09** Hoja inferior de crear/editar: título, fecha y hora opcionales (selectores Material 3); el interruptor de recordatorio se deja **sin función** hasta la fase 5 — 18-12-2026, c65a5f8
- [x] **F3.10** Textos en `res/values/strings.xml` — 18-12-2026, c65a5f8
- [x] **F3.11** Tests: `TaskRepository` (Robolectric + Room) y `TasksViewModel` (coroutines-test, reloj e IDs falsos) — 18-12-2026, e45b1d9
- [x] **F3.12** `./gradlew test assembleRelease` en verde y sin avisos — 18-12-2026
- [~] **F3.13** Instalar en el Moto g14 y medir → `docs/rendimiento.md`. Si el arranque pasa de 1000 ms, **preguntar** antes de añadir `profileinstaller`
- [x] **F3.13b** Pasos nuevos tras probar en el móvil: arreglar cierre de la hoja, Intro guarda, Deshacer 10 s, rojo en esquinas — 18/20-12-2026, b38421d, a8ea5be
- [ ] **F3.14** Subir la rama y pedir al usuario que abra y fusione el PR · Usuario
- [ ] **F3.15** Visto bueno de la fase 3 · Usuario

## Fase 4 · Notas (rama `fase-4-notas`)

- [ ] **F4.01** Crear la rama desde `main`
- [ ] **F4.02** `Note` en `domain/`; `NoteEntity`, `NoteDao` (con `title` opcional) y migración de Room si cambia el esquema (actualizar `docs/esquema.sql`)
- [ ] **F4.03** `NoteRepository`: crear, editar, borrar lógico, deshacer, purga a 30 días
- [ ] **F4.04** `NotesViewModel`: lista por última edición; si el título está vacío se muestra la 1.ª línea
- [ ] **F4.05** Editor a pantalla completa que guarda solo al salir; título y texto vacíos = no se guarda
- [ ] **F4.06** Borrar con Snackbar «Deshacer»
- [ ] **F4.07** Tests de repositorio y ViewModel
- [ ] **F4.08** `./gradlew test assembleRelease` en verde; medir en el móvil → `docs/rendimiento.md`
- [ ] **F4.09** PR (lo fusiona el usuario) y visto bueno · Usuario

## Fase 5 · Recordatorios (rama `fase-5-recordatorios`)

- [ ] **F5.01** Crear la rama desde `main`
- [ ] **F5.02** `reminders/`: programador con `AlarmManager` (sin WorkManager)
- [ ] **F5.03** Alarma exacta con `SCHEDULE_EXACT_ALARM` si el sistema lo permite; si no, aproximada y aviso con enlace a los ajustes (no usar `USE_EXACT_ALARM`)
- [ ] **F5.04** Permiso de notificaciones (Android 13+) pedido solo al activar el primer recordatorio
- [ ] **F5.05** Notificación al llegar la hora; al tocarla abre la tarea
- [ ] **F5.06** Reprogramar al reiniciar el móvil, al actualizar la app y al cambiar hora o zona horaria (receptores)
- [ ] **F5.07** Cancelar/reprogramar al editar, completar o borrar la tarea
- [ ] **F5.08** Activar el interruptor de recordatorio de la hoja (exige fecha con hora)
- [ ] **F5.09** Tests del programador; prueba real en el Moto g14 (recordatorio a 2 min, y tras reiniciar el móvil)
- [ ] **F5.10** `./gradlew test assembleRelease` en verde; medir → `docs/rendimiento.md`
- [ ] **F5.11** PR (lo fusiona el usuario) y visto bueno · Usuario

## Fase 6 · GitHub Actions y primera versión para probar (rama `fase-6-ci`)

- [ ] **F6.01** Crear la rama desde `main`
- [ ] **F6.02** Guiar al usuario para crear la clave de firma con `keytool` (en Windows, paso a paso) · Usuario
- [ ] **F6.03** Guardar dos copias seguras de la clave y sus contraseñas (Bitwarden + USB) · Usuario
- [ ] **F6.04** Subir la clave (base64) y contraseñas a GitHub Secrets · Usuario
- [ ] **F6.05** `signingConfig` de release que lee los secretos del entorno; nunca subir clave ni `keystore.properties`
- [ ] **F6.06** `.github/workflows/`: tests + `assembleRelease` + publicar el APK en GitHub Releases al crear una etiqueta `vX.Y.Z`
- [ ] **F6.07** versionCode = X*10000 + Y*100 + Z; etiqueta `v0.1.0`
- [ ] **F6.08** Avisar: hay que desinstalar una vez la versión firmada con la clave debug antes de instalar la definitiva
- [ ] **F6.09** Comprobar que el workflow pasa y la Release tiene el APK; instalarlo en el Moto g14 y medir → `docs/rendimiento.md`
- [ ] **F6.10** PR (lo fusiona el usuario) y visto bueno · Usuario
- [ ] **F6.11** El usuario reparte el enlace a su hermana y amigos; recoger sus peticiones como fases nuevas · Usuario

---

## Más adelante (no empezar sin que el usuario lo pida)
- [ ] Google Play (AAB), mismo applicationId y la clave propia del usuario.
- [ ] Versión de escritorio: Tauri 2 con interfaz web ligera, o Slint si la RAM no convence. Comparte `docs/esquema.sql`.
- [ ] Sincronización de pago: módulo aparte que lee `updated_at`/`deleted_at`; servidor privado en otro repo; el permiso de pago lo comprueba siempre el servidor (también en escritorio). Tener en cuenta Play Billing.

## Mejoras propuestas (sin implementar)
- Descripción opcional en las tareas.
- Recordatorio «X minutos antes».
- Buscar en las notas.

## Decisiones (18-12-2026)
- Nombre Notarea; `io.github.lkboto.notarea`; repo público; GPL-3.0.
- Notas con título opcional; recordatorio a la hora de la tarea; purga a 30 días.
- Un solo módulo Gradle; `domain/` sin Android; inyección manual con `AppContainer`.
- Sin navigation-compose, material-icons-extended, WorkManager, DataStore ni librerías de fechas o UUID.
- `compileSdk` 37.2 (lo exige Compose), `targetSdk` 37, minSdk 26. Solo recursos en español.
- Sin AppCompat. Firma provisional con la clave debug hasta la fase 6.
- Tests de ViewModel: Main = UnconfinedTestDispatcher y Room = StandardTestDispatcher con el mismo planificador (Room no admite Unconfined) — 18-12-2026.
- Room 2.8 ya incluye Flow y suspend: no hace falta `room-ktx` — 18-12-2026.
- Robolectric simula la API 34 (`app/src/test/resources/robolectric.properties`), la del Moto g14 — 18-12-2026.
- Material 3 1.5: `rememberBottomSheetState(Hidden, …)` y `ListItem(onClick) { título }` en vez de las APIs obsoletas — 18-12-2026.
- Test de interfaz con Robolectric abriendo la MainActivity real (`ui-test-junit4`, solo tests); no hace falta `ui-test-manifest` — 18-12-2026.
- Snackbar de Deshacer `Long` (≈10 s): 4 s se quedaba corto — 18-12-2026.
- Iconos de la interfaz como vectores propios en `res/drawable` (Material 3 ya no trae iconos y `material-icons` pesa mucho) — 18-12-2026.
- No copiar código de github.com/Lkboto/Taskee.

## Pendiente de decidir
- Nada por ahora.
