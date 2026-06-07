# Secure Browser 🔒

A modern, secure Android browser built with **Kotlin** and **Jetpack Compose** that provides a seamless browsing experience with **Firebase Authentication** and **Room Database** for local history management.

---

## 📋 Table of Contents

1. [Project Setup](#project-setup)
2. [Firebase Setup](#firebase-setup)
3. [Architecture](#architecture)
4. [Database Schema](#database-schema)
5. [WebView Lifecycle Handling](#webview-lifecycle-handling)
6. [Challenges Faced](#challenges-faced)
7. [Future Improvements](#future-improvements)

---

##  Screenshots

| Sign In | Home Screen |  Web View | History |
|----------|------------|----------|------------|
| ![Sign In](Screenshot/SignIn_Screen.jpg) | ![Home](Screenshot/Home_Screen.jpg) | ![Web View](Screenshot/Webview_Screen.jpg) | ![History](Screenshot/History_Screen.jpg) | 

---

# 1). Project Setup

## Prerequisites

- Android Studio Flamingo or later
- Java 11+
- Gradle 8.0+
- Android SDK 24–36
- Google Play Services

## Step 1: Clone Repository

```bash
git clone https://github.com/Ashusingla90/Secure-Browser.git
cd Secure-Browser
```

## Step 2: Install Dependencies

```bash
./gradlew clean build
```

## Step 3: Firebase Configuration

1. Download `google-services.json` from Firebase Console.
2. Place it inside the `app/` directory.
3. Enable Firebase Authentication with Google Sign-In.

```text
app/
├── google-services.json
├── src/
├── build.gradle.kts
└── ...
```

## Step 4: Build & Run

### Using Gradle

```bash
./gradlew installDebug
```

### Using Android Studio

- Windows/Linux → `Shift + F10`
- macOS → `Cmd + R`

---

#  Build Configuration

| Property | Value |
|-----------|--------|
| Min SDK | 24 (Android 7.0) |
| Target SDK | 36 (Android 15) |
| Compile SDK | 36 |
| Java Version | 11 |
| Language | Kotlin |
| UI Framework | Jetpack Compose |

---

# 2). Firebase Setup

## Overview

Firebase Authentication provides:

- Secure Google Sign-In
- User Session Management
- User-specific Data Isolation
- Unique Firebase User IDs (UID)

---

## 1. Create Firebase Project

```text
Firebase Console
   └── Create Project
        └── Add Android App
             └── Download google-services.json
                  └── Place inside app/
```

---

## 2. Enable Google Sign-In

```text
Firebase Console
   └── Authentication
        └── Sign-In Method
             └── Enable Google Provider
```

---

## 3. Configure Web Client ID

```kotlin
// AuthViewModel.kt

val serverClientId =
    "************-bvbbp88hh26fel4ovheb4grqdp477g91.apps.googleusercontent.com"
```

---

## 4. Add Firebase Dependencies

```kotlin
// app/build.gradle.kts

implementation(libs.firebase.auth)

implementation("androidx.credentials:credentials:1.7.0-alpha02")
implementation("androidx.credentials:credentials-play-services-auth:1.7.0-alpha02")
implementation("com.google.android.libraries.identity.googleid:googleid:1.2.0")
```

---

# 3). Authentication Flow

```text
┌─────────────────────────────────────────────────────────┐
│ User Clicks "Sign In With Google"                       │
└──────────────────┬──────────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────────┐
│ CredentialManager Displays Google Sign-In Screen        │
└──────────────────┬──────────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────────┐
│ Google Verifies User Credentials & Returns ID Token     │
└──────────────────┬──────────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────────┐
│ Firebase Exchanges ID Token For Credential              │
└──────────────────┬──────────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────────┐
│ Firebase Generates User UID                             │
└──────────────────┬──────────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────────┐
│ Navigate To Home Screen                                 │
│ Load User-Specific History                              │
└─────────────────────────────────────────────────────────┘
```

---

#  Architecture & Code Structure

The application follows the **MVVM (Model-View-ViewModel)** architecture pattern.

```text
┌──────────────────────────────────────────────┐
│               UI LAYER                       │
│ SignInScreen │ HomeScreen │ WebViewScreen    │
└────────────────────┬─────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────┐
│            VIEWMODEL LAYER                   │
│ AuthViewModel │ BrowserViewModel │ HistoryVM │
└────────────────────┬─────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────┐
│            REPOSITORY LAYER                  │
│            HistoryRepository                 │
└────────────────────┬─────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────┐
│              DATA LAYER                      │
│ Room Database │ Firebase Auth │ SharedPrefs  │
└──────────────────────────────────────────────┘
```

## Layer Responsibilities

### UI Layer
- Displays application screens
- Handles user interactions
- Observes ViewModel state

### ViewModel Layer
- Manages UI state
- Handles business logic
- Communicates with repositories

### Repository Layer
- Abstracts data sources
- Provides clean APIs to ViewModels

### Data Layer
- Room Database for local history
- Firebase Authentication for users
- SharedPreferences for app settings

---

#  Project Structure

```text
com.example.securebrowser
│
├── data
│   ├── database
│   ├── repository
│   └── model
│
├── ui
│   ├── screens
│   ├── components
│   └── theme
│
├── viewmodel
│
├── navigation
│
└── MainActivity.kt
```

---


# 4). Database Schema

The application uses **Room Database** to store browsing history locally. Each history record is linked to a Firebase user, ensuring complete user data isolation.

## History Table

| Column | Type | Key | Nullable | Default | Purpose |
|----------|----------|----------|----------|----------|----------|
| `id` | INTEGER | PRIMARY KEY | NO | AUTO_GENERATE | Unique identifier |
| `userId` | TEXT | - | NO | "" | Firebase UID for user isolation |
| `url` | TEXT | - | NO | - | Website URL |
| `title` | TEXT | - | NO | - | Web page title |
| `visitCount` | INTEGER | - | NO | 1 | Number of visits |
| `lastVisitedTime` | LONG | - | NO | Current Time | Last visit timestamp |



### Database Design

```text
┌─────────────────────────────────────────┐
│              HISTORY TABLE              │
├───────────────┬─────────────────────────┤
│ id            │ INTEGER (PK)            │
│ userId        │ TEXT                    │
│ url           │ TEXT                    │
│ title         │ TEXT                    │
│ visitCount    │ INTEGER                 │
│ lastVisited   │ LONG                    │
└───────────────┴─────────────────────────┘
```

### User Isolation Example

```text
User A (UID_123)
│
├── google.com
├── github.com
└── stackoverflow.com

User B (UID_456)
│
├── youtube.com
├── facebook.com
└── twitter.com
```

Each user can access only their own browsing history.

---

# 5). WebView Lifecycle Handling

The browser uses WebView lifecycle callbacks to manage page loading, progress updates, history persistence, and error handling.

## Complete Lifecycle Flow

```text
┌──────────────────────────────────────────────────────────┐
│ User enters URL and navigates                            │
└────────────────────┬─────────────────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────────────────┐
│ webViewClient.onPageStarted()                            │
│ • Set isLoading = true                                   │
│ • Show progress bar                                      │
│ • Update URL field                                       │
└────────────────────┬─────────────────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────────────────┐
│ webChromeClient.onProgressChanged()                      │
│ • Update progress (0-100%)                               │
│ • Called multiple times while loading                    │
└────────────────────┬─────────────────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────────────────┐
│ Loading page resources                                   │
│ • HTML                                                   │
│ • CSS                                                    │
│ • JavaScript                                             │
│ • Images                                                 │
└────────────────────┬─────────────────────────────────────┘
                     │
                     ▼
          ┌──────────┴──────────┐
          │                     │
          ▼                     ▼
      SUCCESS                ERROR
          │                     │
          ▼                     ▼

┌──────────────────────────┐  ┌──────────────────────────┐
│ onPageFinished()         │  │ onReceivedError()       │
│ • Hide progress bar      │  │ • Check main frame      │
│ • Set isLoading = false  │  │ • Show error UI         │
│ • Get page title         │  │ • Display error message │
│ • Save history           │  │                         │
└──────────────────────────┘  └──────────────────────────┘
```



## History Save Flow

```text
Page Loaded Successfully
          │
          ▼
Get URL & Title
          │
          ▼
Check Existing Entry
          │
     ┌────┴────┐
     │         │
     ▼         ▼
 Exists     New Entry
     │         │
     ▼         ▼
Update     Insert
Count      Record
     │         │
     └────┬────┘
          ▼
 Save To Room Database
```
---

# 6). Challenges Faced

During the development of Secure Browser, several technical challenges were encountered and resolved.

## 1. WebView Back Stack Management

### Challenge
Managing browser-like navigation behavior using Android WebView was complex. The browser needed to correctly handle:

- Back navigation within WebView pages
- Navigation between application screens
- Preventing accidental app exits


## 2. Google Sign-In Integration

### Challenge
Configuring Firebase Authentication with Google Sign-In required proper setup of:

- Firebase project configuration
- SHA certificate fingerprints


## 3. User-Specific History Management

### Challenge
Since multiple users can log in on the same device, browsing history needed to remain completely isolated between users.

Key concerns included:

- Preventing users from viewing another user's history
- Maintaining accurate visit counts
- Updating existing history records instead of creating duplicates

### Solution
Each history record is linked to the authenticated Firebase UID.

```text
User A (UID_123)
├── google.com
├── github.com

User B (UID_456)
├── youtube.com
├── stackoverflow.com
```

Queries are filtered using the current user's UID, ensuring complete data separation and privacy.

---

# 7). Future Improvements

The following enhancements are planned for future releases of Secure Browser.

## 1. Bookmark Management

Allow users to:

- Save favorite websites
- Organize bookmarks
- Quickly access frequently visited pages



## 2. Cross-Device Synchronization

Integrate Firebase Cloud Firestore to sync:

- Bookmarks
- Browsing history
- User preferences

across multiple devices.



## 3. Enhanced Privacy Features

Add advanced privacy controls such as:

- Incognito Mode
- Tracker Blocking
- Cookie Management
- Ad Blocking



## 4. Search Engine Customization

Provide support for multiple search engines:

- Google
- Bing
- DuckDuckGo
- Brave Search

Users will be able to select their preferred default search engine.



## 5. UI & UX Enhancements

Improve the overall browsing experience through:

- Better animations
- Custom themes
- Improved tablet support
- Enhanced accessibility features


---

# 📦 Dependencies

## Core Frameworks

| Dependency | Purpose |
|------------|---------|
| **Jetpack Compose** | Modern declarative UI toolkit for Android |
| **Navigation Compose** | Fragment-less navigation between screens |
| **ViewModel & Lifecycle** | State management and lifecycle-aware architecture components |
| **Room Database** | Local persistence for browsing history |

---

# License
This project is open source and available under the MIT License.

---

# Contributing
Contributions are welcome! Please feel free to submit a Pull Request.

---

# Support
For issues or questions, please open an issue on GitHub or contact the maintainers.


