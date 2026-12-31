plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization) // Kotlin Serialization

    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)

    alias(libs.plugins.google.services) apply false
}

if (file("google-services.json").exists())
    apply(plugin = "com.google.gms.google-services")
else
    logger.lifecycle("DoramEasy: google-services.json missing — push notifications are disabled in this build.")


android {
    namespace = "dev.abdullah.messseat"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "dev.abdullah.messseat"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // --- app config ---
//        buildConfigField("String", "BASE_URL", "\"http://192.168.0.132:8081/api/v1/\"")
//        buildConfigField("String", "BASE_URL", "\"https://6387-118-179-183-228.ngrok-free.app/api/v1/\"")
        buildConfigField("String", "BASE_URL", "\"https://basha-lagbe-backend.onrender.com/api/v1/\"")
    }

    buildFeatures {
        buildConfig = true
        compose = true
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
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Icon
    implementation(libs.androidx.material.icons.extended)

    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    ksp(libs.hilt.compiler)

    // --- Netword ---
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    // --- Kotlin Serialization ---
    implementation(libs.kotlinx.serialization)

    // Persistence (tokens, theme, language)
    implementation(libs.androidx.datastore.preferences)

    // Splash screen
    implementation(libs.androidx.core.splashscreen)

    // image
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Push notifications. Drop app/google-services.json in and apply the
    // com.google.gms.google-services plugin to activate delivery.
    implementation(libs.firebase.messaging)

    // For InAppNotificationHost
    implementation("dev.chrisbanes.haze:haze:2.0.1")
    implementation("dev.chrisbanes.haze:haze-blur:2.0.1")

    // Camera for Nid verification
    val cameraxVersion = "1.6.2"

    implementation("androidx.camera:camera-camera2:$cameraxVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraxVersion")
    implementation("androidx.camera:camera-view:$cameraxVersion")

}