# Notarea — reglas del proyecto

App Android ligera de tareas y notas. Kotlin + Jetpack Compose + Room, minSdk 26.
applicationId `io.github.lkboto.notarea`. Licencia GPL-3.0.

**Fases y pasos: `PLAN.md`.** Léelo al empezar (primero «⚠️ A medias»), márcalo al avanzar
y actualízalo con cada decisión.

## Prioridades (por orden)
1. Rápida y ligera (poca RAM y almacenamiento; solo crecen las notas).
2. Muy sencilla de usar.
3. Código fácil de mantener.
Avisar al usuario ANTES de cualquier decisión que vaya contra la 1 o la 2.

## Usuario
- Estudiante de DAW, nuevo en Kotlin: explicar en español las decisiones importantes.
- Trabaja en Windows 11: pasos uno a uno con comandos exactos para Windows.
- Móvil de pruebas: Moto g14.

## Alcance
- Solo lo pedido. Mejoras: proponerlas, no implementarlas.
- Sin login, servidor, pagos ni sincronización (vendrán más adelante en módulo aparte;
  el permiso de pago se comprobará en el servidor, nunca solo en la app).
- No copiar ni traducir código de github.com/Lkboto/Taskee (solo referencia funcional).

## Arquitectura
- Pantalla → ViewModel → repositorio → Room. Sin casos de uso mientras no hagan falta.
- Inyección manual (`AppContainer`), sin Hilt ni similares.
- `domain/` sin dependencias de Android.
- Mínimas librerías; justificar cada una. Versiones en `gradle/libs.versions.toml`,
  comprobadas en la documentación oficial (nunca de memoria).
- Textos en `res/values/strings.xml` (español).

## Datos
- id UUID en texto; created_at, updated_at, deleted_at (borrado lógico) en ms UTC.
- Cualquier cambio de esquema: actualizar `docs/esquema.sql` y añadir migración de Room.

## Flujo de trabajo
- Una rama por fase y pull request hacia `main`; `main` siempre compila.
- Commits pequeños. Tests de repositorios y ViewModels.
- Nada está terminado sin `./gradlew test assembleRelease` en verde.
- Medir APK, PSS y arranque en frío al final de cada fase → `docs/rendimiento.md`.
  No inventar cifras.
- Parar al final de cada fase y esperar el visto bueno.
- Etiquetas `vX.Y.Z`; versionCode = X*10000 + Y*100 + Z.
- Nunca subir claves, contraseñas ni `local.properties`.
