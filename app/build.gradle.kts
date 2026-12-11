// build.gradle do módulo "app"
// Obs.: a partir do AGP 9 o suporte a Kotlin já vem embutido no plugin Android,
// por isso não é preciso aplicar o plugin "org.jetbrains.kotlin.android".
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")       // compilador do Jetpack Compose
    id("org.jetbrains.kotlin.plugin.serialization") // gera os serializadores do kotlinx.serialization
}

android {
    namespace = "com.example.receitas"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.receitas"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "2.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Toda a interface é feita em Compose (sem layouts XML nem ViewBinding)
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Compose (as versões das bibliotecas vêm do BOM)
    val composeBom = platform("androidx.compose:compose-bom:2026.12.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core:1.7.8")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.activity:activity-compose:1.13.0")

    // ViewModel + integração com Compose e com o Navigation 3
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-navigation3:2.11.1")

    // Navigation 3
    implementation("androidx.navigation3:navigation3-runtime:1.2.2")
    implementation("androidx.navigation3:navigation3-ui:1.2.2")

    // Coroutines e serialização JSON
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")

    // Testes de unidade
    testImplementation("junit:junit:4.13.2")
}
