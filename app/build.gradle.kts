import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "necke.justin.android.pokedex"
    compileSdk {
        version = release(36)
    }

    val secretsPropsFile = rootProject.file("secrets.properties")
    val secretsProps = Properties().apply {
        if (secretsPropsFile.exists()) {
            load(secretsPropsFile.inputStream())
        }
    }

    signingConfigs {
        create("release") {
            storeFile = File(secretsProps["RELEASE_KEYSTORE_FILE"] as String)
            storePassword=secretsProps["RELEASE_KEYSTORE_PASSWORD"] as String
            keyAlias=secretsProps["RELEASE_KEY_ALIAS"] as String
            keyPassword=secretsProps["RELEASE_KEY_PASSWORD"] as String
        }
    }

    buildFeatures{
        buildConfig = true
    }

    defaultConfig {
        applicationId = "necke.justin.android.pokedex"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "beta 0.6.5 (list view)"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
            manifestPlaceholders["appName"] = "Pokédex"
        }
        debug {
            manifestPlaceholders["appName"] = "Pokédex Debug"
            applicationIdSuffix = ".debug"
            versionNameSuffix = " (debug)"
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
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.core.ktx.v1120)
    implementation(libs.androidx.activity.compose.v190)
    implementation(libs.androidx.compose.ui.v150)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.compose.material)
    implementation(libs.androidx.lifecycle.runtime.ktx.v272)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.ui)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.datastore.preferences.v110)
    implementation(libs.coil.kt.coil.compose)
    implementation(libs.androidx.navigation.compose)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}