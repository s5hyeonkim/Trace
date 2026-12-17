// :admin — 관리자 전용 KMP 모듈 (해설 작성도구 등).
// 학생/선생님 앱(:androidApp, iosApp)은 이 모듈에 의존하지 않는다 → 배포 빌드에 관리자 코드가 들어가지 않음.
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    android {
        namespace = "kr.kotlines.trace.admin"
        compileSdk {
            version = release(libs.versions.compile.sdk.get().toInt()) {
                minorApiLevel = 1
            }
        }
        minSdk = libs.versions.min.sdk.get().toInt()
        withHostTestBuilder {}
    }

    // iPad 관리자 셸용 static Admin.framework (Xcode 셸은 아직 없음)
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Admin"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":shared"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
