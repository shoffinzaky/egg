plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    // Firebase (friends and letters): reads app/google-services.json
    id("com.google.gms.google-services")
}

// Signing key lives in keystore/ on the laptop (gitignored). CI recreates it
// from repository secrets so every build has the same signature and updates
// install over the old version without uninstalling.
val keystoreFile = rootProject.file("keystore/telurku.p12")
val keystorePassword = rootProject.file("keystore/password.txt")
    .takeIf { it.exists() }?.readText()?.trim()
val runNumber = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()

android {
    namespace = "com.telurku.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.telurku.app"
        minSdk = 26
        targetSdk = 35
        versionCode = runNumber
        versionName = "0.1.$runNumber"
    }

    signingConfigs {
        if (keystoreFile.exists() && keystorePassword != null) {
            create("telurku") {
                storeFile = keystoreFile
                storePassword = keystorePassword
                keyAlias = System.getenv("TELURKU_KEY_ALIAS") ?: "telurku"
                keyPassword = keystorePassword
                storeType = "pkcs12"
            }
        }
    }

    buildTypes {
        release {
            // R8 shrinks the APK; rules keep the enum names used in save files
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("telurku")
                ?: signingConfigs.getByName("debug")
        }
        debug {
            signingConfigs.findByName("telurku")?.let { signingConfig = it }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

// Screens get the same Game object after every change, so they must always redraw.
// With strong skipping on, Compose skipped them (same object) and coins could look out of date.
composeCompiler {
    enableStrongSkippingMode = false
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    // Friends and letters (free Firebase "Spark" plan): anonymous sign-in + Realtime Database
    implementation(platform("com.google.firebase:firebase-bom:33.13.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-database")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")
}
