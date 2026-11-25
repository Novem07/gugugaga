# VitalPulse – Android Health & Wellness Tracker

![Kotlin](https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean-0D9488)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-3DDC84?logo=android&logoColor=white)
![Target SDK](https://img.shields.io/badge/Target%20SDK-35-3DDC84?logo=android&logoColor=white)

**VitalPulse** is a modern, offline-first Android Health & Wellness application built 100% with **Kotlin** and **Jetpack Compose**. It demonstrates clean MVVM architecture, reactive Kotlin Flows, custom Compose Canvas visualizations, RESTful API integration, local persistence, dependency injection, and unit testing.

> **[Download Demo APK (v1.0.0)](https://github.com/Novem07/VitalPulse-Android/releases/tag/v1.0.0)** — Install directly on Android 8.0+ (sample 7-day data is pre-seeded on first launch).

---

## Screenshots

| Today Dashboard (Light) | Health Trends (Canvas Charts) | Healthy Nutrition (Live API) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01_today_light.png" width="250" alt="Today Dashboard Light" /> | <img src="docs/screenshots/02_trends_light.png" width="250" alt="Health Trends Charts" /> | <img src="docs/screenshots/03_nutrition_light.png" width="250" alt="Healthy Nutrition Feed" /> |

| Meal Details & Logging | Profile, Goals & BMI Gauge | Today Dashboard (Dark Mode) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/04_meal_detail_light.png" width="250" alt="Meal Details" /> | <img src="docs/screenshots/05_profile_light.png" width="250" alt="Profile and Goals" /> | <img src="docs/screenshots/06_today_dark.png" width="250" alt="Today Dashboard Dark" /> |

---

## Key Features

### 1. Daily Wellness Dashboard (`Today`)
- **Dynamic Wellness Readiness Score (0–100)**: Computed by a pure domain UseCase weighting hydration (30%), sleep (30%), resting heart rate (20%), and daily steps (20%).
- **AI Wellness Coach Card**: Contextual recommendations prioritized dynamically from today's vitals and personal targets.
- **Animated Hydration Ring (Compose Canvas)**: Smooth arc animation with one-tap `+250 ml` / `+500 ml` quick logging.
- **Interactive Vital Logging & Undo**: Log Water, Heart Rate (BPM), Sleep, and Steps via a validated `ModalBottomSheet`, and delete entries with an `Undo` Snackbar backed by Room.

### 2. Health Trends & Custom Canvas Charts (`Trends`)
- **Interactive Period Switching (`7D` / `14D` / `30D`)**: Powered by reactive `StateFlow` + `flatMapLatest`.
- **Heart Rate Trend Line Chart**: Custom Jetpack Compose `Canvas` cubic Bezier curve with vertical gradient fill and reference gridlines.
- **Hydration Bar Chart**: Custom `Canvas` rounded bars with dashed daily goal reference line and goal-achievement highlights.
- **KPI Summary**: Average BPM, Average Hydration, Average Sleep, and Goal Streak tracking.

### 3. Healthy Nutrition Discovery (`Nutrition` & `Meal Detail`)
- **Live RESTful API Integration**: Powered by [TheMealDB API](https://www.themealdb.com/) using **Retrofit + OkHttp + Kotlinx Serialization** (zero API key required).
- **Real-time Debounced Search**: `StateFlow` + `debounce(350ms)` + `distinctUntilChanged()` + `flatMapLatest` prevents redundant network requests.
- **Complete UI State Handling**: Custom animated Shimmer loading skeletons, Error state with Retry, Empty state, and smooth Coil 3 async image loading.
- **Offline Bookmarking & Logging**: Save favorite recipes locally in **Room** (synced reactively across screens) and log meal calories directly into Today's vitals.

### 4. Profile, Goals & Production Readiness (`Profile`)
- **Preferences DataStore**: Persists user goals (Water, Sleep, Steps), body metrics (Height, Weight), and live **BMI Gauge Bar**.
- **Light / Dark / System Theme**: Instant reactive theme switching persisted across restarts.
- **Internationalization (i18n)**: Full English (`values`) and Vietnamese (`values-vi`) string resources.
- **Analytics Abstraction**: `AnalyticsTracker` interface with a live in-app event inspector — designed to plug in `FirebaseAnalytics` without changing any ViewModel or UI code.

---

## Architecture

VitalPulse follows **MVVM + Clean Architecture** with **Unidirectional Data Flow (UDF)**:

```text
┌────────────────────────────────────────────────────────────────┐
│                          UI Layer                              │
│  Jetpack Compose Screens + Custom Canvas + Type-Safe NavHost   │
│         ▲ StateFlow<UiState>            │ User Intents         │
│         │                               ▼                      │
│     ViewModels (Hilt + viewModelScope + Flow operators)        │
└──────────────────────────┬─────────────────────────────────────┘
                           │
┌──────────────────────────▼─────────────────────────────────────┐
│                        Domain Layer                            │
│  Pure Kotlin Models · Repository Interfaces · UseCases         │
│  (CalculateWellnessScoreUseCase, GenerateHealthInsightUseCase) │
└──────────────────────────┬─────────────────────────────────────┘
                           │
┌──────────────────────────▼─────────────────────────────────────┐
│                         Data Layer                             │
│   Room Database       Retrofit + OkHttp      DataStore Prefs   │
│  (VitalLogs, Meals)    (TheMealDB API)      (Goals & Theme)    │
└────────────────────────────────────────────────────────────────┘
```

---

## Tech Stack

| Category | Libraries & Tools |
| :--- | :--- |
| **Language** | Kotlin 2.1, Coroutines, Flow (`StateFlow`, `Channel`, `combine`, `flatMapLatest`, `debounce`) |
| **UI** | Jetpack Compose (BOM 2025.04), Material 3, Custom Canvas, Animated Shimmer |
| **Navigation** | Navigation Compose 2.8 (Type-Safe `@Serializable` Routes) |
| **DI** | Dagger Hilt (with KSP) |
| **Local Storage** | Room Database 2.7 (KSP), Jetpack DataStore Preferences |
| **Networking** | Retrofit 2.11, OkHttp 4.12, Kotlinx Serialization |
| **Images** | Coil 3 (`coil-compose`, `coil-network-okhttp`) |
| **Testing** | JUnit 4, `kotlinx-coroutines-test`, Turbine, MockK |

---

## Project Structure

```text
app/src/main/java/com/vitalpulse/app/
├── core/
│   ├── analytics/       # AnalyticsTracker interface & DefaultAnalyticsTracker (Firebase-ready)
│   ├── common/          # AppResult<T>, safeApiCall (CancellationException-safe), DateUtils
│   └── di/              # Hilt Modules (DatabaseModule, NetworkModule, AppModule)
├── domain/
│   ├── model/           # Pure Kotlin domain models (HealthModels, MealModels, UserProfile)
│   ├── repository/      # Repository contracts
│   └── usecase/         # Business logic (WellnessScore, HealthInsight)
├── data/
│   ├── local/           # Room Database, DAOs, Entities
│   ├── remote/          # Retrofit MealDbApi & Kotlinx Serialization DTOs
│   ├── preferences/     # DataStore Preferences implementation
│   └── repository/      # Repository implementations + first-launch 7-day sample seeder
└── ui/
    ├── theme/           # Material 3 Light/Dark color schemes & typography
    ├── navigation/      # Type-safe Routes & VitalPulseNavHost
    ├── components/      # Custom Compose Canvas Charts, Shimmer, State Cards
    ├── home/            # Dashboard Screen, ViewModel, LogVitalSheet
    ├── trends/          # Analytics Trends Screen & ViewModel
    ├── nutrition/       # Nutrition Feed, Meal Detail Screen & ViewModels
    └── profile/         # Goals, BMI Gauge, Theme Switcher & Analytics Inspector
```

---

## Build & Run

1. Open the project in **Android Studio** (Ladybug / Meerkat or newer, JDK 17+).
2. Sync Gradle and run the `app` configuration on an Android 8.0+ emulator or physical device.
3. Or build and run unit tests from the terminal:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

> **Note:** On first launch, VitalPulse seeds 7 days of realistic sample health entries automatically so the Dashboard and Trends charts are populated right away.
