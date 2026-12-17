// :adminAndroidApp — 관리자 전용 Android 진입점. 스토어 배포 대상 아님(내부 배포).
plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "kr.kotlines.trace.admin.android"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "kr.kotlines.trace.admin"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }
    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

dependencies {
    implementation(project(":admin"))
    implementation(libs.androidx.activity.compose)
}
