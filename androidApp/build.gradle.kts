plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinAndroid)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "com.zk.app.eye.care.android" // 区分shared
    compileSdk = 35
    defaultConfig {
        applicationId = "com.zk.app.eye.care.android" // 必须和 import 语句一致
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    kotlinOptions {
        jvmTarget = "21"
    }

    lint {

//        baseline = file("lint-baseline.xml")

        // 忽略某些错误（不推荐）
//        disable 'Instantiatable', 'MissingTranslation'

        // 设为 false 完全禁用
        checkReleaseBuilds = false

        // 或调整检查模式
        checkDependencies = false
        abortOnError = false

        // 仅警告，不中断构建
        warningsAsErrors = false

        // 完全禁用 Lint（不推荐）
//        checkReleaseBuilds false
    }
}

dependencies {
    implementation(projects.shared)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.preference.ktx)
    implementation(libs.appcompat)
    implementation(libs.material3.window.size)
    implementation(libs.android.material)
    implementation(libs.androidx.navigation.compose.android)

    // ViewModel
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    
    // Material 3
    implementation("androidx.compose.material3:material3:1.2.0")
    
    // Gson
    implementation("com.google.code.gson:gson:2.10.1")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // 使用libs.versions.toml中定义的蓝牙库
//    implementation(libs.androidx.bluetooth)
//    implementation(libs.androidx.bluetooth.ktx)
//    implementation(libs.androidx.bluetooth.gatt)

    // 或者使用第三方蓝牙库
//    implementation(libs.bluetooth.le)
//    implementation(libs.bluetooth.ktx)

//    implementation(libs.play.services.base)
//    implementation(libs.play.services.auth)
//    implementation(libs.play.services.location)
//    implementation(libs.play.services.basement)

    debugImplementation(libs.compose.ui.tooling)
}