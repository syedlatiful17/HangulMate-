<<<<<<< HEAD
<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/f7bdda4f-cd63-4c79-bc3c-3875f1a51636

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device
7. If you have already published your app in AI Studio, please [request upload key reset](https://support.google.com/googleplay/android-developer/answer/9842756#zippy=%2Crequest-an-upload-key-reset) in Google Play Console.
=======
# HangulMate — React Native / Expo starter

A beginner-friendly Android + iOS MVP based on the HangulMate SRS (REQ-1 to REQ-9).

## What works in this starter
- Five-tab mobile navigation
- Home dashboard with XP and streak display
- Four survival mission scenarios with Korean audio playback
- Trilingual Korean / English / Bengali dictionary search
- Flashcards with flip, pronunciation, Hard / Good / Easy review actions
- Formal / informal Korean example switcher and etiquette guidance
- Local conversation practice demo
- Quiz Arena with score tracking
- Mistake DNA list based on incorrect answers / Hard flashcard ratings
- SQLite persistence for XP, streak, and mistake history

## Important scope note
This is a functional local MVP, not yet the production release described by the SRS. Login, Google/Apple sign-in, live Gemini conversations, real speech recognition, push notifications, full offline/cloud conflict resolution, biometric authentication, and production SRS scheduling need additional configuration and testing. The chat screen is deliberately labelled DEMO MODE; it does not pretend to call Gemini.

## 1. Install prerequisites
- Install Node.js LTS: https://nodejs.org/
- Install Expo Go on your Android phone (Google Play) for quick testing.
- On Windows, use PowerShell or the VS Code terminal.

## 2. Create the Expo project
Open PowerShell and run:

```bash
npx create-expo-app@latest HangulMate --template blank-typescript
cd HangulMate
```

If Expo asks which SDK to use, choose the latest stable option.

## 3. Install native packages
```bash
npx expo install expo-sqlite expo-speech
```

## 4. Copy the starter files
Unzip this package. Copy its `App.tsx` into the root of your newly created `HangulMate` project, replacing the generated `App.tsx`.

The `supabase/schema.sql` file is optional for the later cloud stage.

## 5. Run the app
```bash
npx expo start
```
Scan the QR code with Expo Go on Android. For an iOS simulator, use a Mac with Xcode installed and press `i`. A physical iPhone can also use Expo Go with the same development server.

## 6. Try the features
- Tap Missions and select a scenario.
- Tap the speaker icons to hear Korean pronunciation.
- Open Study to flip flashcards. Choose Hard to add a word to Mistake DNA.
- Search the dictionary using Korean, English, or Bengali.
- Try the quiz and check your score.
- XP and mistake records are saved locally in SQLite.

## 7. Next production steps
1. Create a Supabase project and apply `supabase/schema.sql`.
2. Add Supabase Auth and user profile screens.
3. Move Gemini calls to a secure server / Supabase Edge Function. Never put a Gemini secret key in the mobile app.
4. Add native speech-to-text and audio recording permissions.
5. Implement real spaced-repetition scheduling and sync queue.
6. Add notifications, biometric sign-in, tests, accessibility, and store builds.

## Reference docs
- Expo project creation: https://docs.expo.dev/get-started/create-a-project/
- Expo SQLite: https://docs.expo.dev/versions/latest/sdk/sqlite/
- Expo Speech: https://docs.expo.dev/versions/latest/sdk/speech/
- Supabase + Expo: https://supabase.com/docs/guides/getting-started/quickstarts/expo-react-native
>>>>>>> 7b67b3e9cf92b66050e1030c6a0d1641968bef2b
