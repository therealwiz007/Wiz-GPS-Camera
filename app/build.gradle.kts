plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.wizlabs.gpscamera"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.wizlabs.gpscamera"
        minSdk = 29
        targetSdk = 36
        versionCode = 15
        versionName = "5.3.0"
    }

    // Ship only the app's own locales (drops dozens of unused library translations).
    // Keep in step with res/xml/locales_config.xml and the values-<lang> folders (LocaleFiltersTest).
    androidResources {
        localeFilters += listOf("en", "hi", "es", "pt-rBR", "in", "ar", "ru", "tr", "vi", "fr", "bn", "de", "ja", "ko", "th")
    }

    buildTypes {
        debug {
            // en-XA / ar-XB pseudo-locales for the truncation and RTL check (PLAN 5.5); debug only.
            isPseudoLocalesEnabled = true
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Native debug symbols go into the AAB so Play's "no debug symbols" warning clears (5.3.0).
            ndk { debugSymbolLevel = "FULL" }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            val ks = System.getenv("KEYSTORE_FILE")
            if (!ks.isNullOrBlank()) {
                signingConfig = signingConfigs.create("release") {
                    storeFile = file(ks)
                    storePassword = System.getenv("KEYSTORE_PASSWORD")
                    keyAlias = System.getenv("KEY_ALIAS")
                    keyPassword = System.getenv("KEY_PASSWORD")
                }
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2026.06.01")
    implementation(composeBom)
    // Installs bundled baseline profiles on sideloaded installs too: faster start, smoother first scrolls.
    implementation("androidx.profileinstaller:profileinstaller:1.4.0")
    androidTestImplementation(composeBom)
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Pulled in transitively at an old version (1.1.0) by other libraries; Play flags that as
    // outdated. Declaring it here makes Gradle use this newer one everywhere.
    implementation("androidx.fragment:fragment:1.8.9")

    val camerax = "1.4.2"
    implementation("androidx.camera:camera-core:$camerax")
    implementation("androidx.camera:camera-camera2:$camerax")
    implementation("androidx.camera:camera-lifecycle:$camerax")
    implementation("androidx.camera:camera-view:$camerax")

    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("org.osmdroid:osmdroid-android:6.1.20")
    implementation("androidx.exifinterface:exifinterface:1.4.0")
    implementation("androidx.core:core-splashscreen:1.2.0")

    // Play In-App Updates (non-blocking update popup, com.wizlabs.update). No ad SDK: ads come later via AdMob.
    implementation("com.google.android.play:app-update:2.1.0")
    implementation("com.google.android.play:review:2.0.2")

    testImplementation("junit:junit:4.13.2")
}
