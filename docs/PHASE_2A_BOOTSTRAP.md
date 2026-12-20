# RUI-Tweak — Phase 2A Bootstrap (record)

## Scope
Project initialization only: Gradle wrapper/build, app identity, Miuix UI foundation, JSON config persistence foundation, libsu dependency wiring (no runtime root use), docs consistency updates.

## Fixed constraints
- Gradle 9.7.0 wrapper (exact)
- JDK 21 build
- Kotlin 2.4.21
- AGP 9.3.1
- compileSdk/targetSdk/minSdk 36
- libsu 6.0.0 (core only)
- single app module
- no root actions at startup, no tweak execution, no device modification

## Notes
- Android platform installed locally: `android-37.0` (Android 17 / API 37 extension platform per `source.properties`). `compileSdk 36` is used as requested; build must confirm installed SDK/platform compatibility.
- Miuix release used: `0.9.4` (stable, published) because `0.9.5-rc06` is a prerelease and 0.9.4 is the latest stable on Maven Central at bootstrap time.
- `android.builtInKotlin=true`, `android.newDsl=true`; Kotlin Compose + Serialization plugins applied explicitly with version 2.4.21.
