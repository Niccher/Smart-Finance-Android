import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val localProps = Properties().apply {
    val propsFile = rootProject.file("local.properties")
    if (propsFile.exists()) {
        propsFile.inputStream().use { load(it) }
    }
}

fun escapeBuildConfigString(value: String): String =
    value.replace("\\", "\\\\").replace("\"", "\\\"")

val mpesaCryptKey = escapeBuildConfigString(
    localProps.getProperty("MPESA_CRYPT_KEY")?.trim()?.takeIf { it.isNotEmpty() } ?: "CHANGE_ME_16BYTE"
)
val mpesaCryptIv = escapeBuildConfigString(
    localProps.getProperty("MPESA_CRYPT_IV")?.trim()?.takeIf { it.isNotEmpty() } ?: "CHANGE_ME_16BYTE"
)

android {
    namespace = "com.niccher.smart_finance"
    compileSdk = 35
    buildToolsVersion = "35.0.0"

    defaultConfig {
        applicationId = "com.niccher.smart_finance"
        minSdk = 29
        targetSdk = 35
        versionCode = 4
        versionName = "3.6.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // M-Pesa SMS encryption keys (exact 16-byte AES-128-CBC)
        // Loaded from git-ignored local.properties — copy values from Smart-Finance-Platform/.env
        buildConfigField("String", "MPESA_CRYPT_KEY", "\"$mpesaCryptKey\"")
        buildConfigField("String", "MPESA_CRYPT_IV", "\"$mpesaCryptIv\"")
    }

    // Export Room schemas via KSP (configured below in ksp { ... })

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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        viewBinding = true
        dataBinding = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.cronet.embedded)
    implementation(libs.constraintlayout)
    implementation(libs.androidx.cardview)
    implementation(libs.androidx.work.runtime.ktx)

configurations.all {
    resolutionStrategy {
        force("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
        force("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
        force("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
        force("androidx.lifecycle:lifecycle-livedata-ktx:2.8.7")
        force("androidx.navigation:navigation-fragment-ktx:2.8.9")
        force("androidx.navigation:navigation-ui-ktx:2.8.9")
    }
}
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation("com.intuit.sdp:sdp-android:1.1.1")
//    implementation ("com.google.guava:guava:23.0")
    implementation ("com.google.guava:guava:31.1-jre")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.google.android.material:material:1.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")
    implementation("de.hdodenhof:circleimageview:3.1.0")
//    implementation("com.jjoe64:graphview:4.2.2")
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    
    // PDF Generation
    implementation("com.itextpdf:itextg:5.5.10")

//    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
    // OkHttp for caching
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
//    debugImplementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    // For ViewModel scope (if using ViewModel)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.6")
    
    // ZXing Barcode Scanner
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")

    // Room Database
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Jetpack Glance (Declarative Compose Widgets)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.material3)

    // Jetpack DataStore (Asynchronous Non-blocking Preferences)
    implementation(libs.androidx.datastore.preferences)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}
