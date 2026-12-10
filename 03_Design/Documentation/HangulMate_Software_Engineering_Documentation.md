# HangulMate (한글메이트): Complete Academic Software Engineering Documentation

**Project Title:** HangulMate (한글메이트) — Offline-First Trilingual Korean Survival & AI Tutoring Android Application  
**Android Application ID:** `com.aistudio.hangulmate.vnqkrx` (`namespace`: `com.example`)  
**Target Platform:** Android (`minSdk = 24`, `compileSdk = 36`, `targetSdk = 36`)  
**Cloud Backend:** Named Cloud Firestore (`ai-studio-android-hangulma-f7bdda4f-cd63-4c79-bc3c-3875f1a51636`), Firebase Authentication (Google Sign-In), Firebase App Check, and Firebase AI Logic  
**Document Date:** November 29, 2026  

> **Verification & Scope Statement:** Every architectural detail, functional specification, database schema, class signature, workflow, security rule, and test case in this document is derived strictly from the inspected source code and configuration files of the HangulMate repository. Where capabilities or artifacts are absent or blocked in the runtime environment (such as live emulator screenshot capture or executed instrumented Espresso UI tests), they are explicitly identified rather than assumed.

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Problem Statement](#2-problem-statement)
3. [Project Objectives](#3-project-objectives)
4. [Functional Requirements](#4-functional-requirements)
5. [Non-Functional Requirements](#5-non-functional-requirements)
6. [Complete System Architecture Diagram](#6-complete-system-architecture-diagram)
7. [UML Use Case Diagram](#7-uml-use-case-diagram)
8. [User Flow and Application Workflow Diagram](#8-user-flow-and-application-workflow-diagram)
9. [Entity Relationship (ER) Diagram](#9-entity-relationship-er-diagram)
10. [UML Class Diagram](#10-uml-class-diagram)
11. [UML Sequence Diagram for Google Authentication](#11-uml-sequence-diagram-for-google-authentication)
12. [Database Architecture and Data Flow Diagram](#12-database-architecture-and-data-flow-diagram)
13. [Technology Stack and Tools](#13-technology-stack-and-tools)
14. [Application Screens, Visual UI & Feature Explanations](#14-application-screens-visual-ui--feature-explanations)
15. [Testing Methodology and Test Cases](#15-testing-methodology-and-test-cases)
16. [Current Limitations](#16-current-limitations)
17. [Future Enhancements](#17-future-enhancements)
18. [Project Conclusion](#18-project-conclusion)

---

## 1. Project Overview

**HangulMate (한글메이트)** is an offline-first, AI-assisted Android mobile application engineered with **Kotlin** and **Jetpack Compose** to help international learners—specifically **English** and **Bengali (বাংলা)** speakers—acquire practical Korean language survival skills for everyday life in South Korea.

Unlike generic flashcard applications, HangulMate integrates five core subsystems within a single mobile architecture:

1. **Structured Trilingual Curriculum & Offline Persistence:** Pre-seeded with **320 built-in trilingual phrases** (8 real-world categories × 20 vocabulary words + 20 daily sentences each), **5 interactive Survival Missions** (GS25 convenience store, subway ticketing, immigration desk, restaurant ordering, and university campus), and **3 Campus Etiquette Tips**, stored locally in a **Room SQLite** database (`hangulmate_offline.db`) and **Preferences DataStore** (`hangulmate_prefs`).
2. **Spaced Repetition & Adaptive Mistake DNA Engine:** An on-device scheduling engine (`SrsAndDnaEngine`) implementing an SM-2-inspired Spaced Repetition System (SRS), an error-weighted Mistake DNA health score (`0–100`), Asia/Seoul (`KST`) daily streak tracking, and dynamic multiple-choice Quiz Arena / Mistake DNA drill generation.
3. **Cloud AI Tutoring & Bidirectional Live Voice:** Integration with **Firebase AI Logic** (`com.google.firebase:firebase-ai`) protected by **Firebase App Check**, using `gemini-3.8-flash` for structured JSON trilingual tutoring, speech accuracy evaluation, polite/casual (`존댓말`/`반말`) social register decoding, and auto-translation, alongside `gemini-3.8-live` for real-time duplex voice roleplay.
4. **Dual-Mode Access & Cloud Synchronization:** Learners can study immediately in local **Guest Mode** (`guest_local`) without signing in or authenticate via **Google Sign-In (Jetpack Credential Manager + Firebase Authentication)** to synchronize profiles, flashcards, mistakes, missions, quiz results, and custom phrases with a named **Cloud Firestore** database via an offline `pending_sync_queue`.
5. **Role-Based Admin Console:** A responsive, built-in **Admin Dashboard** (`AdminDashboardScreen`) guarded by Firestore security rules (`/admins/{uid}` and server-verified email claim bootstrap) enabling authorized administrators to monitor platform metrics, search/filter/sort learners, inspect individual subcollection progress, edit learner profiles, toggle `ACTIVE`/`DEACTIVATED` account status, and grant/revoke administrator roles.

---

## 2. Problem Statement

International students and newcomers arriving in South Korea—particularly learners whose primary languages are **English** or **Bengali**—face significant linguistic and practical barriers that conventional language tools fail to resolve adequately:

1. **Lack of Bengali–Korean Survival Resources:** Most Korean learning platforms offer English-only explanations, creating extra cognitive overhead for Bengali-speaking students who need native-language clarity alongside Hangul and Romanization.
2. **Disconnect Between Textbook Grammar and Real-World Survival Situations:** Standard apps rarely teach situational scripts (such as buying a T-money card at GS25, navigating Seoul Metro transfers, registering at Immigration, or ordering food) alongside Korean social register distinctions (**Campus Formal `존댓말`** vs. **Casual Friends `반말`**).
3. **Connectivity Interruptions During Commutes:** Learners frequently study in subways, basements, or areas without mobile data; cloud-only apps become unusable offline or silently lose study progress.
4. **Generic Review Loops:** Standard quizzes test vocabulary uniformly rather than tracking personal weak spots (honorifics, grammatical particles, survival vocabulary, numbers/money) for targeted remediation.
5. **Lack of Administrative Visibility in Institutional Deployments:** Educational coordinators and platform maintainers require secure, role-gated tools to inspect learner engagement, verify active vs. inactive users, and moderate or deactivate restricted accounts without exposing raw database consoles or hardcoding admin secrets in client code.

---

## 3. Project Objectives

1. **Build an Offline-First Trilingual Mobile Platform:** Provide immediate offline access to 320 curated Korean–Romanization–English–Bengali phrases, 5 situational missions, SRS flashcards, and quizzes backed by Room SQLite and DataStore.
2. **Support Frictionless Guest Onboarding and Seamless Cloud Upgrade:** Allow learners to start using all core features immediately in Guest Mode (`guest_local`) and upgrade at any time to an authenticated Google account backed by Cloud Firestore.
3. **Deliver Context-Aware AI & Voice Practice Without Client-Side API Key Exposure:** Integrate structured Gemini text tutoring, speech evaluation, social register decoding, and real-time Gemini Live voice conversation via Firebase AI Logic and Firebase App Check (eliminating hardcoded `GEMINI_API_KEY` secrets).
4. **Adapt Study Sessions to Individual Weaknesses:** Automatically log wrong mission and quiz answers into a Mistake DNA tracker, compute a weighted `dnaScore`, and prioritize unresolved mistakes in targeted drills.
5. **Enforce Zero-Trust Role-Based Access Control (RBAC):** Protect all user data and administrative operations using server-side Firebase Security Rules verified against the Firebase Firestore Emulator, ensuring regular learners only access their own records while verified admins manage platform-wide accounts through a dedicated responsive Admin Console.

---

## 4. Functional Requirements

### 4.1 Authentication, Onboarding & Account Lifecycle
* **FR-01 (Google One-Tap & Interactive Sign-In):** The system shall authenticate users using Android Jetpack `CredentialManager` (`GetGoogleIdOption` for auto-sign-in and `GetSignInWithGoogleOption` for explicit registration/login) and exchange Google ID tokens with Firebase Authentication (`GoogleAuthProvider`).
* **FR-02 (Guest Mode Access & Upgrade):** Users shall be able to bypass authentication ("Continue as Guest") using a local `guest_local` profile persisted in DataStore (`GUEST_MODE_ACTIVE`) and later upgrade to a Google-authenticated cloud account from Profile Settings.
* **FR-03 (Account Deactivation Enforcement):** If a signed-in non-admin user's Firestore `accountStatus` is `DEACTIVATED`, the UI (`HangulMateApp`) shall block normal app access via `AccountDeactivatedScreen`, and Firestore rules shall deny self-updates or self-reactivation.
* **FR-04 (Optional Biometric Quick-Lock):** Users shall be able to enable or disable Android `BiometricPrompt` lock (`BIOMETRIC_WEAK` on Android 10+) to gate entry into the authenticated/guest shell.

### 4.2 Learning Curriculum, SRS & Adaptive Assessment
* **FR-05 (Trilingual Survival Dictionary & Custom Entries):** Users shall browse, filter (All / Words / Sentences + 8 categories), and search 320 built-in phrases by Hangul, casual Hangul, Romanization, English, or Bengali, and suggest custom phrases (with optional Gemini auto-translation).
* **FR-06 (Interactive Korea Survival Missions):** Users shall complete 5 multi-step scenario missions via multiple-choice cultural responses or spoken Korean voice evaluation, earning XP upon completion.
* **FR-07 (SM-2 Spaced Repetition Flashcards):** Users shall rate due/unmastered flashcards as `HARD`, `GOOD`, or `EASY`, triggering `SrsAndDnaEngine.computeNextSrs` to recalculate `repetitions`, `intervalDays`, `easeFactor`, `nextReviewEpochMs`, and `mastered` status.
* **FR-08 (Mistake DNA & Gamified Quiz Arena):** Wrong answers in quizzes or missions shall be recorded/incremented in `mistakes` (`HONORIFICS`, `PARTICLES`, `SURVIVAL`, `NUMBERS`), lowering `dnaScore`. Users can launch a 10-question **Daily Quiz Arena** or a 5-question **Mistake DNA Drill** that prioritizes unresolved mistakes and resolves items upon correct answers.
* **FR-09 (KST Streak & XP Goal Tracking):** Study actions shall award XP and update consecutive daily streaks anchored to the `Asia/Seoul` (KST) calendar date via `SrsAndDnaEngine.calculateUpdatedStreak`.

### 4.3 AI Tutoring, Live Voice & Hardware Accessibility
* **FR-10 (Bilingual AI Roleplay Chat):** Learners online shall converse with `gemini-3.8-flash` across selectable scenarios, receiving structured JSON replies containing `koreanReply`, `romanization`, `englishSubtitle`, `bengaliSubtitle`, `grammarTip`, and 3 `quickReplies`. Offline messages shall be buffered locally with `bufferedOffline = true`.
* **FR-11 (Live Bidirectional Voice Tutor):** Learners granting `RECORD_AUDIO` permission shall engage in real-time voice roleplay with `gemini-3.8-live` using 4 selectable voices (`Aoede`, `Kore`, `Puck`, `Fenrir`) with live user/model transcription streams.
* **FR-12 (Social Etiquette Tone Decoder):** Users shall toggle between Campus Formal (`존댓말`) and Casual Friends (`반말`) registers across built-in phrases or decode custom English/Bengali/Korean input via Gemini.
* **FR-13 (Korean TTS & Silent Mode Visual Subtitle Fallback):** The app shall pronounce Korean phrases via Android `TextToSpeech` (`Locale.KOREAN`, speech rate `0.92f`). When the device ringer is silent/vibrate, media volume is `0`, or Silent Subtitle Override is enabled, `AudioHelper` shall suppress audio and display `SilentSubtitleBanner`.
* **FR-14 (24-Hour Streak Notifications):** Users may toggle daily streak reminders scheduled via `AlarmManager.setInexactRepeating` (`StreakReminderScheduler` & `StreakReminderReceiver`) and preview notifications immediately (handling runtime `POST_NOTIFICATIONS` permission on Android 13+).

### 4.4 Offline Sync & Role-Based Admin Dashboard
* **FR-15 (Offline Queue & Cloud Sync):** Changes made offline by a signed-in user shall persist locally in Room/DataStore and enqueue `PendingSyncEntity` tasks (`PROFILE`, `FLASHCARD`, `MISTAKE`, `MISSION`, `SUGGESTED`) that flush automatically when connectivity returns or on manual sync.
* **FR-16 (Authorized Admin Verification):** `AdminRepository.verifyAdminAccess` shall verify admin authorization via `/admins/{uid}` or the server-verified bootstrap email claim (`email_verified == true && email == 'latifulakhter@gmail.com'`).
* **FR-17 (Admin Dashboard Analytics & User Inspection):** Authorized admins shall view live KPI metrics (total users, active vs. deactivated accounts, 7-day/24-hour registrations, recent 7d activity vs. inactive users, admin count, total XP), search by name/email/UID, filter (`ALL`, `ACTIVE`, `INACTIVE`, `NEW_7D`, `ADMINS`), sort (`Newest`, `Last Login`, `Top XP`, `Name A–Z`), and inspect each user's subcollections (`flashcard_progress`, `mistakes`, `missions`, `quiz_results`, `suggested_phrases`).
* **FR-18 (Admin Account Governance):** Authorized admins shall update a target user's `displayName`, `nativeLanguage`, `dailyGoalXp`, `xpPoints`, and `dnaScore`, toggle `ACTIVE`/`DEACTIVATED` status, and promote/revoke `ADMIN` role—with client-side and server-side self-protection preventing admins from deactivating or demoting themselves.

---

## 5. Non-Functional Requirements

| Category | Requirement Specification (Verified in Implementation) |
| :--- | :--- |
| **Platform Compatibility** | Android `minSdk = 24` (Android 7.0), `compileSdk = 36` (`minorApiLevel = 1`), `targetSdk = 36`, Java 11 bytecode target (`app/build.gradle.kts`). |
| **Offline Availability** | Core curriculum (320 phrases, 5 missions), SRS flashcards, Mistake DNA, Quiz Arena, and Korean TTS operate without network connectivity via Room SQLite (`hangulmate_offline.db`) and DataStore (`hangulmate_prefs`). |
| **Security & Zero-Trust Access** | Default-deny Cloud Firestore rules (`match /{document=**} { allow read, write: if false; }`); strict ownership validation, immutable `registrationDate`/`createdAt`, privilege-escalation prevention, App Check enforcement (`DebugAppCheckProviderFactory` in debug, `RecaptchaAppCheckProviderFactory` in release), and zero hardcoded API keys or service account credentials in client code. |
| **Responsiveness & Adaptive UI** | Adaptive layout breakpoints in `HangulMateApp` (`NavigationBar` for `< 700.dp`, `NavigationRail` + `widthIn(max = 760.dp)` for `>= 700.dp`) and `AdminDashboardScreen` (single-column + `ModalBottomSheet` `< 720.dp`, two-pane master-detail split `>= 720.dp`); edge-to-edge `WindowInsets.safeDrawing` handling. |
| **Usability & Multilingual Typography** | Pure-white daylight Material 3 palette (`#FFFFFF` / `#F8FAFC`) with high-contrast ink (`#0F172A`), minimum `48.dp` touch targets (`minimumInteractiveComponentSize()`), and locally bundled `inter.ttf`, `noto_sans_kr.ttf`, and `noto_sans_bengali.ttf` fonts (avoiding runtime font-download failures). |
| **Reliability & Network Timeouts** | Coroutine `withTimeout` guards on Gemini Flash calls (`35s`–`45s`) and Live Voice connection (`30s`); Room schema `MIGRATION_1_2` preserving local phrase cache; automatic local cache cleanup on sign-out (`clearLocalBeforeSignOut`) to prevent cross-account data leakage. |
| **Maintainability** | Modularized MVVM + Repository architecture with type-safe Kotlin enums, sealed UI states, centralized `Theme.kt`/`Color.kt`, Compose `testTag` identifiers on primary interactive controls, and unused Gradle dependencies commented out to minimize APK footprint. |

---

## 6. Complete System Architecture Diagram

```mermaid
flowchart TB
    subgraph Presentation["Presentation Layer (Jetpack Compose & Material 3)"]
        MA["MainActivity\n(AppCheck + Edge-to-Edge)"]
        HMA["HangulMateApp\n(Auth/Guest Router + Adaptive Rail/Bar)"]
        AUTH["AuthScreen\n(Google Sign-In / Guest CTA)"]
        TABS["Learner Tabs\nHomeDashboard | Missions | StudyHub\nDictionary | SocialAndTutor | LiveVoicePanel"]
        ADMIN_UI["AdminDashboardScreen\n(KPI Grid + Master-Detail / Sheet Inspector)"]
        LOCK["AccountDeactivatedScreen &\nBiometricLockOverlay"]
    end

    subgraph ViewModelLayer["State & ViewModel Layer (Unidirectional Data Flow)"]
        MVM["MainViewModel\n(StateFlows, Quiz/Tutor/Sync Actions)"]
        AVM["AdminViewModel\n(RBAC Gate, Metrics, Search/Filter/Sort)"]
    end

    subgraph DomainLayer["Domain & System Helpers"]
        ENG["SrsAndDnaEngine\n(SM-2 SRS, KST Streak, DNA Score, Quiz Gen)"]
        DOM["DomainModels\n(SurvivalPhrase, UserProfileData, etc.)"]
        HW["Android Hardware & System\nAudioHelper (TTS/STT/AudioManager)\nBiometricHelper | StreakReminderScheduler"]
    end

    subgraph DataLayer["Data & Synchronization Layer"]
        REPO["HangulMateRepository\n(ConnectivityMonitor + Offline Queue Flush)"]
        SEED["CurriculumSeed + Banks 1 & 2\n(320 Phrases, 5 Missions, 3 Tips)"]
        AI_TEXT["GeminiTutorRepository\n(Structured JSON Flash Model)"]
        AI_LIVE["GeminiLiveVoiceManager\n(Duplex Live Audio Session)"]
    end

    subgraph LocalStorage["On-Device Persistence"]
        ROOM["Room SQLite: hangulmate_offline.db (v2)\n5 Tables + HangulMateDao"]
        DS["Preferences DataStore\nhangulmate_prefs"]
    end

    subgraph CloudServices["Google & Firebase Cloud Services"]
        CRED["Jetpack Credential Manager\n& Google Play Services Identity"]
        FBAUTH["Firebase Authentication\n(GoogleAuthProvider)"]
        APPCHECK["Firebase App Check\n(Debug / reCAPTCHA)"]
        FS["Cloud Firestore (Named DB)\nadmins/{uid} & users/{uid} + 5 subcollections"]
        GEMINI["Firebase AI Logic\ngemini-3.8-flash & gemini-3.8-live"]
    end

    MA --> HMA
    HMA --> AUTH
    HMA --> TABS
    HMA --> ADMIN_UI
    HMA --> LOCK

    AUTH --> CRED
    TABS --> MVM
    ADMIN_UI --> AVM

    MVM --> ENG
    MVM --> HW
    MVM --> REPO
    MVM --> AI_TEXT
    MVM --> AI_LIVE
    MVM -->|"Admin role check"| ADMIN_REPO["AdminRepository"]
    AVM --> ADMIN_REPO

    REPO --> SEED
    REPO --> ROOM
    REPO --> DS
    REPO -->|"FirestoreSyncRepository"| FS

    ADMIN_REPO --> FS
    CRED --> FBAUTH
    FBAUTH --> FS
    APPCHECK --> GEMINI
    AI_TEXT --> GEMINI
    AI_LIVE --> GEMINI
```

### Architecture Explanation
HangulMate follows a **layered MVVM + Offline-First Repository architecture**:
1. **Presentation Layer:** `MainActivity` initializes Firebase App Check and edge-to-edge system bars before hosting `HangulMateApp`. `HangulMateApp` observes Firebase Authentication state and DataStore `guest_mode_active` to route between `AuthScreen`, `AccountDeactivatedScreen`, `AdminDashboardScreen`, or the 5-tab learner shell.
2. **ViewModel Layer:** `MainViewModel` and `AdminViewModel` are constructed manually via `ViewModelProvider.Factory` (Constructor Injection without Hilt). They expose immutable `StateFlow` streams collected lifecycle-safely via `collectAsStateWithLifecycle()`.
3. **Domain & Device Hardware Layer:** Pure Kotlin domain rules (`SrsAndDnaEngine`) calculate SRS intervals, KST streaks, DNA health scores, and quizzes deterministically. Platform helpers (`AudioHelper`, `BiometricHelper`, `StreakReminderScheduler`) encapsulate Android framework APIs cleanly away from Composables.
4. **Data & AI Layer:** `HangulMateRepository` arbitrates between local Room/DataStore storage and `FirestoreSyncRepository`, monitoring network state via `ConnectivityManager.NetworkCallback` to flush `pending_sync_queue` entries whenever internet access returns. Generative AI calls flow through Firebase AI Logic (`Firebase.ai`) attested by Firebase App Check.

---

## 7. UML Use Case Diagram

```mermaid
flowchart LR
    Guest(["Guest Learner\n(Local Only)"])
    Student(["Authenticated Student\n(Registered Learner)"])
    Admin(["Administrator\n(RBAC Verified)"])
    GoogleAuth(["Google Identity /\nFirebase Auth"])
    GeminiSys(["Firebase AI Logic\n(Gemini Flash & Live)"])

    Guest -.->|"<<extends / upgrades to>>"| Student

    subgraph System["<<System>> HangulMate Android Application"]
        UC1(("UC-01: Browse & Search\n320 Trilingual Phrases"))
        UC2(("UC-02: Practice SRS Flashcards\n& Mistake DNA Quizzes"))
        UC3(("UC-03: Complete 5 Survival\nMissions & Voice Drills"))
        UC4(("UC-04: Listen TTS /\nSilent Visual Subtitles"))
        UC5(("UC-05: Suggest Custom\nDictionary Phrase"))
        UC6(("UC-06: AI Tutor Chat,\nSocial Decode & Live Voice"))
        UC7(("UC-07: Sign In / Register\nwith Google Credential"))
        UC8(("UC-08: Sync Progress &\nOffline Queue to Firestore"))
        UC9(("UC-09: Manage Settings,\nBiometric Lock & Reminders"))
        UC10(("UC-10: Verify Admin Role\nin Cloud Firestore"))
        UC11(("UC-11: View Platform KPIs\n& Search/Filter Users"))
        UC12(("UC-12: Inspect User Progress\n& Quiz/Mission History"))
        UC13(("UC-13: Edit Profile, Toggle Status\n& Grant/Revoke Admin Role"))
    end

    Guest --> UC1
    Guest --> UC2
    Guest --> UC3
    Guest --> UC4
    Guest --> UC5
    Guest --> UC6
    Guest --> UC7
    Guest --> UC9

    Student --> UC1
    Student --> UC2
    Student --> UC3
    Student --> UC4
    Student --> UC5
    Student --> UC6
    Student --> UC8
    Student --> UC9

    Admin --> UC10
    Admin --> UC11
    Admin --> UC12
    Admin --> UC13

    UC7 --> GoogleAuth
    UC8 -.->|"<<include>>"| UC7
    UC6 --> GeminiSys
    UC5 -.->|"<<extend>>\nAI Auto-Translate"| GeminiSys
    UC3 -.->|"<<extend>>\nAI Speech Eval"| GeminiSys
    UC11 -.->|"<<include>>"| UC10
    UC12 -.->|"<<include>>"| UC10
    UC13 -.->|"<<include>>"| UC10
```

### Use Case Diagram Explanation
* **Primary & Secondary Actors:**
  * **Guest Learner:** Operates locally without signing in (`guest_local`), gaining full access to built-in phrases, missions, SRS flashcards, quizzes, settings, and online Gemini features, and can upgrade at any time via `UC-07`.
  * **Authenticated Student:** Uses all learning capabilities plus permanent Cloud Firestore synchronization (`UC-08`), which `<<include>>`s Google/Firebase Authentication (`UC-07`).
  * **Administrator:** Uses an authenticated account to perform platform management (`UC-11`–`UC-13`), each of which strictly `<<include>>`s server-verified Admin Role Authorization (`UC-10`) against `/admins/{uid}` or the verified bootstrap email claim.
  * **External Systems:** `Google Identity / Firebase Auth` fulfills OIDC/Credential authentication; `Firebase AI Logic` serves AI Tutor/Live Voice (`UC-06`) and optionally `<<extend>>`s Dictionary phrase creation (`UC-05`) and Mission voice evaluation (`UC-03`).

---

## 8. User Flow and Application Workflow Diagram

```mermaid
flowchart TD
    Start([App Launch: MainActivity]) --> AppCheck[Initialize Firebase App Check\n& Enable Edge-to-Edge]
    AppCheck --> CheckAuth{Firebase Auth User\nOR Guest Mode Active?}

    CheckAuth -- "No (Neither Signed In nor Guest)" --> AuthScreen[AuthScreen\nAttempt Auto Sign-In / Google Button / Guest CTA]
    AuthScreen -- "Tap Continue as Guest" --> SetGuest[Set GUEST_MODE_ACTIVE = true\nuserId = guest_local]
    AuthScreen -- "Google Sign-In Success" --> ClearGuest[Set GUEST_MODE_ACTIVE = false\nLoad Firebase UID]

    SetGuest --> BioCheck
    ClearGuest --> BioCheck
    CheckAuth -- "Yes" --> BioCheck

    BioCheck{Biometric Enabled\n& Device Supported?}
    BioCheck -- "Yes" --> BioOverlay[Show BiometricLockOverlay\nFingerprint / Face Prompt]
    BioOverlay -- "Success" --> AccountGate
    BioCheck -- "No" --> AccountGate

    AccountGate{Signed-In Non-Admin AND\naccountStatus == DEACTIVATED?}
    AccountGate -- "Yes" --> DeactivatedUI[AccountDeactivatedScreen\nOnly Sign Out Permitted]
    DeactivatedUI -- "Sign Out" --> AuthScreen

    AccountGate -- "No" --> Bootstrap[MainViewModel Init:\nSeed 320 Phrases + Ensure Profile\nPull Cloud Cache + Flush Sync Queue]
    Bootstrap --> Shell[Learner 5-Tab Shell\nHome | Missions | Study | Dict | AI & Social]

    Shell -->|"Settings Sheet / Top Card\n(If isAdmin == true)"| AdminCheck[AdminDashboardScreen\nAdminViewModel checks verifyAdminAccess]
    AdminCheck -- "Unauthorized" --> UnauthorizedCard[Unauthorized Gate\nReturn to Learner App]
    AdminCheck -- "Authorized" --> AdminConsole[Admin Console\nKPIs, Search/Filter/Sort, User Inspector,\nEdit Profile, Toggle ACTIVE/DEACTIVATED, Role Toggle]
    AdminConsole -- "Back / Close" --> Shell
    AdminConsole -- "Sign Out" --> ClearLocal[Clear Local Room User Data\n& Credential State] --> AuthScreen

    Shell -- "In Guest Mode -> Upgrade / Sign In" --> AuthScreen
```

### User Flow & Application Workflow Explanation
The application lifecycle starts deterministically in `MainActivity.onCreate()` by initializing Firebase App Check before Compose renders `HangulMateApp`.
1. **Entry & Dual Onboarding:** Unauthenticated users land on `AuthScreen`, where `attemptAutoSignIn` checks for previously authorized Google credentials. Users may either sign in with Google or select **Continue as Guest** to explore the full 320-phrase curriculum immediately.
2. **Security Gates:** Inside `AuthenticatedHangulMateShell`, if `biometricEnabled` is active and hardware supports `BIOMETRIC_WEAK`, `BiometricLockOverlay` requires biometric confirmation. Separately, if a signed-in non-admin user's Cloud Firestore status is `DEACTIVATED`, `AccountDeactivatedScreen` prevents access to learning tabs and restricts actions to Sign Out.
3. **Learner Workflow & Admin Branch:** Active learners navigate across the 5 core tabs (`Home`, `Missions`, `Study`, `Dict`, `AI & Social`). Users whose verified Firebase Auth UID resolves as `ADMIN` receive an **Admin Console** entry card on Home and in `ProfileSettingsSheet`, transitioning into `AdminDashboardScreen`. Signing out invokes `clearLocalBeforeSignOut()` to wipe user-specific Room tables (`flashcard_progress`, `mistakes`, `mission_progress`, `pending_sync_queue`) and resets credential state to keep local storage isolated between accounts.

---

## 9. Entity Relationship (ER) Diagram

HangulMate persists data across **two storage engines**:
1. **Local Room SQLite (`hangulmate_offline.db`) + Preferences DataStore (`hangulmate_prefs`)** for offline-first execution and Guest Mode.
2. **Cloud Firestore (Named Database)** for permanent multi-device cloud storage and Admin RBAC governance.

```mermaid
erDiagram
    %% Local Room SQLite Entities (hangulmate_offline.db v2)
    CACHED_PHRASES {
        string id PK
        string hangul
        string casualHangul
        string romanization
        string english
        string bengali
        string category
        string mistakeCategory
        string etiquetteNote
        boolean isCustom
        boolean isSentence
    }

    FLASHCARD_PROGRESS_LOCAL {
        string phraseId PK
        int repetitions
        int intervalDays
        double easeFactor
        string lastRating
        long nextReviewEpochMs
        boolean mastered
        long updatedAtEpochMs
    }

    MISTAKES_LOCAL {
        string phraseId PK
        string hangul
        string english
        string bengali
        string category
        int errorCount
        boolean resolved
        long updatedAtEpochMs
    }

    MISSION_PROGRESS_LOCAL {
        string missionId PK
        int completedSteps
        int totalSteps
        boolean completed
        int xpEarned
        long updatedAtEpochMs
    }

    PENDING_SYNC_QUEUE {
        long queueId PK
        string entityType
        string entityId
        long createdAtEpochMs
    }

    %% Cloud Firestore Collections & Subcollections
    FS_ADMINS {
        string adminId PK
        string userId
        string email
        string displayName
        string role
        string grantedBy
        timestamp createdAt
        timestamp updatedAt
    }

    FS_USERS {
        string userId PK
        string email
        string displayName
        string role
        string accountStatus
        string nativeLanguage
        long xpPoints
        long dailyStreak
        long dailyGoalXp
        string lastStudyDayKst
        long dnaScore
        boolean biometricEnabled
        boolean reminderEnabled
        long completedMissionsCount
        long masteredFlashcardsCount
        long quizzesCompletedCount
        timestamp registrationDate
        timestamp lastLoginAt
        timestamp lastActivityAt
        timestamp createdAt
        timestamp updatedAt
    }

    FS_FLASHCARD_PROGRESS {
        string phraseId PK
        string userId FK
        long repetitions
        long intervalDays
        double easeFactor
        string lastRating
        long nextReviewEpochMs
        boolean mastered
        timestamp createdAt
        timestamp updatedAt
    }

    FS_MISTAKES {
        string mistakeId PK
        string userId FK
        string phraseId
        string hangul
        string english
        string bengali
        string category
        long errorCount
        boolean resolved
        timestamp createdAt
        timestamp updatedAt
    }

    FS_MISSIONS {
        string missionId PK
        string userId FK
        long completedSteps
        long totalSteps
        boolean completed
        long xpEarned
        timestamp createdAt
        timestamp updatedAt
    }

    FS_QUIZ_RESULTS {
        string resultId PK
        string userId FK
        string quizType
        long scorePercent
        long correctCount
        long totalQuestions
        long xpEarned
        timestamp createdAt
    }

    FS_SUGGESTED_PHRASES {
        string phraseId PK
        string userId FK
        string hangul
        string romanization
        string english
        string bengali
        string category
        timestamp createdAt
    }

    CACHED_PHRASES ||--o| FLASHCARD_PROGRESS_LOCAL : "tracked by phraseId"
    CACHED_PHRASES ||--o| MISTAKES_LOCAL : "logged by phraseId"

    FS_ADMINS |o--|| FS_USERS : "authorizes admin UID"
    FS_USERS ||--o{ FS_FLASHCARD_PROGRESS : "subcollection flashcard_progress"
    FS_USERS ||--o{ FS_MISTAKES : "subcollection mistakes"
    FS_USERS ||--o{ FS_MISSIONS : "subcollection missions"
    FS_USERS ||--o{ FS_QUIZ_RESULTS : "subcollection quiz_results (immutable)"
    FS_USERS ||--o{ FS_SUGGESTED_PHRASES : "subcollection suggested_phrases (immutable)"
```

### ER Diagram Explanation
* **Local SQLite (`Room`):** `cached_phrases` stores the 320 seeded phrases plus user-added custom phrases (`isCustom = true`), keyed by `id`. `flashcard_progress` and `mistakes` reference `phraseId` without strict SQLite `FOREIGN KEY` constraints so cloud-pulled progress or custom additions never fail insertion order. `pending_sync_queue` acts as an append-ordered outbox (`queueId` auto-generated) storing `(entityType, entityId)` pointers for deferred upload.
* **Cloud Firestore (`firebase-blueprint.json` & `FirestoreModels.kt`):**
  * Top-level **`admins/{adminId}`** stores authorized administrator registries (`role == 'ADMIN'`, `grantedBy`).
  * Top-level **`users/{userId}`** stores each authenticated learner's profile, `role` (`USER` | `ADMIN`), `accountStatus` (`ACTIVE` | `DEACTIVATED`), XP/streak/DNA counters, and immutable `registrationDate` / `createdAt` server timestamps.
  * Five nested subcollections under `users/{userId}/` partition per-user records cleanly for zero-trust security rules: `flashcard_progress`, `mistakes`, `missions`, immutable `quiz_results`, and immutable `suggested_phrases`.
* **Preferences DataStore (`hangulmate_prefs`):** Key-value store holding `display_name`, `native_language`, `xp_points`, `daily_streak`, `daily_goal_xp`, `last_study_day_kst`, `dna_score`, `biometric_enabled`, `reminder_enabled`, `silent_subtitle_mode`, and `guest_mode_active`.

---

## 10. UML Class Diagram

```mermaid
classDiagram
    class MainViewModel {
        -String currentUserId
        -HangulMateRepository repository
        -GeminiTutorRepository geminiRepo
        -AdminRepository adminRepository
        +AudioHelper audioHelper
        +StateFlow~UserProfileData~ profile
        +StateFlow~SyncStatus~ syncStatus
        +StateFlow~List~SurvivalPhrase~~ filteredPhrases
        +StateFlow~List~FlashcardItem~~ flashcards
        +StateFlow~List~MistakeItem~~ mistakes
        +StateFlow~QuizSessionState?~ quizSession
        +StateFlow~List~AiChatMessage~~ tutorMessages
        +StateFlow~Boolean~ isAdmin
        +rateFlashcard(phraseId: String, rating: SrsRating)
        +recordMissionStep(mission: SurvivalMission, stepIndex: Int)
        +startDailyQuizArena()
        +startMistakeDnaReviewQuiz()
        +sendTutorMessage(messageText: String)
        +decodeCustomSocialPhrase(rawInput: String)
        +evaluateMissionVoice(spokenKorean: String, expectedKorean: String)
        +suggestCustomWord(hangul: String, romanization: String, english: String, bengali: String, category: String)
        +forceManualSync()
        +clearLocalBeforeSignOut()
    }

    class AdminViewModel {
        -String currentAdminUid
        -AdminRepository adminRepository
        +StateFlow~AdminDashboardUiState~ uiState
        +StateFlow~AdminDashboardMetrics~ metrics
        +StateFlow~List~UserProfileData~~ filteredUsers
        +StateFlow~AdminUserDetailState~ userDetailState
        +refresh()
        +selectUser(userId: String)
        +updateSearchQuery(query: String)
        +selectFilter(filter: AdminUserFilter)
        +cycleSortOrder()
        +updateUserAccount(targetUserId: String, displayName: String, nativeLanguage: NativeLanguage, dailyGoalXp: Int, xpPoints: Int, dnaScore: Int)
        +toggleUserAccountStatus(user: UserProfileData)
        +toggleUserRole(user: UserProfileData)
    }

    class HangulMateRepository {
        -HangulMateDao dao
        -PreferencesManager prefs
        -FirestoreSyncRepository remote
        +StateFlow~Boolean~ isOnline
        +Flow~SyncStatus~ syncStatusFlow
        +bootstrapUserSession(userId: String, displayName: String)
        +observeProfile(userId: String) Flow~UserProfileData~
        +rateFlashcard(userId: String, phraseId: String, rating: SrsRating)
        +recordWrongAttempt(userId: String, phrase: SurvivalPhrase)
        +recordQuizCompletion(userId: String, quizType: String, correctCount: Int, totalQuestions: Int, wrongPhraseIds: List~String~)
        +saveSuggestedPhrase(userId: String, phrase: SurvivalPhrase)
        +flushPendingSyncQueue(userId: String)
        +clearUserLocalCache()
    }

    class FirestoreSyncRepository {
        -FirebaseFirestore db
        -FirebaseAuth auth
        +observeUserProfile(userId: String) Flow~UserProfileData?~
        +ensureUserProfileExists(userId: String, displayName: String, initialDayKst: String) Result~Unit~
        +upsertUserProfile(profile: UserProfileData) Result~Unit~
        +upsertFlashcardProgress(userId: String, state: FlashcardProgressState) Result~Unit~
        +upsertMistake(userId: String, mistake: MistakeItem) Result~Unit~
        +upsertMissionProgress(userId: String, state: MissionProgressState) Result~Unit~
        +saveQuizResult(...) Result~Unit~
        +saveSuggestedPhrase(userId: String, phrase: SurvivalPhrase) Result~Unit~
    }

    class AdminRepository {
        -FirebaseFirestore db
        -FirebaseAuth auth
        +verifyAdminAccess(uid: String) Boolean
        +observeAllUsers() Flow~List~UserProfileData~~
        +fetchUserDetailBundle(targetUserId: String) AdminUserDetailBundle
        +updateUserAccount(...) Result~Unit~
        +setUserAccountStatus(targetUserId: String, status: AccountStatus) Result~Unit~
        +setUserRole(targetUserId: String, targetUserEmail: String, targetDisplayName: String, newRole: UserRole) Result~Unit~
    }

    class GeminiTutorRepository {
        -GenerativeModel tutorModel
        -GenerativeModel decoderModel
        -GenerativeModel evalModel
        -GenerativeModel translateModel
        +sendTutorMessage(userMessage: String, scenarioContext: String, history: List~AiChatMessage~) Result~AiChatMessage~
        +decodeSocialPhrase(rawInput: String) Result~AiDecodedResult~
        +evaluateMissionSpeech(spokenText: String, expectedHangul: String) Result~SpeechEvalResult~
        +translateSuggestedWord(wordOrPhrase: String) Result~SurvivalPhrase~
    }

    class GeminiLiveVoiceManager {
        -CoroutineScope scope
        -LiveSession? activeSession
        +StateFlow~LiveVoiceUiState~ uiState
        +StateFlow~LiveVoiceOption~ selectedVoice
        +StateFlow~List~LiveTranscriptItem~~ transcripts
        +selectVoice(option: LiveVoiceOption)
        +startLiveConversation(scenario: String, nativeLanguage: NativeLanguage)
        +stopLiveConversation()
        +sendQuickPrompt(promptText: String)
    }

    class SrsAndDnaEngine {
        <<object>>
        +todayKstString(nowMs: Long) String
        +calculateUpdatedStreak(currentStreak: Int, lastStudyDayKst: String, nowMs: Long) Pair~Int, String~
        +computeNextSrs(current: FlashcardProgressState, rating: SrsRating, nowMs: Long) FlashcardProgressState
        +calculateDnaScore(mistakes: List~MistakeItem~) Int
        +categoryBreakdown(mistakes: List~MistakeItem~) Map~MistakeCategory, Int~
        +generateQuizQuestions(phrases: List~SurvivalPhrase~, mistakes: List~MistakeItem~, nativeLanguage: NativeLanguage, questionCount: Int, prioritizeMistakes: Boolean) List~QuizQuestion~
    }

    class AudioHelper {
        -TextToSpeech? tts
        -SpeechRecognizer? speechRecognizer
        +StateFlow~Boolean~ isListening
        +StateFlow~Boolean~ isDeviceSilent
        +StateFlow~String?~ lastVisualSubtitle
        +speakKorean(koreanText: String, subtitleFallback: String, forceVisualFallback: Boolean)
        +startKoreanListening(onResult, onError)
        +stopListening()
        +shutdown()
    }

    class UserProfileData {
        +String userId
        +String email
        +String displayName
        +UserRole role
        +AccountStatus accountStatus
        +NativeLanguage nativeLanguage
        +int xpPoints
        +int dailyStreak
        +int dnaScore
    }

    MainViewModel --> HangulMateRepository : uses
    MainViewModel --> GeminiTutorRepository : delegates AI tasks
    MainViewModel --> GeminiLiveVoiceManager : owns voice session
    MainViewModel --> AdminRepository : checks admin privilege
    MainViewModel --> AudioHelper : owns audio/TTS/STT
    MainViewModel ..> SrsAndDnaEngine : generates quizzes

    AdminViewModel --> AdminRepository : observes & mutates users
    HangulMateRepository --> FirestoreSyncRepository : cloud sync
    HangulMateRepository ..> SrsAndDnaEngine : computes SRS & DNA
    HangulMateRepository ..> UserProfileData : exposes
    AdminRepository ..> UserProfileData : manages
```

### UML Class Diagram Explanation
* **Core Coordinators:** `MainViewModel` coordinates all learner workflows (curriculum browsing, SRS rating, mission progression, quizzes, AI tutor, live voice, and hardware TTS/STT). `AdminViewModel` separates administrative state (`AdminDashboardUiState`, `AdminDashboardMetrics`, `AdminUserDetailState`) cleanly from learner state.
* **Domain Purity:** `SrsAndDnaEngine` is implemented as a stateless Kotlin `object` containing pure business functions, enabling fast JVM unit testing without Android framework dependencies.
* **Dependency Separation:** `HangulMateRepository` depends on `HangulMateDao`, `PreferencesManager`, and `FirestoreSyncRepository`, whereas `AdminRepository` communicates exclusively with the named Cloud Firestore instance to enforce server-checked RBAC operations.

---

## 11. UML Sequence Diagram for Google Authentication

```mermaid
sequenceDiagram
    actor User
    participant UI as AuthScreen / GoogleSignInButton
    participant Helper as CredentialAuthHelper
    participant CM as Jetpack CredentialManager
    participant Google as Google Play Identity
    participant Auth as FirebaseAuth
    participant App as HangulMateApp
    participant Repo as HangulMateRepository
    participant FSRepo as FirestoreSyncRepository
    participant AdminRepo as AdminRepository
    participant DB as Cloud Firestore (Named DB)

    User->>UI: Taps "Sign in / Register with Google"
    UI->>Helper: onGoogleSignInClicked(context, credentialManager, ...)
    Helper->>CM: getCredential(activity, GetSignInWithGoogleOption(default_web_client_id))
    CM->>Google: Request Google ID Credential
    Google-->>CM: Return CustomCredential (TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
    CM-->>Helper: Return GoogleIdTokenCredential(idToken)
    Helper->>Auth: signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
    Auth-->>Helper: AuthResult (FirebaseUser uid, email, emailVerified)
    Helper-->>UI: onAuthSuccess()

    Auth-->>App: AuthStateListener emits non-null FirebaseUser
    App->>Repo: setGuestMode(false) & create MainViewModel(uid)
    App->>Repo: bootstrapUserSession(uid, displayName)
    Repo->>FSRepo: ensureUserProfileExists(uid, displayName, todayKst)
    FSRepo->>DB: GET /users/{uid}

    alt First-Time Registration
        DB-->>FSRepo: Document does not exist
        FSRepo->>DB: SET /users/{uid} (role="USER", accountStatus="ACTIVE",\nregistrationDate=serverTimestamp, lastLoginAt=serverTimestamp)
        DB-->>FSRepo: Success (Security Rules validated)
    else Returning User
        DB-->>FSRepo: Document exists
        alt accountStatus != "DEACTIVATED"
            FSRepo->>DB: UPDATE /users/{uid} (lastLoginAt, updatedAt, email)
        end
    end

    Repo->>FSRepo: pullCloudDataIntoLocalCache(uid) & flushPendingSyncQueue(uid)
    FSRepo->>DB: Fetch flashcard_progress, mistakes, missions
    DB-->>FSRepo: Cloud snapshots -> Room cache updated

    par Asynchronous Admin Privilege Check
        MainViewModel->>AdminRepo: verifyAdminAccess(uid)
        AdminRepo->>DB: GET /admins/{uid}
        alt Exists with role == "ADMIN"
            DB-->>AdminRepo: True -> Expose Admin Console button
        else Not in /admins & email_verified == true & bootstrap email matches
            AdminRepo->>DB: SET /admins/{uid} + UPDATE /users/{uid}.role="ADMIN"
            DB-->>AdminRepo: True (validated server-side by firestore.rules)
        else Standard Learner
            DB-->>AdminRepo: False (Admin UI remains hidden)
        end
    end
```

### Sequence Diagram Explanation
1. **OIDC Credential Exchange:** Rather than embedding legacy Google Sign-In Activity requests or hardcoded credentials, `CredentialAuthHelper` invokes Jetpack `CredentialManager` with `R.string.default_web_client_id` (`GetSignInWithGoogleOption` on button click; `GetGoogleIdOption` for silent auto-sign-in). The resulting Google ID token is exchanged with `Firebase.auth.signInWithCredential`.
2. **Auth State Reactivity:** `HangulMateApp` listens to `FirebaseAuth.AuthStateListener`, immediately switching out of `AuthScreen` and keying `AuthenticatedHangulMateShell` by the user's unique Firebase UID.
3. **Profile Initialization & Login Tracking:** `FirestoreSyncRepository.ensureUserProfileExists` creates the user's Firestore record on first registration (`registrationDate`, `role="USER"`, `accountStatus="ACTIVE"`) or updates `lastLoginAt` for active returning users—never overwriting `registrationDate`, `role`, or `accountStatus` due to strict `firestore.rules` enforcement.
4. **Role-Based Admin Detection:** `AdminRepository.verifyAdminAccess(uid)` checks `/admins/{uid}` (or bootstraps the verified project owner email verified by Firebase Auth token claims inside `firestore.rules`).

---

## 12. Database Architecture and Data Flow Diagram

```mermaid
flowchart LR
    subgraph ClientUI["UI & ViewModels"]
        LearnerAction["Learner Actions\n(Rate Card, Complete Mission,\nFinish Quiz, Suggest Word)"]
        AdminAction["Admin Actions\n(Inspect User, Edit Profile,\nDeactivate / Toggle Role)"]
    end

    subgraph LocalEngine["Local Cache & Outbox (Room + DataStore)"]
        PrefDS[("Preferences DataStore\n(hangulmate_prefs)\nXP, Streak, DNA, Language, Flags")]
        RoomDB[("Room SQLite\n(hangulmate_offline.db)\nphrases, flashcards, mistakes, missions")]
        Outbox[("Room Outbox Table\npending_sync_queue\n(entityType, entityId)")]
    end

    subgraph SyncCtrl["Repository & Network Controller"]
        Repo["HangulMateRepository\nConnectivityManager Callback"]
        AdminRepo["AdminRepository\n(Direct Cloud Stream)"]
    end

    subgraph CloudDB["Cloud Firestore Named DB\nai-studio-android-hangulma-f7bdda4f-cd63-4c79-bc3c-3875f1a51636"]
        Rules{"Firestore Security Rules\nisSignedIn / isOwner /\nisAdmin / Schema Validation"}
        ColAdmins[("/admins/{adminId}")]
        ColUsers[("/users/{userId}")]
        SubCols[("Subcollections:\nflashcard_progress | mistakes | missions\nquiz_results | suggested_phrases")]
    end

    LearnerAction -->|"1. Immediate Optimistic Write\n(Guest & Authenticated)"| RoomDB
    LearnerAction -->|"1. Update XP/Streak/DNA"| PrefDS
    RoomDB -->|"Read Reactive Flows"| ClientUI
    PrefDS -->|"Read Profile Flow"| ClientUI

    LearnerAction -->|"2. If Authenticated & Offline"| Outbox
    Repo -->|"3. On Online / Manual Sync"| Outbox
    Outbox -->|"4. Flush Batch"| Rules
    LearnerAction -->|"2b. If Authenticated & Online"| Rules

    AdminAction --> AdminRepo --> Rules

    Rules -->|"Owner/Admin Read & Write"| ColUsers
    Rules -->|"Admin RBAC Read & Write"| ColAdmins
    Rules -->|"Owner/Admin Read,\nOwner Create/Update"| SubCols

    ColUsers -->|"Snapshot Listener\n(Max XP Reconciliation)"| Repo
    SubCols -->|"Initial Pull on Login"| RoomDB
    ColUsers -->|"Live Snapshots"| AdminRepo
    SubCols -->|"On-Demand Detail Fetch"| AdminRepo
```

### Database Architecture & Data Flow Explanation
* **Dual-Storage Architecture:** HangulMate uses a **local-first cache + permanent cloud source-of-truth** pattern for authenticated learners, while Guest Mode writes exclusively to Room + DataStore.
* **Named Firestore Instance:** All cloud reads and writes explicitly connect to the provisioned named database (`R.string.firestore_database_id` = `ai-studio-android-hangulma-f7bdda4f-cd63-4c79-bc3c-3875f1a51636`), never the `(default)` database.
* **Offline-First Sync Flow:**
  1. **Immediate Local Commit:** Every flashcard rating, quiz completion, mistake, or mission step immediately updates Room SQLite and DataStore so the UI responds with zero network latency.
  2. **Outbox Enqueueing:** If the user is signed in (`uid != "guest_local"`) and offline—or if a Firestore write fails—`HangulMateRepository` inserts a `(entityType, entityId)` record into `pending_sync_queue`.
  3. **Reconnection Flush & Reconciliation:** When `ConnectivityManager.NetworkCallback` detects internet recovery (or the user taps Sync), `flushPendingSyncQueue(userId)` replays queued items to Firestore and deletes each processed row. During `observeProfile(userId)` reconciliation, the app retains the higher `xpPoints` between local cache and cloud snapshot so offline gains are not clobbered before flushing.
* **Admin RBAC Boundary:** `AdminRepository` bypasses local Room user tables and streams live `users` snapshots directly from Cloud Firestore, guaranteeing administrators see authoritative server state.

---

## 13. Technology Stack and Tools

### 13.1 Active Technologies (Verified in `gradle/libs.versions.toml` & `app/build.gradle.kts`)

| Layer | Technology / Library | Version | Purpose in HangulMate |
| :--- | :--- | :--- | :--- |
| **Language & Build** | Kotlin | `2.4.21` | Primary application language |
| **Android Gradle Plugin** | AGP (`com.android.application`) | `9.1.1` | Android build & APK assembly (`compileSdk 36`, `minSdk 24`) |
| **Code Generation** | KSP (`com.google.devtools.ksp`) | `2.3.5` | Room annotation processing |
| **UI Framework** | Jetpack Compose BOM | `2024.09.00` | Declarative UI, Material 3, Extended Icons, Tooling Preview |
| **Lifecycle & State** | `lifecycle-runtime-ktx`, `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose` | `2.8.7` | `ViewModel`, `StateFlow`, `collectAsStateWithLifecycle` |
| **Activity Integration** | `activity-compose` | `1.10.1` | `ComponentActivity`, `enableEdgeToEdge()`, `BackHandler` |
| **Core & Async** | `androidx.core:core-ktx`, `kotlinx-coroutines-android` / `-core` | `1.18.0` / `1.10.2` | Coroutines, Flows, Android KTX helpers |
| **Local Database** | Room (`room-runtime`, `room-ktx`, `room-compiler`) | `2.7.0` | Offline SQLite database (`hangulmate_offline.db`, v2) |
| **Local Preferences** | Jetpack DataStore (`datastore-preferences`) | `1.1.7` | Key-value profile/settings & Guest Mode state |
| **Image Loading** | Coil (`coil-compose`) | `2.7.0` | Async Google profile avatar image loading |
| **Firebase Platform** | Firebase BoM | `35.1.0` | Unified Firebase SDK dependency management |
| **Cloud Authentication** | `firebase-auth`, Jetpack `credentials`, `credentials-play-services-auth`, `googleid` | BoM `35.1.0` / `1.5.0` / `1.1.1` | Google Sign-In via Credential Manager + Firebase Auth |
| **Cloud Database** | `firebase-firestore` + Google Services Plugin | BoM `35.1.0` / `4.5.0` | Named Cloud Firestore real-time database |
| **Generative AI** | `firebase-ai` (Firebase AI Logic) | BoM `35.1.0` | `gemini-3.8-flash` (structured JSON) & `gemini-3.8-live` (duplex audio) |
| **API Security** | `firebase-appcheck-debug`, `firebase-appcheck-recaptcha` | BoM `35.1.0` | Client attestation (Debug token in debug, reCAPTCHA in release) |
| **Secrets Plugin** | `secrets-gradle-plugin` | `2.0.1` | `.env` / `.env.example` Gradle integration |
| **Hardware & System APIs** | Android SDK `TextToSpeech`, `SpeechRecognizer`, `AudioManager`, `BiometricPrompt`, `AlarmManager`, `NotificationCompat` | Android SDK 24–36 | Korean TTS, STT, silent-mode check, biometrics, 24h reminders |
| **Testing Tools** | JUnit4 (`4.13.2`), Coroutines Test (`1.10.2`), Robolectric (`4.16.1`), `@firebase/rules-unit-testing` + Node.js (`node:test`) | Listed | Unit tests & Firestore security rules verification |

### 13.2 Declared Android Permissions & Manifest Queries (`AndroidManifest.xml`)
* **Permissions:** `INTERNET`, `ACCESS_NETWORK_STATE`, `RECORD_AUDIO`, `POST_NOTIFICATIONS`, `USE_BIOMETRIC`.
* **Intent Queries:** `android.intent.action.TTS_SERVICE` and `android.speech.RecognitionService`.
* **Broadcast Receiver:** `.notifications.StreakReminderReceiver` (`android:exported="false"`).

### 13.3 Unused / Commented-Out Dependencies in `app/build.gradle.kts`
The following template dependencies remain defined in `gradle/libs.versions.toml` but are **explicitly commented out** in `app/build.gradle.kts` because HangulMate does not use them:
* `androidx-navigation-compose` (replaced by state-driven `HangulTab` + `BackHandler` navigation)
* `retrofit`, `converter-moshi`, `okhttp`, `logging-interceptor`, `moshi-kotlin`, `moshi-kotlin-codegen` (replaced by Firebase SDK & `org.json.JSONObject`)
* `androidx-camera-*` (CameraX not used)
* `play-services-location` (GPS/location not used)
* `accompanist-permissions` (replaced by `ActivityResultContracts.RequestPermission`)

---

## 14. Application Screens, Visual UI & Feature Explanations

> **Transparency Note on Screenshots:** Because the AI Studio cloud build container has **no Android Emulator or ADB runtime access**, live runtime screenshots cannot be captured directly from a running device. Therefore, no fabricated or simulated screenshots are included. Below is the exact inventory of implemented UI screens, visual assets, typography, and interactive controls verified directly from the Compose source files.

### 14.1 Design System & Visual Assets
* **Color Theme (`ui/theme/Color.kt` & `Theme.kt`):** Daylight Pure-White Material 3 light theme (`HangulMateLightColorScheme`) using `PureWhite` (`#FFFFFF`) background, `SurfacePorcelain` (`#F8FAFC`) cards, `PrimaryBlue` (`#0284C7`), `WarmAmber` (`#B45309` for Bengali/streaks), `EmeraldForest` (`#047857`), `CrimsonRose` (`#BE123C`), `RoyalViolet` (`#6D28D9`), and `InkPrimary` (`#0F172A`).
* **Bundled Fonts (`app/src/main/res/font/`):** `inter.ttf`, `noto_sans_kr.ttf` (Hangul), and `noto_sans_bengali.ttf` (Bengali script).
* **Bundled Artwork (`app/src/main/res/drawable/`):** `img_seoul_hero.jpg`, `img_seoul_daylight.jpg`, `img_korea_missions.jpg`, `img_korea_missions_day.jpg`, `img_study_cards.jpg`, `img_dictionary_campus.jpg`, `img_ai_tutor_avatar.jpg`, plus custom adaptive launcher icon assets (`ic_launcher_art.jpg`, `ic_launcher_foreground.xml`, `ic_launcher_background.xml`).

### 14.2 Implemented Screens & Feature Breakdown

1. **Authentication Screen (`AuthScreen.kt`)**
   * Displays HangulMate daylight Seoul hero artwork, core feature highlights, **Sign in / Register with Google** button (`testTag("google_sign_in_button")`), and **Continue as Guest** offline/local option.
2. **Home Dashboard (`HomeDashboardScreen.kt`)**
   * Displays user avatar/greeting, cloud sync status badge (`SYNCED`, `SYNCING`, `OFFLINE_CACHED`, `GUEST_LOCAL`), Admin Console quick-access banner (visible only when `isAdmin == true`), daily XP goal progress, KST streak & Mistake DNA score cards, Daily Survival Phrase speaker card, and quick-launch shortcuts to Missions, Flashcards, Daily Quiz Arena, Mistake DNA Review, and AI Tutor.
3. **Korea Survival Missions (`MissionsScreen.kt`)**
   * Lists **5 Survival Missions** (`mission_gs25`, `mission_subway`, `mission_immigration`, `mission_restaurant`, `mission_campus`). Selecting a mission opens `MissionDetailScreen` with NPC Korean/Romanization/English/Bengali dialogue, TTS audio playback, cultural etiquette tips, multiple-choice responses, and `SpeechRecognizer` + Gemini speech accuracy evaluation.
4. **Study Hub (`StudyHubScreen.kt`)**
   * Three integrated sub-tabs:
     * **Flashcards:** Interactive SM-2 spaced repetition deck with Hangul/casual Hangul toggle, TTS / silent-mode subtitle toggle, and `HARD` / `GOOD` / `EASY` rating controls.
     * **Mistake DNA:** Visual breakdown of personal error counts across `HONORIFICS`, `PARTICLES`, `SURVIVAL`, and `NUMBERS`, plus a 5-question targeted **Mistake DNA Quiz**.
     * **Quiz Arena:** 10-question trilingual MCQ challenge (`QuizSessionView`) supporting English or Bengali prompt modes and instant cultural feedback.
5. **Survival Dictionary (`DictionaryScreen.kt`)**
   * Searchable bank of **320 built-in phrases + custom entries** filterable by type (`All`, `Words`, `Sentences`) and 8 real-life categories (`Greetings`, `Food`, `Shopping`, `Transit`, `Immigration`, `Campus`, `Emergency`, `Numbers`), with TTS playback and a **Suggest Custom Word** dialog featuring optional Gemini auto-translation.
6. **AI Tutor, Social Etiquette & Live Voice (`SocialAndTutorScreen.kt` & `LiveVoiceTutorPanel.kt`)**
   * Combines three sub-tabs:
     * **AI Tutor Chat (`gemini-3.8-flash`):** Scenario selection, microphone dictation, structured EN/BN/Romanization message bubbles, quick-reply chips, and offline message buffering.
     * **Social Decoder:** Switches between Campus Formal (`존댓말`) and Casual (`반말`) registers across built-in phrases or decodes custom user input via Gemini.
     * **Live Voice (`gemini-3.8-live`):** Real-time duplex voice roleplay with 4 voice options (`Aoede`, `Kore`, `Puck`, `Fenrir`) and live streaming transcripts.
7. **Profile Settings Sheet & Security Overlays (`ProfileSettingsSheet.kt`, `HangulMateComponents.kt`)**
   * Configures display name editing, native language (`EN` / `BN`), daily XP goal, Biometric Lock toggle, 24h Streak Reminder toggle + test notification button, manual Firestore sync, Guest-to-Google upgrade, and Sign Out.
8. **Admin Console (`AdminDashboardScreen.kt`)**
   * Adaptive master-detail layout (`>= 720.dp`) or scrollable card list + `ModalBottomSheet` (`< 720.dp`) featuring:
     * **4 KPI Summary Cards:** Total Registered Users, Active vs. Inactive Accounts (plus 7d activity), New Registrations (`7d` and `24h`), and Total XP Across Users.
     * **Directory Controls:** Live search bar (name/email/UID), filter chips (`All`, `Active`, `Inactive`, `New (7d)`, `Admins`), and sort order cycler (`Newest`, `Last Login`, `Top XP`, `Name A–Z`).
     * **Account Inspector & Editor:** Timeline (`registrationDate`, `lastLoginAt`, `lastActivityAt`, `lastStudyDayKst`), live Firestore subcollection activity bundle (mastered cards, mission progress, recent quiz sessions, mistake DNA, custom phrases), editable profile form, and confirmation-guarded **Activate/Deactivate** and **Grant/Revoke Admin** actions (with self-protection).
9. **Account Deactivated Gate (`HangulMateApp.kt`)**
   * Dedicated lock screen displayed to deactivated non-admin users allowing only Sign Out.

---

## 15. Testing Methodology and Test Cases

### 15.1 Testing Strategy
HangulMate employs a three-layer testing approach suited to offline domain logic, Android resources, and cloud authorization rules:
1. **Local JVM Unit Testing (`JUnit4`):** Validates deterministic algorithms (`SrsAndDnaEngine`) and curriculum seed integrity (`CurriculumSeed`) without emulator overhead.
2. **Firebase Security Rules Unit Testing (`@firebase/rules-unit-testing` + `node:test`):** Validates zero-trust authorization, schema checks, privilege escalation prevention, and Admin RBAC against a live local Firestore Emulator (`127.0.0.1:8085`).
3. **Android Template Tests (`ExampleRobolectricTest.kt` & `ExampleInstrumentedTest.kt`):** Present in the repository; `ExampleRobolectricTest` targets `@Config(sdk = [36])` and fails in the offline build container because Robolectric cannot download Android 36 framework jars without internet access. `ExampleInstrumentedTest` contains only the default `useAppContext()` template test and cannot run in this environment because no Android Emulator or ADB is available.

### 15.2 Verified Test Cases

#### A. JVM Unit Test Suite (`app/src/test/java/com/example/ExampleUnitTest.kt` — 5/5 Passing)

| Test ID | Test Method | Verified Behavior & Expected Result | Status |
| :--- | :--- | :--- | :--- |
| **UT-01** | `srsEngineSchedulesIntervalsCorrectly` | Verifies SM-2 transitions: `GOOD` → rep 1 (`1d`), rep 2 (`3d`); `EASY` → `mastered = true`, interval `>= 6`; `HARD` → resets `repetitions = 0`, `intervalDays = 1`, `mastered = false`. | **Passed** |
| **UT-02** | `streakCalculatesKstDailyRollover` | Verifies Asia/Seoul (`KST`) streak rules: same day retains streak (`4`), `+1` day increments (`5`), gap `> 1` day resets (`1`). | **Passed** |
| **UT-03** | `dnaScoreAndQuizGeneratorWork` | Verifies active mistake penalty (`errorCount = 2` → DNA score `88`), mistake-prioritized 5-question Bengali quiz generation, and 4 options with valid `correctIndex`. | **Passed** |
| **UT-04** | `curriculumBankHas20WordsAnd20SentencesPerCategory` | Verifies all 8 categories contain exactly 20 words + 20 sentences (320 total unique IDs) and every mission step `expectedHangul` exists in `CurriculumSeed.initialPhrases`. | **Passed** |
| **UT-05** | `missionsAndDailyQuizAndRolesAreConsistent` | Verifies `>= 4` unique missions (5 implemented), valid correct choices per step, 10-question English Daily Arena generation, and safe fallback parsing for `UserRole` and `AccountStatus`. | **Passed** |

#### B. Cloud Firestore Security Rules Suite (`firestore.test.js` — 5/5 Passing vs. Emulator `127.0.0.1:8085`)

| Test ID | Test Suite Description | Security Assertion Verified | Status |
| :--- | :--- | :--- | :--- |
| **SR-01** | Unauthenticated Access Denial | Unauthenticated clients are denied `get`/`list`/`set` on `users`, `admins`, and `mistakes` subcollections (`assertFails`). | **Passed** |
| **SR-02** | Privilege Escalation & Spoofing Defense | Regular users cannot self-register as `ADMIN` or `DEACTIVATED`, cannot create `/admins/{uid}`, and unverified bootstrap email claims (`email_verified: false`) are rejected. | **Passed** |
| **SR-03** | Owner Profile & Subcollections | Authenticated active owners can create/update their profile and write `flashcard_progress`, `missions`, and immutable `quiz_results`, but cannot list `/users` or alter `role`, `accountStatus`, `registrationDate`, `createdAt`, or undeclared fields (`isAdmin`). | **Passed** |
| **SR-04** | Admin RBAC & Deactivated User Lockout | Verified `/admins/{uid}` can list `/users`, read subcollections, update/deactivate/reactivate users, and promote admins; rejects invalid status `"BANNED"`, blocks self-deletion from `/admins`, and blocks deactivated users from self-updating XP or status. | **Passed** |
| **SR-05** | Bootstrap Admin Verification | Verified token (`email_verified: true`) for `latifulakhter@gmail.com` can bootstrap `/admins/{uid}`, create an `ADMIN` user doc, and list `/users`. | **Passed** |

#### C. Unexecuted / Environment-Blocked Tests

| File | Current Status & Reason |
| :--- | :--- |
| `ExampleRobolectricTest.kt` | **Blocked offline:** Fails on `MavenArtifactFetcher IOException` when attempting to download Android SDK 36 Robolectric instrumentation jars in an offline container. |
| `ExampleInstrumentedTest.kt` | **Not executed (template only):** Only checks `appContext.packageName == BuildConfig.APPLICATION_ID`; no Compose Espresso UI tests are implemented, and no emulator/ADB exists in this build environment. |

---

## 16. Current Limitations

1. **No Automated Compose UI / End-to-End Test Suite:** While interactive components carry `Modifier.testTag(...)` identifiers, `androidTest` contains only the default template test, and Robolectric SDK 36 tests fail in offline environments.
2. **Light-Only Material Theme:** `Theme.kt` implements `HangulMateLightColorScheme` exclusively (`PureWhite` daylight design); dark mode (`darkColorScheme`) is not implemented.
3. **Single-User Local Room Schema Partitioning:** Local Room tables (`flashcard_progress`, `mistakes`, `mission_progress`, `pending_sync_queue`) do not include a `userId` column; instead, `clearLocalBeforeSignOut()` wipes user progress tables upon sign-out to prevent cross-account contamination, meaning account switching relies on Cloud Firestore sync on login.
4. **Guest Mode Progress Is Device-Local Until Sign-In:** Progress recorded under `guest_local` is stored solely in DataStore and Room SQLite and is not backed up to Cloud Firestore unless the user upgrades to Google Sign-In.
5. **Single Bootstrap Admin Email Configuration:** Initial admin bootstrapping relies on `latifulakhter@gmail.com` (verified via Firebase Auth `email_verified == true` inside `firestore.rules` and `AdminRepository.kt`); deploying the app for another institution requires seeding `/admins/{uid}` directly in Firestore.
6. **Network & Device-Service Dependencies for AI and Speech:** Gemini Flash (`gemini-3.8-flash`) and Gemini Live Voice (`gemini-3.8-live`) require active internet connectivity and valid Firebase App Check attestation. Offline AI chat messages are buffered locally rather than answered offline. On-device STT (`SpeechRecognizer`) also depends on the presence of a system speech recognition service and Korean TTS voice data on the user's device.
7. **Quiz Scope:** Quiz Arena and Mistake DNA drills generate multiple-choice meaning questions (`generateQuizQuestions`) using curriculum and custom phrases; free-form writing or Hangul stroke-order recognition is not included.

---

## 17. Future Enhancements

*(The following items are **planned improvements** and are **not implemented** in the current codebase.)*

1. **Automated Compose & Offline Robolectric Testing:** Configure pre-cached Robolectric SDK artifacts and write comprehensive Compose UI tests targeting the existing `testTag` identifiers across learner flows and `AdminDashboardScreen`.
2. **Dark Theme & Dynamic Material You Support:** Add a user-toggleable Dark Theme (`darkColorScheme`) alongside the current daylight pure-white theme.
3. **Hangul Writing & Stroke-Order Canvas:** Introduce a Compose `Canvas` handwriting practice module for beginners learning Jamo consonants and vowels.
4. **Offline AI Fallback / On-Device Inference:** Explore Android on-device inference (e.g., Gemini Nano / ML Kit) so basic phrase explanations and pronunciation hints operate without internet connectivity.
5. **Multi-Institution Admin Invitations & Audit Logs:** Replace the single bootstrap email constant with a remote-configurable invite mechanism and append an immutable `admin_audit_logs` Firestore collection recording role/status changes.
6. **Guest-to-Authenticated Data Merge:** Explicitly migrate local `guest_local` Room records into `users/{uid}` upon first Google Sign-In rather than relying on cloud-pull precedence.

---

## 18. Project Conclusion

**HangulMate (한글메이트)** successfully demonstrates a production-structured, offline-first Android mobile learning platform tailored to English- and Bengali-speaking learners in South Korea. Through its layered **MVVM + Repository architecture**, the system unifies a **320-phrase trilingual curriculum**, **5 interactive Survival Missions**, an **SM-2 Spaced Repetition and Mistake DNA engine**, **hardware-aware Korean TTS/STT and biometric security**, and **Firebase AI Logic (`gemini-3.8-flash` and `gemini-3.8-live`)** protected by **Firebase App Check**.

Simultaneously, the integration of **Jetpack Credential Manager Google Authentication**, **strict Cloud Firestore Security Rules** (validated 5/5 against the Firestore Emulator), an **offline-resilient sync outbox**, and a **responsive role-based Admin Console** satisfies both learner usability requirements—including frictionless Guest Mode—and institutional administrative governance without exposing privileged keys or backend credentials on the client.
