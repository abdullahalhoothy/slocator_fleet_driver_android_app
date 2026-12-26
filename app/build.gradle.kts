import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Release signing. local.properties names the signing file, kept outside the repo:
//   driverAppSigningFile=C:/Users/<you>/.secrets/driver_app_signing.properties
// That file holds storeFile, storePassword, keyAlias and keyPassword (see
// driver_app_signing.properties.example). Debug builds need none of it; a release
// build without it stops at signing.
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { localProperties.load(it) }
}
val driverAppSigningFilePath: String? = localProperties.getProperty("driverAppSigningFile")
val driverAppSigningProperties = Properties()
if (driverAppSigningFilePath != null) {
    file(driverAppSigningFilePath).inputStream().use { driverAppSigningProperties.load(it) }
}

android {
    namespace = "com.slocator.fleetdriver"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.slocator.fleetdriver"
        minSdk = 24
        targetSdk = 37
        versionCode = 3
        versionName = "1.2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnit4"
        vectorDrawables { useSupportLibrary = true }
        // App must support RTL fully; enforce LTR strings only inside route URL builders.
    }

    androidResources {
        localeFilters += listOf("en", "ar")
    }

    signingConfigs {
        create("release") {
            if (driverAppSigningFilePath != null) {
                storeFile = file(driverAppSigningProperties.getProperty("storeFile"))
                storePassword = driverAppSigningProperties.getProperty("storePassword")
                keyAlias = driverAppSigningProperties.getProperty("keyAlias")
                keyPassword = driverAppSigningProperties.getProperty("keyPassword")
            }
        }
    }

    // Where the app finds the territory service (BaseUrl.URL): drivers' release builds
    // use production over HTTPS (nginx /driver-api/ on app.s-locator.com), debug builds
    // the dev server.
    buildTypes {
        release {
            buildConfigField("String", "TERRITORY_BASE_URL", "\"https://app.s-locator.com/driver-api\"")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            buildConfigField("String", "TERRITORY_BASE_URL", "\"http://37.27.195.216:7080\"")
            applicationIdSuffix = ".debug"
            isDebuggable = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources.excludes += setOf(
            "/META-INF/{AL2.0,LGPL2.1}",
            "/META-INF/DEPENDENCIES",
            "/META-INF/LICENSE*",
            "/META-INF/NOTICE*"
        )
    }
}

dependencies {
    implementation(libs.androidx.ui.tooling.preview.standalone)
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)

    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Compose
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.ui.text.google.fonts)

    // Navigation
    implementation(libs.androidx.navigation.compose)

    // Splash
    implementation(libs.androidx.core.splashscreen)

    // DataStore for persistence (lighter than SharedPreferences for our needs)
    implementation(libs.androidx.datastore.preferences)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // DI (Koin)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)

    // Date/Time
    implementation(libs.kotlinx.datetime)

    // Location tracking (FusedLocationProviderClient)
    implementation(libs.play.services.location)

    // Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(composeBom)
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    debugImplementation(libs.androidx.ui.tooling.preview.standalone)
}
