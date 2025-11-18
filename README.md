# CrikStats : Dynamic Feature Module with Hilt DI


This project demonstrates an Android application with:

- A base app module (`app`)
- An on-demand dynamic feature module (`feature_player`)
- Dependency Injection using Hilt (hosted in the app module only)
- Dynamic delivery using SplitInstallManager
- Jetpack Compose UI and a ViewModel accessing repository data through Hilt

---
# Project Structure
```
CrikStats/
├── app/                 → Base application module (hosts Hilt)
├── feature_player/      → Dynamic feature module (downloaded on demand)
├── gradle/
├── settings.gradle.kts
├── README.md
└── build.gradle.kts

```
---
# Dynamic Feature Setup
## 1. `settings.gradle.kts`
Include the dynamic feature module:

```kotlin
rootProject.name = "CrikStats"
include(":app")
include(":feature_player")
````

---

## 2. Base App Module (`app/build.gradle.kts`)

The **app module hosts Hilt** and declares the dynamic feature:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)   // Hilt plugin ONLY in app module
    kotlin("kapt")
}

android {
    namespace = "com.crikstats"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.crikstats"
        minSdk = 24
        targetSdk = 36
    }

    // Register dynamic feature
    dynamicFeatures += setOf(":feature_player")
}

dependencies {
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)

    // Retrofit / Moshi / Compose etc.
}
```

---

## 3. Dynamic Feature Module (`feature_player/build.gradle.kts`)

**Important:**
The **Hilt Gradle plugin is NOT applied here**, since Hilt codegen is not supported inside dynamic feature modules.

```kotlin
plugins {
    alias(libs.plugins.android.dynamic.feature)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    // Did NOT applied Hilt plugin here
    // Did NOT used kapt in dynamic feature
}

android {
    namespace = "com.crikstats"
    compileSdk = 36
}

dependencies {
    implementation(project(":app"))
    implementation(libs.hilt.android)  // runtime only (for EntryPointAccessors)
    // Compose + AndroidX components
}
```

---

# How Hilt Dependencies Are Shared

### Hilt runs ONLY inside the `app` module

Because the dynamic feature does not support Hilt code generation, this project uses the **EntryPoint pattern**.

---

## 1. App hosts the DI graph

App module:

* Has `@HiltAndroidApp` Application class
* Contains DI modules:

    * `NetworkModule` → Provides Retrofit, APIs
    * `RepositoryModule` → Binds `DefaultPlayerRepository` to `PlayerRepository`
* Runs `kapt` to generate all Hilt components

Example bind module:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindPlayerRepository(
        impl: DefaultPlayerRepository
    ): PlayerRepository
}
```

---

## 2. App exposes dependencies via `EntryPoint`

```kotlin
@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppEntryPoint {
    fun playerRepository(): PlayerRepository
}
```

---

## 3. Dynamic Feature obtains dependencies at runtime

In `PlayerStatsActivity` inside `feature_player`:

```kotlin
val entryPoint = EntryPointAccessors.fromApplication(
    applicationContext,
    AppEntryPoint::class.java
)

val repository = entryPoint.playerRepository()
```

This allows the dynamic feature to use the repository **without running Hilt codegen**.

---

## 4. ViewModel uses a manual Factory

Since Hilt isn't generating a `HiltViewModel`, the feature uses:

```kotlin
val factory = PlayerStatsViewModelFactory(repository)
val viewModel = ViewModelProvider(this, factory)[PlayerStatsViewModel::class.java]
```

---

# Testing Dynamic Feature Delivery

Dynamic delivery can be tested **locally** or via **Play Store**.

---

## 1. Local Device Testing (Simple & Recommended During Development)

The project uses **Play Feature Delivery** libraries, enabling local simulation.

**Steps:**

1. Run the app on a physical device.
2. Tap **“Download Player Stats Module”** (your UI button).
3. The app will:

    * Call `SplitInstallManager.startInstall()`
    * Download & install `feature_player`
    * Launch the feature module activity

This works even when the app is **not published**.

---

# How to Run the App

1. Clone this repository:

   ```bash
   git clone https://github.com/<your-username>/<repo-name>.git
   ```

2. Open in Android Studio.

3. Run on a real device (recommended).

4. Tap **“Download Player Stats Module”**.

5. The feature module downloads and opens:

    * ViewModel fetches data using EntryPoint
    * Player stats screen is shown

---

# Summary

- Modular Android app using **Dynamic Feature Delivery**
- App hosts Hilt DI, feature pulls dependencies via **EntryPoint**
- Feature ViewModel uses **manual factory** (no Hilt codegen)
- Download flow tested via Local device testing

---
