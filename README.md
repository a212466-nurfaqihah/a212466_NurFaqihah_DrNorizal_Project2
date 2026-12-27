# StudyBuddy — Project 2

A connected, persistent and hardware-aware Android study companion app built with **Kotlin** and **Jetpack Compose** for **TTTM2213 Mobile Application Programming**.

## Project Description

StudyBuddy upgrades Project 1 from a 5-screen local UI app into a full-featured **7-screen** learning platform. It combines permanent offline storage (**Room**), real-time cloud collaboration (**Firebase Firestore**), live web data (**Free Dictionary REST API**), and on-device hardware sensing (**Ambient Light Sensor**) to help students learn more efficiently and comfortably.

## SDG Theme

**SDG 4: Quality Education**
Students often struggle with disorganized study materials, limited peer support, slow vocabulary lookup and poor lighting while studying. StudyBuddy addresses these challenges by uniting offline study management, community knowledge sharing, instant word definitions and eye-care lighting alerts in one mobile app.

## Key Features (7 Screens)

1. **Home** — Study dashboard featuring the live **Eye-Care Monitor** card (`EyeCareLightCard()`) driven by the Ambient Light Sensor.
2. **Plan** — Manages personal study plans and tasks (stored offline via Room).
3. **Lecture** — Organizes lecture content and study progress.
4. **Practice** — Interactive practice screen for reviewing concepts.
5. **Notes** — Personal study notes persisted locally via Room.
6. **Community Hub** (`CommunityScreen.kt`) — Shared feed synced in real time with **Firebase Firestore** where students post and delete study tips.
7. **Smart Dictionary** (`DictionaryScreen.kt`) — Live REST API lookup displaying phonetic spelling, meanings, examples, synonyms and quick study term chips.

## Four Technical Pillars

| Pillar | Implementation | Key Files / Methods |
| :--- | :--- | :--- |
| **Local Persistence** | **Room Database** (offline personal storage) | `@Entity`, `@Dao` (`@Insert`, `@Query`), `@Database`, connected via `StudyBuddyViewModel.kt` |
| **Cloud Integration** | **Firebase Firestore** (real-time community feed & offline cache) | `CommunityScreen.kt` (`communityPosts`, `SharePostDialog`), `StudyBuddyViewModel.kt` (`startObservingCommunity()`, `shareToCommunity()`, `deleteCommunityPost()`) |
| **Web API** | **Free Dictionary API** (`https://api.dictionaryapi.dev/api/v2/entries/en/{word}`) via HTTP **`GET`** & `HttpURLConnection` | `DictionaryScreen.kt` (`fetchWordDefinition()` on `Dispatchers.IO`, `parseDictionaryJson()` using `org.json` / `JSONArray`) |
| **Hardware Sensor** | **Ambient Light Sensor** (`Sensor.TYPE_LIGHT`, no extra permission needed) | `LightSensorMonitor.kt` (`SensorManager`, `onSensorChanged`), `MainActivity.kt` (`EyeCareLightCard()` with `DisposableEffect`: `ON_RESUME` / `ON_PAUSE`) |

### Eye-Care Light Thresholds
- **Too Dim:** `< 100 lux`
- **Optimal:** `100 – 1,000 lux`
- **Very Bright:** `> 1,000 lux`

### Offline Behavior
- **Room Database:** Fully functional offline.
- **Ambient Light Sensor:** Fully functional offline (on-device hardware).
- **Firebase Firestore:** Default offline caching keeps previously loaded posts viewable and queues new posts to sync once internet returns.
- **Dictionary Web API:** Requires an active internet connection and displays a handled error message instead of crashing when offline.

## Tech Stack & Dependencies

- **Language & UI:** Kotlin, Jetpack Compose, Material Design 3
- **Architecture:** MVVM (`StudyBuddyViewModel.kt`), Kotlin Coroutines (`Dispatchers.IO`)
- **Local Database:** Room Persistence Library
- **Cloud Backend:** Firebase Firestore (Firebase BoM `35.3.0`)
- **Networking & JSON:** Android `HttpURLConnection` (HTTP `GET`) & `org.json` (`JSONArray`)
- **Sensors:** Android `SensorManager` (`Sensor.TYPE_LIGHT`)
- **Permissions:** `INTERNET` only (`Sensor.TYPE_LIGHT` requires no manifest permission)

## Setup Instructions

1. Clone this repository:
   ```bash
   git clone [https://github.com/a212466-nurfaqihah/a212466_NurFaqihah_DrNorizal_Project1.git](https://github.com/a212466-nurfaqihah/a212466_NurFaqihah_DrNorizal_Project1.git)
   ```
2. Open **Android Studio** and select **File → Open**, then choose the cloned folder.
3. **Firebase Configuration:**
   - Ensure `google-services.json` is inside the `app/` directory (replace it with your own Firebase Console config if connecting to a separate Firestore database).
   - Verify Cloud Firestore is enabled in **Firebase Console → Firestore Database**.
   - *(Note: `firebase-analytics` is commented out in `build.gradle.kts` to avoid a Kotlin metadata version mismatch between `2.4.0` and `2.2.0`.)*
4. Click **Sync Project with Gradle Files** and wait for sync to complete.
5. Run the app on a physical Android device or Emulator:
   - **Testing the Light Sensor on Emulator:** Open **Extended Controls (`...`) → Virtual Sensors → Additional sensors → Light** and adjust the lux slider.
   - **Testing the Dictionary API:** Ensure the device/emulator has internet access, open **Dictionary** and search a word or tap a quick term chip.
   - **Testing Firestore Sync:** Open **Community Hub**, tap **`+`** to share a tip, and verify live updates in **Firebase Console → Firestore Database → Data**.

## Project Links

- **VSR Video (YouTube Unlisted):** `https://youtu.be/GqyQvnai8Oc?si=_xafk93RG32mQhnJ`
- **e-Portfolio (GitHub Pages):** `https://github.com/a212466-nurfaqihah/a212466_NurFaqihah_DrNorizal_Project2`
- **Project 1 Repository:** `https://github.com/a212466-nurfaqihah/a212466_NurFaqihah_DrNorizal_Project1`

## Acknowledgements & References

- **Free Dictionary API:** `https://api.dictionaryapi.dev/`
- **Firebase & Android Developers Documentation**
- **AI Assistance:** Used for drafting documentation, debugging guidance, and presentation preparation.

## Author

- **Name:** `NUR FAQIHAH BINTI MUHAMAD FAISAL`
- **Matric No:** `A212466`
- **Programme:** `BACHELOR IN COMPUTER SCIENCE (HONS) MAJORING IN NETWORK TECHNOLOGY`
- **Instructor:** `DR. MOHAMAD NORIZAL BIN ABDULLAH`
- **Course:** TTTM2213 Mobile Application Programming
