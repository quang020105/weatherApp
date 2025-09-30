import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    //alias(libs.plugins.google.services)
    alias(libs.plugins.ksp)
    alias(libs.plugins.navigation.safeargs.kotlin)
    id("kotlin-parcelize")
    alias(libs.plugins.hilt.android)
    id("kotlin-kapt")
}

//dùng để truy cập local.properties
val localProps = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) load(f.inputStream())
}

android {
    namespace = "com.example.weatherbasic"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.weatherbasic"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        //lấy apikey trong local.properties
        buildConfigField ("String", "ACCUWEATHER_API_KEY", "\"${localProps.getProperty("ACCUWEATHER_API_KEY","")}\"")
        //url thời tiết 12h tới
        buildConfigField  ("String", "WEATHER_12h_URL", "\"http://dataservice.accuweather.com/\"")
        //url thời tiết 5day tới
        //buildConfigField  ("String", "WEATHER_5D_URL", "\"http://dataservice.accuweather.com/\"")
        //url backend server trên máy ảo
        buildConfigField ("String", "WEATHER_AI_BASE_URL", "\"http://10.0.2.2:8080/\"")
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
    kotlinOptions {
        jvmTarget = "11"
    }


    buildFeatures{
        viewBinding = true
        //noinspection DataBindingWithoutKapt
        dataBinding = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    //vẽ biểu đồ thời tiết
    implementation (libs.mpandroidchart)

    //work
    implementation(libs.androidx.work.runtime)
    implementation (libs.androidx.work.runtime.ktx)

    // retrofit
    implementation(libs.retrofit)
    implementation(libs.converter.gson)

    // kotlin coroutine extension for viewmodel class
    implementation(libs.androidx.lifecycle.viewmodel.ktx)

    // navigation
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.androidx.navigation.runtime.ktx)

    // room database
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.legacy.support.v4)
    implementation(libs.support.annotations)
    implementation(libs.androidx.gridlayout)
    implementation(libs.hilt.android.testing)
    implementation(libs.androidx.navigation.testing.android)
    implementation(libs.androidx.junit.ktx)
    annotationProcessor(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    //cardView
    implementation (libs.androidx.cardview)

    // glide
    implementation(libs.glide)

    //hilt
    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt.work)
    ksp(libs.hilt.android.compiler)
    //hỗ trợ inject hilt trong work
    ksp(libs.androidx.hilt.compiler)
    ksp(libs.hilt.compiler)

    //test Unit
    testImplementation (libs.robolectric.robolectric)
    testImplementation(libs.junit)
    testImplementation (libs.androidx.core.testing)
    testImplementation (libs.kotlinx.coroutines.test)
    testImplementation (libs.mockk)
    testImplementation (libs.truth)

    //test UI
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.core.test)
    androidTestImplementation(libs.androidx.runner)
    androidTestImplementation(libs.androidx.rules)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.espresso.contrib)
    androidTestImplementation(libs.espresso.idling.resource)
    androidTestImplementation(libs.androidx.navigation.testing)
    androidTestImplementation(libs.truth)
    debugImplementation(libs.androidx.fragment.testing)
    implementation(libs.androidx.fragment.ktx)
    androidTestImplementation(libs.hamcrest.library)

    //chip
    implementation (libs.flexbox)

    // Retrofit + Moshi + OkHttp
    implementation (libs.converter.moshi)
    implementation (libs.logging.interceptor)
    implementation (libs.moshi)
    ksp (libs.moshi.kotlin.codegen)
    implementation (libs.converter.moshi)
    implementation (libs.moshi.kotlin)

    // dịch vụ vị trí
    implementation (libs.play.services.location)

    // Activity KTX for ActivityResult API
    implementation (libs.androidx.activity.ktx)
    //dataStore
    implementation (libs.androidx.datastore.preferences)

    // Swipe refresh
    implementation (libs.androidx.swiperefreshlayout)

    //lottie
    implementation (libs.lottie)

    //palette (dùng để lấy màu chủ đạo của ảnh background)
    implementation (libs.androidx.palette)

    //splashscreen
    implementation (libs.androidx.core.splashscreen)

    //view render hiệu ứng ánh sáng khi không có dữ liệu
    implementation (libs.shimmer)
}