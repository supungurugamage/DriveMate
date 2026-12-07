plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// ---- Release signing (permanent key) ----
// Supplied by CI from GitHub Secrets as ORG_GRADLE_PROJECT_* environment variables, or locally with -P flags:
//   DRIVEMATE_KEYSTORE (path), DRIVEMATE_KEYSTORE_PASSWORD, DRIVEMATE_KEY_ALIAS, DRIVEMATE_KEY_PASSWORD
// If DRIVEMATE_KEYSTORE is absent the release build is left UNSIGNED. It is never signed with the debug key.
// Debug builds always use the standard auto-generated Android debug key.
val ksPath = providers.gradleProperty("DRIVEMATE_KEYSTORE").orNull

android {
    namespace = "com.drivemate"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.drivemate"
        minSdk = 26
        targetSdk = 34
        versionCode = (providers.gradleProperty("VERSION_CODE").orNull ?: "1").toInt()
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        getByName("debug") { enableV1Signing = true; enableV2Signing = true }
        if (ksPath != null) {
            create("release") {
                storeFile = file(ksPath)
                storePassword = providers.gradleProperty("DRIVEMATE_KEYSTORE_PASSWORD").get()
                keyAlias = providers.gradleProperty("DRIVEMATE_KEY_ALIAS").get()
                keyPassword = providers.gradleProperty("DRIVEMATE_KEY_PASSWORD").get()
                enableV1Signing = true
                enableV2Signing = true
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (ksPath != null) signingConfigs.getByName("release") else null
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
    testOptions { unitTests.isReturnDefaultValues = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.3")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.1")
    androidTestImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
}
