// Trace modules (architecture.md §2):
//   :androidApp  — Android entry (MainActivity → TraceApp)
//   :shared      — KMP domain/data/ui/ads + iOS Shared framework
//   :admin           — 관리자 전용 KMP (해설 작성도구) + iOS Admin framework; 학생 앱은 의존하지 않음
//   :adminAndroidApp — 관리자 Android entry (AdminActivity → AdminApp), 내부 배포
// iosApp/ is an Xcode/Swift shell (not a Gradle module); .xcodeproj still a gap.

rootProject.name = "trace"

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":shared")
include(":androidApp")
include(":admin")
include(":adminAndroidApp")
