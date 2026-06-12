plugins {
    alias(libs.plugins.androidApplication)
}

android {
    namespace = "com.karinalestari.kehadiran"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.karinalestari.kehadiran"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    // Retrofit: Pustaka inti untuk membuat permintaan API
    implementation("com.squareup.retrofit2:retrofit:2.9.0")

    // Gson Converter: Mengonversi JSON menjadi objek Java/Kotlin
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // OkHttp: Klien HTTP yang digunakan oleh Retrofit
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // OkHttp Logging Interceptor (Sangat Direkomendasikan untuk debugging!)
    // Ini membantu Anda melihat log permintaan dan respons HTTP di Logcat.
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    implementation("com.github.bumptech.glide:glide:4.15.1")
    annotationProcessor("com.github.bumptech.glide:compiler:4.15.1")

    implementation ("com.github.bumptech.glide:glide:4.12.0")
    annotationProcessor ("com.github.bumptech.glide:compiler:4.12.0")

    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    implementation("com.google.zxing:core:3.5.1")
    implementation ("com.google.code.gson:gson:2.10.1")
    implementation ("com.google.android.gms:play-services-location:21.0.1")

}