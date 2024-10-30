plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsKotlinAndroid)
    id("com.google.gms.google-services") // Ensure this is included
    id("kotlin-kapt")
    id("androidx.navigation.safeargs.kotlin") // Make sure this is here
    //Testing
    id("com.google.firebase.crashlytics") version "3.0.2"
    id("com.google.firebase.firebase-perf") version "1.4.2"
}

android {
    namespace = "za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319"
    compileSdk = 34

    defaultConfig {
        applicationId = "za.co.varsitycollege.st10204001.st10096757_e_icon_aro_xbcad7319"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    implementation(platform("com.google.firebase:firebase-bom:32.3.0")) // Use the latest version
    implementation("com.google.firebase:firebase-auth-ktx") // Firebase Authentication
    implementation(libs.firebase.database) // Firebase Realtime Database
    implementation("com.google.firebase:firebase-storage-ktx") // Firebase Storage
    implementation(libs.androidx.activity)
    implementation(libs.androidx.legacy.support.v4)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.firebase.firestore.ktx)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(libs.core.ktx)
    implementation(libs.androidx.core) // Kotlin Coroutines

    // ---- Testing ----
    // JUnit
    testImplementation(libs.junit)

    // Mockito
    testImplementation("org.mockito:mockito-core:4.0.0") // Mockito for unit tests
    testImplementation("org.mockito.kotlin:mockito-kotlin:4.0.0") // Kotlin-specific Mockito

    // LiveData Testing
    testImplementation("androidx.arch.core:core-testing:2.1.0") // For LiveData testing

    // AndroidX Testing
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation("androidx.fragment:fragment-testing:1.5.0") // Fragment testing utilities
    androidTestImplementation("org.mockito:mockito-inline:4.0.0") // Mockito inline for Android tests

    // Add the dependencies for the Crashlytics and Analytics libraries
    implementation("com.google.firebase:firebase-crashlytics-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")

    implementation("com.google.firebase:firebase-perf")

    // ---- End Testing ----

    // Glide dependencies
    implementation("com.github.bumptech.glide:glide:4.12.0")
    kapt("com.github.bumptech.glide:compiler:4.12.0") // If using Kotlin

    implementation ("com.google.android.gms:play-services-maps:18.1.0")
    implementation ("com.google.android.gms:play-services-location:21.0.1")


    implementation ("androidx.navigation:navigation-fragment-ktx:2.5.3")
    implementation ("androidx.navigation:navigation-ui-ktx:2.5.3")

    //Progress bar
    implementation("com.github.cjhandroid:WaveProgressBar:v1.0.0")
}