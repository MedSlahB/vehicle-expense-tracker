plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.rhouma"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.rhouma"
        minSdk = 24
        targetSdk = 35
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)

    // ✅ Room runtime
    implementation(libs.room.runtime.android)

    // ✅ Room annotations (OK)
    implementation(libs.room.common.jvm)

    implementation (libs.zxing.core)
    implementation (libs.com.journeyapps.zxing.android.embedded)

    // Gson pour sérialisation JSON
    implementation (libs.google.gson)

    // ✅ Room compiler MUST be annotation processor
    annotationProcessor(libs.room.compiler)
    // or if using Kotlin:
    // kapt(libs.room.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)


}
