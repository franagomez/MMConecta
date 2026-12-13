import java.util.Properties
import java.io.FileInputStream

plugins {
    id("com.android.application")

    id("org.jetbrains.kotlin.plugin.compose")
    alias(libs.plugins.ksp)
}

// Carga las credenciales del keystore desde keystore/keystore.properties
// (archivo real, excluido del repositorio por .gitignore). Si ese archivo
// no existe (por ejemplo, en el computador de otra persona que clona el
// repo), el build de "debug" sigue funcionando igual; solo el APK de
// "release" firmado necesita que este archivo exista.
val keystorePropertiesFile = rootProject.file("keystore/keystore.properties")
val keystoreProperties = Properties()
val keystorePropertiesExisten = keystorePropertiesFile.exists()
if (keystorePropertiesExisten) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

android {
    namespace = "cl.grupo11.mmconecta"
    compileSdk = 35
    defaultConfig {
        applicationId = "cl.grupo11.mmconecta"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (keystorePropertiesExisten) {
            create("release") {
                storeFile = rootProject.file("keystore/${keystoreProperties["storeFile"]}")
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }

    buildTypes {
        release {
            // Sin ofuscar/minificar: la pauta pide un APK de release firmado,
            // no ofuscación, y así evitamos tener que mantener reglas de
            // ProGuard/R8 a dos semanas de la entrega.
            isMinifyEnabled = false
            if (keystorePropertiesExisten) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}


tasks.withType<Test> {
    useJUnitPlatform()
}

dependencies {
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")


    testImplementation("org.junit.jupiter:junit-jupiter:5.11.3")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.11.3")
    testImplementation("io.kotest:kotest-runner-junit5:5.9.1")
    testImplementation("io.kotest:kotest-assertions-core:5.9.1")
    testImplementation("io.mockk:mockk:1.13.13")
    implementation(platform("androidx.compose:compose-bom:2025.08.00"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material3:material3-window-size-class")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.2")
    implementation("androidx.core:core-ktx:1.13.1")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // EP4: consumo de la API REST del backend Spring Boot
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // EFT: carga de imágenes remotas para la API externa (recetas de TheMealDB)
    implementation("io.coil-kt:coil-compose:2.7.0")

    // EFT: persistencia local de favoritos con Room (reemplaza a SharedPreferences
    // para poder mostrar una clase DAO y una entidad real en la defensa).
    implementation("androidx.room:room-runtime:2.8.5")
    ksp("androidx.room:room-compiler:2.8.5")
}
