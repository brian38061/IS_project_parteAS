import java.util.Properties
import java.net.URI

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
        versionCode = 4
        versionName = "1.3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Una sola aplicación; el servidor determina el rol de la cuenta.
        val propiedadesLocales = Properties()
        rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { propiedadesLocales.load(it) }
        val baseUrl = providers.gradleProperty("controlmotos.baseUrl").orNull
            ?: propiedadesLocales.getProperty("controlmotos.baseUrl")
            ?: "https://devshark.com.mx/"
        val endpoint = URI(baseUrl)
        require(endpoint.scheme in listOf("https", "http") && endpoint.host != null
            && endpoint.userInfo == null && endpoint.query == null && endpoint.fragment == null
            && endpoint.path.endsWith("/")) { "controlmotos.baseUrl debe terminar en /" }
        buildConfigField("String", "BASE_URL", "\"" + endpoint.toASCIIString() + "\"")
    }

    buildTypes {
        release {
            buildConfigField("String", "BASE_URL", "\"https://devshark.com.mx/\"")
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
    // El propietario muestra QR; el guardia accede a cámara sólo al operar el escáner.
    implementation("com.google.zxing:core:3.5.3")

    implementation("androidx.camera:camera-camera2:1.4.2")
    implementation("androidx.camera:camera-lifecycle:1.4.2")
    implementation("androidx.camera:camera-view:1.4.2")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
}