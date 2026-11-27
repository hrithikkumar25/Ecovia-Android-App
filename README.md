 # Ecovia – Eco-Friendly Living Guide (Android App) & Carbon Tracker

Ecovia is a native Android application built with Kotlin, XML + Material Design 3, Firebase Authentication, Cloud Firestore, Firebase Storage, and WorkManager. It helps users track their daily carbon footprint across multiple categories, discover verified eco-friendly products, adopt daily sustainability tips, achieve measurable green goals, and stay motivated through gamification.

## Project Objectives & Problem Statement

Individuals often aspire to live more sustainably and lower their environmental impact, but lack an intuitive, all-in-one mobile tool to:
1. Quantify everyday carbon emissions across transportation, energy, diet, waste, water, and shopping.
2. Discover verified sustainable alternatives and compare eco-friendly products.
3. Adopt practical, actionable sustainability tips and measure cumulative positive impact.
4. Stay committed through personalized streaks, levels, achievements, and friendly leaderboards.

Ecovia solves this by providing an evidence-based personal carbon accounting platform directly on mobile devices with a clean, modern **Green & White** aesthetic.

## Features

- **Nature + Modern Fintech UI/UX Redesign**: Built with Forest Green (`#123D32`), Primary Emerald (`#238B68`), Secondary Green (`#55A77A`), Mint Background (`#E5F3E9`), Warm Cream (`#F6F4E9`), White Cards (`#FFFFFF`), Forest Charcoal Text (`#19372B`), Lime Accent (`#C4E86B`), and Coral Accent (`#F28C70`).
- **Advanced Interactive Animations**:
  - Smooth orchestrated Splash entrance with floating leaf rotation, scale-in, and delayed tagline fade.
  - Staggered Dashboard entrance: greeting slide-down, hero card slide-up, sequentially popping metric cards, and challenge scale-in.
  - ValueAnimator-driven number counting for CO₂ emissions and sustainability score.
  - Animated circular progress ring and pulsing Daily Challenge badge.
  - Interactive cubic bezier chart with touch tooltips and illustrated empty state.
  - Tactile spring-like scale feedback on metric cards, challenge card, and tracking submission.
- **Fixed System Inset & Status Bar Layout**: Native `fitsSystemWindows` and edge-to-edge layout handling ensuring the toolbar and dashboard title never overlap the notch, clock, or status bar icons.
- **Firebase Authentication**: Email/password registration and login, password reset, Google Sign-In support, persistent session routing, and clean sign-out.
- **Dashboard**: Real-time summary of total/weekly/monthly CO₂ emissions, sustainability score, level, streak days, category breakdown, 7-day trend chart (`MPAndroidChart`), daily eco tip, recent activities, and quick navigation.
- **Carbon Tracking**: Log activities across 6 categories (`Transportation`, `Energy`, `Diet`, `Waste`, `Water`, `Shopping`) manually or with GPS distance capture, view category-filtered history, edit entries, delete entries with automatic daily footprint recalculation, and one-tap **CSV Data Export**.
- **Firebase Cloud Messaging (FCM)**: Custom `EcoviaFirebaseMessagingService` with notification channels, customizable push alerts, and deep links.
- **Eco Products**: Browse seeded eco-friendly products from Firestore, search, filter by category or wishlist, sort by rating/price/reviews, compare two products side-by-side, scan barcodes (`ZXing`), and find nearby eco stores via Google Maps.
- **Sustainability Tips**: Browse, search, and filter tips by category and difficulty; bookmark, like, share, create community tips, and mark tips implemented (with per-user state in `user_tip_states`).
- **User Profile**: View and edit profile details, upload profile photos (`Firebase Storage` + Android Photo Picker), track achievements, create/update/delete goals, join/update challenges, view the real-user Firestore leaderboard, and persist notification preferences.

## Technology Stack

