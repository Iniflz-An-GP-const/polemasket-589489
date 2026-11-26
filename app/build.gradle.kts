plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    // KSP plugin for Room library
    id("com.google.devtools.ksp")
    // Kotlin serialization plugin for type safe routes and navigation arguments
    kotlin("plugin.serialization") version "2.0.21"
    alias(libs.plugins.google.services)
}

android {
    namespace = "retail.polemasket.digital"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "retail.polemasket.digital"
        minSdk = 29
        targetSdk = 36
        versionCode = 3
        versionName = "3.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    implementation("androidx.compose.ui:ui-text-google-fonts:1.11.2") // Fonts

    implementation("io.coil-kt.coil3:coil-compose:3.4.0") // Coil
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.4.0")

    implementation("androidx.compose.material:material-icons-extended:1.7.8") // Icons Extended

    implementation("androidx.navigation:navigation-compose:2.9.7") // Compose Navigation

    implementation(platform("io.insert-koin:koin-bom:4.1.1")) // Koin
    implementation("io.insert-koin:koin-android")
    implementation("io.insert-koin:koin-compose")
    implementation("io.insert-koin:koin-compose-viewmodel")
    implementation("io.insert-koin:koin-androidx-compose-navigation")

    // Room
    ksp("androidx.room:room-compiler:2.8.4")
    implementation("androidx.room:room-runtime:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")

    // Preferences DataStore
    implementation("androidx.datastore:datastore-preferences:1.2.0")

    // Fragment newer than the transitive 1.1.0 from Firebase/Play Services (lint: InvalidFragmentVersionForActivityResult)
    implementation(libs.androidx.fragment.ktx)

    // FCM
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)

    // Background push-click reporting
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    // Encrypted storage for the overlay decision
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    // Advertising ID
    implementation("com.google.android.gms:play-services-ads-identifier:18.2.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}