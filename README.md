# Gugugaga – Android Calorie, Weight Control & Wellness Tracker

![Kotlin](https://img.shields.io/badge/Kotlin-2.1.20-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-1C6B57?logo=jetpackcompose&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%2B%20Clean-1C6B57)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-3DDC84?logo=android&logoColor=white)
![Target SDK](https://img.shields.io/badge/Target%20SDK-35-3DDC84?logo=android&logoColor=white)

**Gugugaga** is a minimal, editorial-style Android Calorie, Weight Control & Wellness application built 100% with **Kotlin** and **Jetpack Compose**. Designed with a restrained, distraction-free color system (warm neutral surfaces + Sage Forest accent), it helps you **lose, maintain, or gain weight** through BMR/TDEE-driven calorie & macro tracking, smart goal-adapted notifications, real hardware step counting, overnight sleep tracking, custom Compose Canvas charts, and a bilingual Vietnamese healthy nutrition REST API.

---

## Key Features

### 1. Flexible Weight Control & Calorie Tracking (`Hôm nay` / `Today`)
- **Lose, Maintain, or Gain Weight**: Instant segmented switch between **Giảm cân (Lose)**, **Giữ cân (Maintain)**, and **Tăng cân (Gain)** backed by the **Mifflin-St Jeor BMR & TDEE** calculator, customizable weekly pace (`0.25` / `0.5` / `0.75 kg/week`), target weight ETA, or optional manual calorie override.
- **Calories In, Burned & Net Ring**: Animated custom Compose Canvas ring tracking Food In, Exercise Burned, Net Calories, remaining/over budget, and live **Protein / Carbs / Fat** macro progress bars.
- **Fast Logging**: Log meals by slot (**Sáng / Trưa / Tối / Phụ**) with quick calorie presets & optional macros, log workouts (`EXERCISE`), or log morning weigh-ins (`WEIGHT`) that auto-sync with your live BMI and TDEE.
- **Readiness, Hydration, Sleep & Live Steps**: Daily 0–100 Readiness Score, quick `+250 ml` / `+500 ml` hydration ring, overnight sleep timer, and `Sensor.TYPE_STEP_COUNTER` live step tracking.

### 2. Smart Goal-Adapted Reminders (`Lời nhắc & Thông báo` / `Reminders`)
- **Daily Local Notifications (`AlarmManager` + `BootReceiver`)**: Pre-configured schedule for **Morning Weigh-In (07:00)**, **Breakfast (07:30)**, **Hydration (10:00)**, **Lunch (12:00)**, **Afternoon Snack (15:30)**, **Dinner (18:30)**, and **Evening Calorie Review (20:30)**.
- **Goal-Tailored Coaching Copy**: Notification text adapts automatically to your active goal (e.g., reminding you to hit your surplus snack for **Weight Gain**, or keeping dinner light to protect your deficit for **Weight Loss**).
- **Full Customization & Test Alert**: Edit reminder times & custom notes, create or delete your own custom reminders, handle Android 13+ `POST_NOTIFICATIONS` permission smoothly, and trigger an instant **Test Notification**.

### 3. Calorie, Weight & Health Trends (`Xu hướng` / `Trends`)
- **Segmented Period Selector (`7D` / `14D` / `30D`)** driven reactively by `StateFlow` + `flatMapLatest`.
- **Custom Compose Canvas Charts**:
  - **Daily Net Calorie Bar Chart** with dashed daily target line and goal-aware bar coloring.
  - **Weight Progress Bezier Curve** with dashed target weight line.
  - **Resting Heart Rate Curve** & **Daily Hydration Bar Chart**.

### 4. Vietnamese Healthy Nutrition (`Thực đơn` / `Nutrition`)
- **RESTful API + Offline Fallback**: Fetches curated healthy Vietnamese dishes via **Retrofit + OkHttp + Kotlinx Serialization** (`https://raw.githubusercontent.com/Novem07/gugugaga/main/api/vietnamese_meals.json`) with bundled offline JSON and Room bookmarks.
- **Goal-Fit Highlights & 1-Tap Calorie Logging**: Highlights dishes aligned with your weight goal, supports 1-tap quick logging on cards, and offers **Meal Slot + Serving Multiplier (`0.5x`–`2x`)** inside Meal Detail to log scaled calories & macros directly into Today.

### 5. Profile, Instant Bilingual Switch & Adaptive Theme (`Hồ sơ` / `Profile`)
- **Vietnamese Default + Instant English Toggle** via `@Immutable` `AppStrings` & `CompositionLocalProvider`.
- **System-Synced Light & Dark Mode** (`ThemeMode.SYSTEM` / `LIGHT` / `DARK`).

---

## Tech Stack

| Category | Libraries & APIs |
| :--- | :--- |
| **Language** | Kotlin 2.1, Coroutines, Flow (`StateFlow`, `Channel`, `callbackFlow`, `combine`, `flatMapLatest`, `debounce`) |
| **UI** | Jetpack Compose (BOM 2025.04), Material 3, Custom Canvas, Editorial Hairline Design |
| **Navigation** | Navigation Compose 2.8 (Type-Safe `@Serializable` Routes) |
| **DI** | Dagger Hilt (KSP) |
| **Persistence** | Room Database 2.7 (KSP), Jetpack DataStore Preferences |
| **Notifications & Hardware** | `AlarmManager`, `NotificationCompat`, `BootReceiver`, `SensorManager` (`TYPE_STEP_COUNTER`) |
| **Networking** | Retrofit 2.11, OkHttp 4.12, Kotlinx Serialization, Coil 3 |
| **Testing** | JUnit 4, `kotlinx-coroutines-test`, Turbine, MockK |

---

## Build & Run

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```