- **Language**: Kotlin (`JVM 11`, `compileSdk 36`, `minSdk 27`)
- **UI**: Android XML Views, Material Components, ViewBinding, `MPAndroidChart`, `Glide`
- **Architecture**: MVVM (`AppViewModel`, `AppRepository`, `FirestoreRepository`, `DatabaseHelper`) + Kotlin Coroutines + LiveData
- **Backend**: Firebase Authentication, Cloud Firestore, Firebase Storage, Firebase Cloud Messaging, WorkManager
- **Scanning & Location**: ZXing Android Embedded, Google Play Services Location & Auth
- **Testing**: JUnit 4, `kotlinx-coroutines-test`, `androidx.arch.core:core-testing`

## Application Architecture

```text
Activities / Fragments (ViewBinding)
   └── AppViewModel (LiveData + viewModelScope coroutines)
          └── AppRepository (Interface for testability)
                 └── FirestoreRepository (FirebaseAuth + DatabaseHelper)
                        └── DatabaseHelper (Cloud Firestore + Firebase Storage)
```

## Folder Structure

```text
Greengauge/
├── app/
│   ├── google-services.json          # Firebase client configuration (replace with your project config)
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/greengauge/
│       │   │   ├── AppRepository.kt
│       │   │   ├── AppViewModel.kt
│       │   │   ├── AuthActivity.kt
│       │   │   ├── DashboardFragment.kt
│       │   │   ├── DataModels.kt
│       │   │   ├── DatabaseHelper.kt
│       │   │   ├── MainActivity.kt
│       │   │   ├── ProductsFragment.kt
│       │   │   ├── ProfileFragment.kt
│       │   │   ├── SplashActivity.kt
│       │   │   ├── TipsFragment.kt
│       │   │   ├── TrackingFragment.kt
│       │   │   ├── UniversalAdapter.kt
│       │   │   └── Utils.kt
│       │   └── res/                  # Layouts, drawables, menus, values, xml
│       ├── test/java/com/greengauge/ # JVM unit tests
│       └── androidTest/              # Android instrumented tests
├── AUDIT_REPORT.md
├── FIRESTORE_RULES.md
├── TESTING.md
├── build.gradle.kts
├── gradle/libs.versions.toml
└── settings.gradle.kts
```

## Firebase Configuration Instructions

1. Create or open your Firebase project (`greengauge-7b8de` or your own project) in the [Firebase Console](https://console.firebase.google.com/).
2. Enable **Authentication** providers:
   - **Email/Password**
   - **Google** (add your debug/release SHA-1 fingerprint to the Android app in Project Settings, then download the updated `google-services.json` and update `default_web_client_id` in `app/src/main/res/values/strings.xml` with your OAuth 2.0 Web Client ID `*.apps.googleusercontent.com`).
3. Enable **Cloud Firestore** and deploy the security rules from [`FIRESTORE_RULES.md`](FIRESTORE_RULES.md).
4. Enable **Firebase Storage** and deploy the Storage rules from [`FIRESTORE_RULES.md`](FIRESTORE_RULES.md) if using profile photo uploads.
5. Place your project's `google-services.json` inside `app/`.

## Screenshots

| Dashboard | Carbon Tracking | Eco Products | Tips & Profile |
|---|---|---|---|
| *Add screenshot* | *Add screenshot* | *Add screenshot* | *Add screenshot* |

## Installation & Build Instructions

1. Clone the repository:
   ```bash
   git clone <your-repo-url>
   cd Greengauge
   ```
2. Open in **Android Studio** (or ensure `ANDROID_HOME` / `local.properties` points to your local Android SDK).
3. Run unit tests and build APKs:
   ```powershell
   .\gradlew.bat clean test :app:assembleDebug :app:assembleRelease
   ```
4. Generated APKs will be located at:
   - Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
   - Release APK: `app/build/outputs/apk/release/app-release-unsigned.apk` (configure signing config for Play Store distribution)

## Future Improvements

- Migrate legacy `GoogleSignIn` client APIs to Android Credential Manager (`androidx.credentials`).
- Migrate ZXing `IntentIntegrator` to CameraX + ML Kit Barcode Scanning.
- Add offline Room caching synced with Firestore snapshots.
- Add push notification scheduling with Firebase Cloud Messaging topics.

