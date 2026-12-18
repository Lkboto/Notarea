# Notarea

Notarea es una app Android nativa de tareas y notas rápidas, pensada para ser ligera y muy sencilla de usar. Funciona sin conexión y sin cuenta: todos los datos se guardan en el propio móvil. Está dirigida a quien quiere apuntar cosas al momento sin pasar por apps pesadas o con registro. En el estado actual del código existe el proyecto base: la pantalla principal con las pestañas Tareas y Notas, todavía sin funcionalidad; la gestión de tareas, notas y recordatorios está en desarrollo.

## Tecnologías

| Categoría | Tecnología |
|-----------|------------|
| Lenguaje | Kotlin 2.5.0 |
| Frontend | Jetpack Compose (BOM 2026.12.00) |
| Frontend | Material 3 1.5.0 |
| Frontend | Activity Compose 1.13.0 |
| Build | Android Gradle Plugin 9.5.3 |
| Build | Gradle 9.9.4 (wrapper incluido) |
| Build | R8 (reducción de código y recursos en release) |
| Testing | JUnit 4.13.2 |

Plataforma: Android 8.0 (API 26) o superior; compila contra la API 37.2 y apunta a la API 37.

## Requisitos previos

- JDK 17 o superior (probado con Temurin 21).
- Android SDK con la plataforma `android-37.2` y Build Tools 36.0.0. Android Studio los instala solo al abrir el proyecto.
- Git.
- Para probar en un móvil: depuración USB activada y `adb` (incluido en el Android SDK).

## Instalación

1. Clonar el repositorio:

   ```bash
   git clone https://github.com/Lkboto/Notarea.git
   cd Notarea
   ```

2. Abrir la carpeta con Android Studio (crea `local.properties` automáticamente) o crear ese fichero a mano (ver Configuración).

3. Compilar el APK de release:

   ```bash
   # Windows
   gradlew.bat assembleRelease

   # Linux / macOS
   ./gradlew assembleRelease
   ```

   El APK queda en `app/build/outputs/apk/release/app-release.apk`.

4. Instalarlo en un móvil conectado por USB:

   ```bash
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```

## Configuración

El único fichero de configuración local es `local.properties`, en la raíz. No se sube al repositorio.

```properties
sdk.dir=RUTA_A_TU_ANDROID_SDK
```

| Variable | Default | Descripción |
|----------|---------|-------------|
| `sdk.dir` | La crea Android Studio | Ruta del Android SDK. En Windows suele ser `C:\Users\TU_USUARIO\AppData\Local\Android\Sdk`; dentro del fichero, las barras se escriben dobles: `C\:\\Users\\TU_USUARIO\\AppData\\Local\\Android\\Sdk` |

Alternativa: definir la variable de entorno `ANDROID_HOME` con la misma ruta.

Firma: de momento la build de release se firma con la clave de depuración, solo para poder instalarla y medirla. La clave definitiva se configurará mediante secretos de GitHub y nunca se guarda en el repositorio.

## Uso

| Comando | Descripción |
|---------|-------------|
| `./gradlew assembleDebug` | Compila el APK de depuración |
| `./gradlew assembleRelease` | Compila el APK de release (R8 y reducción de recursos activados) |
| `./gradlew installDebug` | Compila e instala la versión de depuración en el móvil conectado |
| `./gradlew test` | Ejecuta los tests unitarios |

En Windows, sustituir `./gradlew` por `gradlew.bat`.

### Medir rendimiento

Con la release instalada y el móvil desbloqueado:

```bash
adb shell am force-stop io.github.lkboto.notarea
adb shell am start -W -n io.github.lkboto.notarea/.MainActivity
adb shell dumpsys meminfo io.github.lkboto.notarea
```

`TotalTime` es el arranque en frío en milisegundos y `TOTAL PSS` la memoria usada. Los objetivos y las mediciones registradas están en `docs/rendimiento.md`.

## Arquitectura del proyecto

```
├── app/
│   ├── build.gradle.kts              # Configuración de la app (SDK, versión, R8)
│   ├── proguard-rules.pro            # Reglas extra de R8
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/io/github/lkboto/notarea/
│       │   ├── MainActivity.kt       # Única Activity; todo lo demás es Compose
│       │   └── ui/
│       │       ├── MainScreen.kt     # Pantalla principal con pestañas Tareas / Notas
│       │       └── theme/            # Colores y tema (color dinámico en Android 12+)
│       └── res/                      # Textos (strings.xml), tema, icono vectorial
├── docs/
│   ├── esquema.sql                   # Esquema SQLite compartido con la futura versión de escritorio
│   └── rendimiento.md                # Objetivos y mediciones en el móvil de pruebas
├── gradle/
│   ├── libs.versions.toml            # Versiones de librerías y plugins en un único sitio
│   └── wrapper/                      # Gradle wrapper (versión fijada y verificada)
├── CLAUDE.md                         # Reglas de trabajo del proyecto
├── LICENSE                           # GPL-3.0
├── build.gradle.kts
└── settings.gradle.kts
```

La arquitectura prevista sigue MVVM con repositorios e inyección de dependencias manual:

```
Pantalla (Compose) -> ViewModel -> Repositorio -> Room (SQLite)
```

Hoy solo existe la capa de pantalla; las demás se incorporan con la gestión de tareas y notas. El esquema de datos ya definido usa identificadores UUID en texto, fechas en milisegundos UTC y borrado lógico (`deleted_at`).
