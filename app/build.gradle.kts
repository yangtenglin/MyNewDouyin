
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.compose.compiler)
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.bytedance.mynewdouyin"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.bytedance.mynewdouyin"
        minSdk = 34
        targetSdk = 36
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

        getByName("debug") {
            applicationIdSuffix = ".debug"
            isDebuggable = true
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
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "AI_API_KEY", "\"sk-diptclnkgdjnxgysysvrbllgrzqxojmynuqigoeafqhkgnzm\"")
        buildConfigField("String", "AI_MODEL", "\"deepseek-ai/DeepSeek-R1\"")
        buildConfigField("String", "AI_BASE_URL", "\"https://api.siliconflow.cn/v1/\"")
    }

    buildTypes {
        release {
            buildConfigField("String", "AI_API_KEY", "\"your-release-api-key\"")
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation("com.aliyun.dpa:oss-android-sdk:2.9.21")
    implementation("com.google.dagger:hilt-android:2.57.1")
    implementation(libs.androidx.ui)
    implementation(libs.ads.mobile.sdk)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.suggestions)
    ksp("com.google.dagger:hilt-android-compiler:2.57.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.3.0")
    implementation("androidx.room:room-runtime:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")
    implementation("com.google.dagger:hilt-android:2.52")
    ksp("com.google.dagger:hilt-android-compiler:2.52")
    implementation(libs.firebase.crashlytics.buildtools)
    ksp("androidx.room:room-compiler:2.8.4")
    implementation("com.google.dagger:hilt-android:2.52")
    ksp("com.google.dagger:hilt-android-compiler:2.52")
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("io.coil-kt.coil3:coil-compose:3.3.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.3.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("androidx.constraintlayout:constraintlayout-compose:1.1.1")
    implementation("com.github.0xZhangKe:ImageViewer:1.0.3")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    implementation("com.github.Zhao-Yan-Yan:MultiStatePage:2.0.6")
    val version = "1.1.1-beta.3"
// 图片浏览库
    implementation("com.jvziyaoyao.scale:image-viewer:$version")
// 大型图片支持（可选）
    implementation("com.jvziyaoyao.scale:sampling-decoder:$version")
    implementation("io.github.flyjingfish:openimage-full:2.4.8") {
        exclude(module = "OpenImageGlideLib")
    }
//OpenImageCoilLib 引入Coil（2.4.0）图片引擎
    implementation ("io.github.flyjingfish:openimage-coil:2.4.8")
    // WebView Compose 支持
    implementation("androidx.webkit:webkit:1.14.0")
}