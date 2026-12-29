# Baseline Architecture Report

**Audit Date:** 2026-12-29

## 1. Pre-Existing State

The workspace `c:\Users\susha\Desktop\exam app` contained zero files, zero build scripts, zero Android manifests, zero database schemas, and no Git metadata. Therefore there is no legacy architecture to refactor or preserve.

## 2. Verified Current Toolchain (as of 2026-12-29)

- **Gradle:** `8.11.1`
- **Android Gradle Plugin (AGP):** `8.9.1` (minimum officially supporting Android 16 / `compileSdk = 36`)
- **Kotlin:** `2.1.20` (with built-in Compose Compiler plugin and `kotlinx.serialization`)
- **KSP:** `2.1.20-1.0.31`
- **SDK Levels:** `compileSdk = 36`, `targetSdk = 36` (Google Play requirement for new apps & updates), `minSdk = 24`
- **Compose BOM:** `2025.05.00`
- **Navigation Compose:** `2.8.9`
- **Room:** `2.7.2` (schema export enabled, KSP compiler)
- **DataStore Preferences:** `1.1.4`
- **WorkManager:** `2.10.0`
- **Dependency Injection:** Manual constructor injection via `AppContainer` (zero annotation-processor overhead, easy testability; documented in ADR-002)

## 3. Target Dependency Direction

```
:app
 ├── :core:designsystem
 ├── :core:content ──► :core:database ──► :core:common
 │                 └──► :domain:engines ──► :core:common
 ├── :core:database
 ├── :domain:engines
 └── :core:common
```

No circular dependencies. Pure JVM business rules live exclusively in `:core:common` and `:domain:engines`. No Compose UI directly accesses Room DAOs. No executable code may exist inside content packs.
