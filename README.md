# UM Smart Library (WIA2007)

A native Android application (Java + XML + Material 3 DayNight) for **Universiti Malaya (Perpustakaan Utama)** featuring real-time library occupancy tracking, QR digital check-in/out with visit history, an AI study-space recommender & dynamic peak-hour forecaster, and double-booking-safe discussion room reservations backed by Firebase.

---

## Architecture & Package Structure

Single-activity architecture (`MainActivity`) powered by **Android Navigation Component** and **BottomNavigationView**, organized cleanly by layer:

- `com.um.smartlibrary.ui.*` — Fragments, Adapters, and `QrScannerActivity` (`auth`, `dashboard`, `checkin`, `ai`, `booking`, `profile`)
- `com.um.smartlibrary.data.model` — Firestore POJOs (`Student`, `StudyZone`, `CheckInLog`, `DiscussionRoom`, `Reservation`, `HourlyForecast`, `StudyPreferences`, `ZoneRecommendation`)
- `com.um.smartlibrary.data.repository` — Firebase Auth (with email verification), Firestore real-time listeners (`zones`, `roomLocks`, `reservations`, `checkInLogs`), atomic transactions, and `SeedDataHelper`
- `com.um.smartlibrary.ai` — `StudySpaceRecommender` interface, offline `LocalHeuristicRecommender`, `PeakHourForecaster` (Weekday/Weekend + live occupancy blending), and optional Retrofit `GeminiAiRecommender`
- `com.um.smartlibrary.utils` — Pure-Java domain validators (`ValidationUtils`, `OccupancyUtils`, `BookingUtils`, `QrCodeUtils`)

---

## Design System Tokens (`res/values/colors.xml` & `res/values-night/colors.xml`)

- **Light Mode**: Off-White (`#F8F9FA`) background, Pure White (`#FFFFFF`) cards with `1dp` hairline stroke (`#E5E7EB`), Deep Forest Green (`#2E7D32`) & Soft Sage (`#839174`) accents, Deep Charcoal (`#1A1A1A`) text.
- **Dark Mode**: Automatically supported via `Theme.Material3.DayNight.NoActionBar` and `values-night/colors.xml`.
- **Capacity Status Pills**:
  - Low (`< 50%`): `#2E7D32` on `#E8F5E9`
  - Moderate (`50%–80%`): `#B45309` on `#FEF3C7`
  - High (`> 80%`): `#B91C1C` on `#FEE2E2`

---

## Firestore Schema

| Collection | Document ID | Fields |
| :--- | :--- | :--- |
| `users` | `{uid}` | `uid`, `userId` (matric), `fullName`, `email`, `faculty`, `studyLevel`, `currentCheckInZone`, `currentCheckInZoneName` |
| `zones` | `{zoneId}` | `zoneId`, `name`, `floorLevel`, `floorLabel`, `noiseLevel`, `hasPowerOutlets`, `occupiedSeats`, `totalSeats`, `description` |
| `checkInLogs` | `{logId}` | `logId`, `userId`, `zoneId`, `zoneName`, `action` (`CHECK_IN` / `CHECK_OUT`), `timestamp` |
| `rooms` | `{roomId}` | `roomId`, `name`, `floorLabel`, `capacity`, `amenities` |
| `reservations` | `{reservationId}` | `reservationId`, `roomId`, `roomName`, `userId`, `userEmail`, `date`, `startHour`, `endHour`, `status`, `createdAt` |
| `roomLocks` | `{roomId}_{date}_{startHour}` | Atomic lock document (`roomId`, `date`, `startHour`, `endHour`, `reservationId`, `userId`, `status`) preventing concurrent double-booking and powering live slot availability |

---

## Setup Instructions

1. **Firebase Configuration**:
   - Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
   - Register an Android app with package name `com.um.smartlibrary`.
   - Enable **Email/Password** sign-in under *Authentication → Sign-in method*.
   - Create a **Cloud Firestore** database.
   - Download `google-services.json` and replace the placeholder at `app/google-services.json`.
   - Deploy security rules and composite indexes from [firestore.rules](firestore.rules) and [firestore.indexes.json](firestore.indexes.json) (either via `firebase deploy --only firestore` or by pasting them into the Firebase Console).

2. **Optional Gemini AI Integration**:
   - In `app/build.gradle.kts`, replace `YOUR_GEMINI_API_KEY_HERE` in `buildConfigField("String", "GEMINI_API_KEY", ...)` with your Gemini API key.
   - Without a key, the app automatically uses `LocalHeuristicRecommender` offline.

3. **Seeding Demo Data**:
   - Sign in with a `@siswa.um.edu.my` account.
   - Open the **Profile** tab and tap **Seed Demo Firestore Data** to populate `zones` and `rooms`.
   - Use **Simulate Scan (Emulator Demo)** on the **Check-in** tab to test atomic QR check-in/out and full-zone protection without a physical camera.

4. **AI Usage Log (WIA2007 Academic Integrity)**:
   - See [AI_USAGE_LOG.md](AI_USAGE_LOG.md) for the Appendix 2(b) template and update it with your team's actual testing and edits.

---

## Running Tests

- **Unit tests** (`ValidationUtilsTest`, `OccupancyUtilsTest`, `BookingUtilsTest`, `LocalHeuristicRecommenderTest`, `PeakHourForecasterTest`):
  ```bash
  ./gradlew testDebugUnitTest
  ```
- **Espresso UI tests** (`AuthFlowEspressoTest`, `MainNavigationEspressoTest`):
  ```bash
  ./gradlew connectedDebugAndroidTest
  ```
