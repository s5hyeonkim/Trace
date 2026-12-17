# Trace

Kotlin Multiplatform + Compose Multiplatform app (Android + iOS). Student app plus a separate admin app for authoring.

## Locked toolchain

| Item | Version |
| --- | --- |
| Kotlin | 2.5.0 |
| Compose Multiplatform | 1.13.0 |
| Android Gradle Plugin | 9.2.1 |
| kotlinx-serialization | 1.13.0 |
| Gradle wrapper | 9.9.3 |
| minSdk / compileSdk / targetSdk | 26 / 37 / 36 |
| versionName | 0.1.0 |

Source of truth for product architecture: Project store `docs/architecture.md` §10. Versions are pinned in `gradle/libs.versions.toml`.

## Modules

| Path | Role |
| --- | --- |
| `:androidApp` | Android entry → `TraceApp()` |
| `:shared` | domain / data / ui + iOS `Shared` framework |
| `:admin` | admin-only KMP UI (explanation authoring, OTP gate) + iOS `Admin` framework. Depends on `:shared`; student builds never depend on it |
| `:adminAndroidApp` | admin Android entry → `AdminApp()` (`kr.kotlines.trace.admin`, internal distribution only) |
| `iosApp/` | SwiftUI shell (not a Gradle module; `.xcodeproj` still missing) |

## Local setup

1. JDK 17+ (project builds with newer JDKs as available).
2. Android SDK → set `sdk.dir` in **gitignored** `local.properties`, or export `ANDROID_HOME`.
3. iOS: Xcode + command-line tools for `iosArm64` / `iosSimulatorArm64` framework builds.
4. Do not commit secrets, API keys, or `local.properties`.

```bash
./gradlew :shared:allTests :androidApp:assembleDebug
./gradlew :admin:allTests :adminAndroidApp:assembleDebug   # admin app
```

Git: feature branches from `main` only — see `docs/git-rules.md` when present, or Project store git rules.
