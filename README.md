🎭 Imposter Neon Party

<p align="center">
  <strong>A Neon-Themed Offline Social Deduction Party Game</strong>
  <br/>
  Built with ❤️ by Rudra | Shadow Legion
</p><p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green?style=for-the-badge&logo=android" />
  <img src="https://img.shields.io/badge/Language-Kotlin-purple?style=for-the-badge&logo=kotlin" />
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-blue?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Game-Offline-orange?style=for-the-badge" />
</p>---

📖 About The Project

Imposter Neon Party is an offline, pass-and-play social deduction game designed for groups of friends.

Players receive secret roles and participate in discussions, deception, and voting rounds to identify the hidden imposters.

The game features a futuristic neon-inspired interface with animated components, sound effects, background music, customizable game settings, and a scoreboard system.

No internet connection is required for the core gameplay.

✨ Features

🎮 Game Modes & Gameplay

- Offline pass-and-play multiplayer.
- Secret role distribution.
- Secret word assignment.
- Support for one or two imposters.
- Private player role reveal system.
- Discussion and voting rounds.
- Automatic result calculation.
- Multiple-round gameplay.

🧑‍🤝‍🧑 Player Management

- Add and remove players.
- Customize player names.
- Track player scores.
- Player-specific color assignments.

🗳️ Voting & Results

- Select suspected imposters.
- Calculate voting outcomes.
- Identify caught and escaped imposters.
- Automatic score updates.
- Detailed round results.

🎨 Neon UI & Animations

- Futuristic neon-themed interface.
- Custom game logo.
- Animated UI components.
- Emoji reaction animations.
- Multiple game screens.
- Dark visual experience.

🔊 Audio & Settings

- Background music controls.
- Sound effects controls.
- Independent music and sound-effect volume.
- Mute functionality.
- Game settings dialog.

💾 Game Persistence

- Save player information.
- Remember selected categories.
- Store game preferences.
- Save active game information.
- Restore saved game progress.
- Maintain recent word history.

⏱️ Discussion Timer

- Configurable discussion timer.
- Start and pause timer.
- Reset timer functionality.

🛠️ Technology Stack

Technology| Purpose
Kotlin| Main programming language
Jetpack Compose| UI development
Material 3| UI components
Android SDK| Android application platform
StateFlow| Reactive UI state
ViewModel| Game state management
SharedPreferences| Local game persistence
Coroutines| Asynchronous operations
Gradle Kotlin DSL| Build configuration
JUnit| Unit testing
Robolectric| Android environment testing

📂 Project Structure

Imposter-Neon-Party/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   │
│   │   │   │   ├── audio/
│   │   │   │   │   ├── AudioManager.kt
│   │   │   │   │   └── SoundEffects.kt
│   │   │   │   │
│   │   │   │   ├── data/
│   │   │   │   │   ├── GamePreferences.kt
│   │   │   │   │   └── WordDatabase.kt
│   │   │   │   │
│   │   │   │   ├── model/
│   │   │   │   │   └── GameModels.kt
│   │   │   │   │
│   │   │   │   ├── viewmodel/
│   │   │   │   │   └── ImposterViewModel.kt
│   │   │   │   │
│   │   │   │   └── ui/
│   │   │   │       ├── components/
│   │   │   │       ├── screens/
│   │   │   │       └── theme/
│   │   │   │
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   ├── test/
│   │   └── androidTest/
│   │
│   ├── build.gradle.kts
│   └── proguard-rules.pro
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .env.example
└── README.md

🚀 Getting Started

Requirements

- Android Studio
- JDK 11 or compatible Gradle JDK
- Android SDK
- Android device or emulator

Installation

1. Clone the repository:

git clone YOUR_GITHUB_REPOSITORY_URL

2. Open the project directory in Android Studio.

3. Allow Gradle to synchronize dependencies.

4. Configure the required environment variables if needed.

5. Select an Android emulator or physical device.

6. Build and run the application.

Build APK

To generate a debug APK:

./gradlew assembleDebug

APK output:

app/build/outputs/apk/debug/app-debug.apk

To run unit tests:

./gradlew test

To run Android instrumented tests:

./gradlew connectedAndroidTest

🔐 Security & Configuration

- Never commit private API keys or passwords.
- Keep ".env" files out of version control.
- Use ".env.example" as a configuration reference.
- Keep signing credentials outside the public repository.
- Review application permissions before release.

🧪 Testing

The repository includes testing infrastructure using:

- JUnit
- Robolectric
- AndroidX Compose UI Testing

Actual test results and release readiness should be verified before publishing.

📱 Platform Support

- Android
- Minimum SDK: 24
- Target SDK: 36

👨‍💻 Developer

Rudra

Founder / Developer – Shadow Legion

Project: Imposter Neon Party

📜 License

No open-source license has currently been specified.

All rights reserved unless a license is added to this repository.

---

<p align="center">
  <strong>Made with creativity, code, and a little deception. 🎭</strong>
  <br/>
  © Shadow Legion
</p>
