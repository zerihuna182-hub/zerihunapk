# ETHIOGENIUS – AI Smart Learning
**Developer:** Zerihun Alemayehu

## 1. Architecture & Security Overview
- **UI**: Kotlin + Jetpack Compose + Material 3 (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`)
- **Authentication**: Firebase Authentication with Google Sign-In via Jetpack `CredentialManager`
- **Database**: Cloud Firestore (Enterprise named database configured in `app/src/main/res/values/firebase_applet_config.xml`)
- **AI Engine**: Gemini via **Firebase AI Logic** (`Firebase.ai` + Firebase App Check) — **zero Gemini API keys are ever packaged in the APK**
- **Languages**: Afaan Oromoo (`om`), English (`en`), Amharic (`am`) — switchable anytime
- **Android Support**: Android 8.0+ (Oreo, API 26+)

## 2. Firebase Console & Optional Extensions Setup
Firebase Auth (Google Sign-In), Cloud Firestore, Firebase AI Logic, and App Check are already provisioned via `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml`.

To additionally enable **Firebase Cloud Messaging (FCM)** and **Firebase Storage** in your Firebase Console:
1. Open the [Firebase Console](https://console.firebase.google.com/) and select project `gen-lang-client-0372229301`.
2. **Firebase Storage**: Navigate to **Build > Storage > Get started**, then deploy rules restricting `/avatars/{userId}/...` to `request.auth.uid == userId`.
3. **Push Notifications (FCM)**: Navigate to **Engage > Messaging** to send topic broadcasts (`ethiogenius_students`), or deploy the Cloud Functions scheduler in `backend/functions/index.js`.
4. **Deploy Security Rules**:
   ```bash
   firebase deploy --only firestore:rules
   ```

## 3. Cloud Functions Backend (`backend/functions/index.js`)
The `backend/functions/index.js` reference provides:
- Daily scheduled FCM study reminder push notifications (`sendDailyStudyReminders`).
- Server-side weekly/monthly leaderboard reset scheduler (`resetPeriodicLeaderboards`).

To deploy Cloud Functions (requires Firebase Blaze plan):
```bash
cd backend/functions
npm install
firebase deploy --only functions
```

## 4. Building Debug & Release APKs / App Bundles
- **Compile Kotlin**:
  ```bash
  gradle :app:compileDebugKotlin
  ```
- **Build Debug APK**:
  ```bash
  gradle :app:assembleDebug
  ```
  Output: `app/build/outputs/apk/debug/app-debug.apk`
- **Build Release App Bundle (.aab)** (with `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD` environment variables):
  ```bash
  gradle :app:bundleRelease
  ```
  Output: `app/build/outputs/bundle/release/app-release.aab`
