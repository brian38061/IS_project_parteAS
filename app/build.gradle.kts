import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.brian.is_project_v100"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.brian.is_project_v100"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Dirección del backend. Por omisión localhost (celular por USB con `adb reverse tcp:8080 tcp:8080`).
        // Para probar por Wi-Fi, agregar en local.properties (no se sube al repo):
        //   controlmotos.baseUrl=http://192.168.1.50:8080/
        val propiedadesLocales = Properties()
        rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { propiedadesLocales.load(it) }
        val baseUrl = propiedadesLocales.getProperty("controlmotos.baseUrl") ?: "http://localhost:8080/"
        buildConfigField("String", "BASE_URL", "\"$baseUrl\"")
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    flavorDimensions += "perfil"

    productFlavors {
        create("guard") {
            dimension = "perfil"
            applicationIdSuffix = ".guard"
            versionNameSuffix = "-guard"
        }
        create("user") {
            dimension = "perfil"
            applicationIdSuffix = ".user"
            versionNameSuffix = "-user"
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.compose.material:material-icons-extended:1.7.5")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // Solo el flavor user dibuja el QR (sin cámara; el escaneo es del guardia).
    "userImplementation"("com.google.zxing:core:3.5.3")
    // Solo el flavor guard usa la cámara para leer el QR (la app user no pide permiso de cámara).
    "guardImplementation"("androidx.camera:camera-camera2:1.4.2")
    "guardImplementation"("androidx.camera:camera-lifecycle:1.4.2")
    "guardImplementation"("androidx.camera:camera-view:1.4.2")
    "guardImplementation"("com.google.mlkit:barcode-scanning:17.3.0")
}