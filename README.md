# VitalPulse – Android Health & Wellness Tracker

![Kotlin](https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-1C6B57?logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean-1C6B57)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-3DDC84?logo=android&logoColor=white)
![Target SDK](https://img.shields.io/badge/Target%20SDK-35-3DDC84?logo=android&logoColor=white)

**VitalPulse** is a minimal, editorial-style Android Health & Wellness application built 100% with **Kotlin** and **Jetpack Compose**. Designed with a restrained, distraction-free color system (warm neutral surfaces + single Sage Forest accent), it combines real hardware step tracking, overnight sleep session tracking, custom Compose Canvas visualizations, and a bilingual Vietnamese healthy nutrition REST API.

> **[Download Demo APK (v2.0.0)](https://github.com/Novem07/VitalPulse-Android/releases/tag/v2.0.0)** — Install directly on Android 8.0+ (Vietnamese default with instant English switch; 7-day sample history seeded on first launch).

---

## Screenshots

| Today Dashboard (Light) | Health Trends (Canvas Charts) | Vietnamese Healthy Meals (REST API) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01_today_light.png" width="250" alt="Today Dashboard Light" /> | <img src="docs/screenshots/02_trends_light.png" width="250" alt="Health Trends Charts" /> | <img src="docs/screenshots/03_nutrition_light.png" width="250" alt="Vietnamese Healthy Meals" /> |

| Dish Details & Macros | Profile, Language & Theme | Today Dashboard (Dark Mode) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/04_meal_detail_light.png" width="250" alt="Meal Details and Macros" /> | <img src="docs/screenshots/05_profile_light.png" width="250" alt="Profile and Settings" /> | <img src="docs/screenshots/06_today_dark.png" width="250" alt="Today Dashboard Dark" /> |

---

## Key Features

### 1. Daily Health Overview & Live Sensors (`Today` / `Hôm nay`)
- **Daily Readiness Score (0–100)**: Pure domain UseCase weighting hydration (30%), sleep (30%), resting heart rate (20%), and steps (20%), paired with a clean 4-bar breakdown and contextual daily guidance.
- **Real Hardware Step Counter**: Integrates Android's ultra low-power `Sensor.TYPE_STEP_COUNTER` (with `TYPE_STEP_DETECTOR` fallback) wrapped in a cold Kotlin `callbackFlow`, complete with Android 10+ `ACTIVITY_RECOGNITION` runtime permission flow and daily DataStore baseline persistence (handles mid-day reboots & manual fallback).
- **Overnight Sleep Tracker**: Tap **Bắt đầu ngủ / Start Sleep** at bedtime (persists start timestamp in DataStore so it survives app restarts overnight), view live ticking elapsed sleep time, and tap **Đã thức dậy / I'm Awake** to compute and record exact sleep hours to Room — plus a **Manual Entry** option if forgotten.
- **Hydration & Vital Journal**: Animated Compose Canvas hydration ring with quick `+250 ml` / `+500 ml` logging, validated bottom-sheet entry for vitals, and grouped daily journal with delete + `Undo` Snackbar.

### 2. Health Trends & Custom Canvas Charts (`Trends` / `Xu hướng`)
- **Segmented Period Selector (`7D` / `14D` / `30D`)**: Driven reactively by `StateFlow` + `flatMapLatest`.
- **Custom Compose Canvas Visualizations**: Smooth cubic Bezier heart rate curve and daily hydration bar chart with dashed goal line, optimized by hoisting `Stroke`, `PathEffect`, and date formatting out of draw loops.
- **KPI Metrics**: Average BPM, Average Hydration, Average Sleep, and active Hydration Streak.

### 3. Vietnamese Healthy Nutrition (`Nutrition` / `Thực đơn`)
- **RESTful API + Offline Resilience**: Fetches curated healthy Vietnamese dishes (Phở gà ta ít béo, Gỏi cuốn tôm thịt, Cơm gạo lứt ức gà, Canh chua cá lóc, Bún chả cá thác lác, Cháo cá hồi bí đỏ, etc.) via **Retrofit + OkHttp + Kotlinx Serialization** with bundled offline fallback and **Room** bookmarks.
- **Vietnamese Diacritic-Insensitive Debounced Search**: Typing `"pho ga"` or `"canh chua"` matches accented Vietnamese names seamlessly via Unicode `Normalizer` + `Flow.debounce(250ms)`.
- **Complete Nutrition Detail**: Hero photo via Coil 3, full macro breakdown (Calories, Protein, Carbs, Fat), localized ingredients & preparation steps, offline bookmarking, and one-tap logging into Today's journal.

### 4. Instant Localization, Adaptive Theme & Production Readiness (`Profile` / `Hồ sơ`)
- **Vietnamese Default + Instant English Toggle**: Powered by `@Immutable` `AppStrings` via `CompositionLocalProvider` — switches the entire UI, charts, dates, and insights instantaneously without Activity recreation.
- **System-Synced Light & Dark Mode**: Defaults to Android System theme (`ThemeMode.SYSTEM`) with manual Light/Dark override and automatic status/navigation bar contrast syncing via `WindowCompat`.
- **Live BMI Gauge & Goals**: Editable personal targets persisted in Jetpack DataStore Preferences.
- **Firebase-Ready Analytics Abstraction**: `AnalyticsTracker` interface with an in-app debug event inspector, decoupled via Hilt DI.

---

## Architecture & Performance

VitalPulse follows **MVVM + Clean Architecture** with **Unidirectional Data Flow (UDF)**:

```text
┌────────────────────────────────────────────────────────────────┐
│                          UI Layer                              │
│  Jetpack Compose (@Immutable States) · Canvas · Type-Safe Nav  │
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
│  Room Database   Retrofit + OkHttp   DataStore   Step Sensor   │
│ (Logs, Bookmarks) (VN Meals API)    (Goals/Sleep) (callbackFlow)│
└────────────────────────────────────────────────────────────────┘
```

### Compose Performance Practices Applied
- `@Immutable` annotations on UI state & domain display models for Compose compiler skippability.
- `remember` for `Stroke`, `PathEffect`, and chart ranges outside `Canvas` draw scopes.
- Stable `key`s across all `LazyColumn` and `LazyRow` items.
- Lifecycle-aware state collection via `collectAsStateWithLifecycle()` and `SharingStarted.WhileSubscribed(5_000)`.

---

## Tech Stack

| Category | Libraries & APIs |
| :--- | :--- |
| **Language** | Kotlin 2.1, Coroutines, Flow (`StateFlow`, `Channel`, `callbackFlow`, `combine`, `flatMapLatest`, `debounce`) |
| **UI** | Jetpack Compose (BOM 2025.04), Material 3, Custom Canvas, Editorial Hairline Design |
| **Navigation** | Navigation Compose 2.8 (Type-Safe `@Serializable` Routes) |
| **DI** | Dagger Hilt (KSP) |
| **Persistence** | Room Database 2.7 (KSP), Jetpack DataStore Preferences |
| **Hardware** | Android `SensorManager` (`TYPE_STEP_COUNTER` / `TYPE_STEP_DETECTOR`), `ACTIVITY_RECOGNITION` |
| **Networking** | Retrofit 2.11, OkHttp 4.12, Kotlinx Serialization |
| **Images** | Coil 3 (`coil-compose`, `coil-network-okhttp`) |
| **Testing** | JUnit 4, `kotlinx-coroutines-test`, Turbine, MockK (**13/13 unit tests passing**) |

---

## Build & Run

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
