import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.cardfolio"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.cardfolio"
        if (providers.gradleProperty("CARDFOLIO_SYNC_PROBE").orNull == "true") {
            applicationIdSuffix = ".syncprobe"
        }
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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

    // Include the host-driven suites only in the dedicated two-device APK.
    if (providers.gradleProperty("CARDFOLIO_SYNC_PROBE").orNull == "true") {
        sourceSets.getByName("androidTest").kotlin.srcDir("src/probe/java")
    }

    val cardfolioApiUrl = providers.gradleProperty("CARDFOLIO_API_BASE_URL")
        .orElse("https://cardfolio-api-0132.vercel.app/")
    val endpoint = URI(cardfolioApiUrl.get())
    require(endpoint.host != null && endpoint.userInfo == null && endpoint.query == null &&
        endpoint.fragment == null && endpoint.path.endsWith("/") &&
        (endpoint.scheme == "https" ||
            (endpoint.scheme == "http" && endpoint.host in setOf("10.0.2.2", "127.0.0.1")))) {
        "Use an HTTPS API base URL ending in / or a local emulator endpoint"
    }
    if (endpoint.scheme == "https") {
        // Keep sessions and local account caches separate from the development database.
        defaultConfig.applicationIdSuffix = if (providers.gradleProperty("CARDFOLIO_SYNC_PROBE").orNull == "true")
            ".cloud.syncprobe" else ".cloud"
    }
    defaultConfig.buildConfigField("String", "CARDFOLIO_API_BASE_URL", "\"$endpoint\"")
}


dependencies {
    // Compose BOM
    implementation(platform(libs.androidx.compose.bom))

    // Jetpack Compose UI
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)

    // Core
    implementation(libs.androidx.core.ktx)

    // Lifecycle & MVVM
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.8.3")

    // Card image loading
    implementation("io.coil-kt:coil-compose:2.7.0")

    // REST API and secure token storage
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Unit Testing
    testImplementation(libs.junit)

    // Instrumented Testing
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // Debug
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
