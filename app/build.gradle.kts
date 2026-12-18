plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

// Versión: X.Y.Z  ->  versionCode = X*10000 + Y*100 + Z (siempre creciente).
val versionMajor = 0
val versionMinor = 1
val versionPatch = 0

android {
    namespace = "io.github.lkboto.notarea"
    // Compose 1.13 exige compilar contra la API 37.1 o superior. compileSdk solo afecta a la
    // compilación; los móviles en los que se instala dependen de minSdk.
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "io.github.lkboto.notarea"
        minSdk = 26
        targetSdk = 37
        versionCode = versionMajor * 10000 + versionMinor * 100 + versionPatch
        versionName = "$versionMajor.$versionMinor.$versionPatch"
    }

    buildTypes {
        release {
            isMinifyEnabled = true      // R8: elimina y reduce código no usado
            isShrinkResources = true    // elimina recursos no usados
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            // PROVISIONAL hasta la fase 6: firma con la clave de depuración para poder
            // instalar y medir la release en el móvil. La clave definitiva vendrá de GitHub Secrets.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    androidResources {
        // Solo español: quita las traducciones que traen las librerías (APK más pequeño).
        localeFilters += listOf("es")
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true // Robolectric necesita los recursos
    }
}

room {
    // El esquema exportado se sube al repositorio: sirve para comprobar migraciones.
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
}
