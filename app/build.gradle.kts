plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    signingConfigs {
        create("release") {
            val storePath = providers.environmentVariable("RELEASE_STORE_FILE").orNull
                ?: error("RELEASE_STORE_FILE is required for release signing")
            storeFile = file(storePath)
            storePassword = providers.environmentVariable("RELEASE_STORE_PASSWORD").orNull
                ?: error("RELEASE_STORE_PASSWORD is required for release signing")
            keyAlias = providers.environmentVariable("RELEASE_KEY_ALIAS").orNull
                ?: error("RELEASE_KEY_ALIAS is required for release signing")
            keyPassword = providers.environmentVariable("RELEASE_KEY_PASSWORD").orNull
                ?: error("RELEASE_KEY_PASSWORD is required for release signing")
        }
    }

    namespace = "com.pixel.callreminderprototype"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.pixel.callreminderprototype"
        minSdk = 26
        targetSdk = 35
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
        versionCode = 1
        versionName = "0.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}


dependencies {
    implementation("androidx.core:core-ktx:1.15.0")

    // Native Jetpack Compose application UI.
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Native Compose navigation.
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Lifecycle-aware ViewModel and Compose state collection for Phase 3.4.
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // Local JVM regression tests for pure feature and speech policies.
    testImplementation("junit:junit:4.13.2")

    // Android instrumentation tests for durable storage and legacy migration contracts.
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test:core-ktx:1.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
