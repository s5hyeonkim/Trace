// Trace modules (architecture.md §2):
//   :androidApp  — Android entry (MainActivity → TraceApp)
//   :shared      — KMP domain/data/ui/ads + iOS Shared framework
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
