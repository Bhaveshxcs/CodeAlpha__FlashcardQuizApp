# Flashcard Quiz

A clean, responsive, and modern Android studying companion application built entirely with Kotlin and Jetpack Compose. Designed to provide a distraction-free, visually polished environment for active recall.

---

## 📱 Key Features

- **Custom Flashcard Decks (Full CRUD)**: Add, edit, and delete study cards inside the app to build your personalized workspace.
- **Interactive 3D Flip Animations**: Experience tactile, smooth 3D flipping action whenever you tap a card to toggle between the question and the detailed answer.
- **Categorization & Filters**: Assign subjects/categories (such as *Science*, *Geography*, *Literature*, or *Tech*) to your cards and filter them dynamically from the home bar.
- **Real-Time Study Tracker**: Track your focus with a sleek Material Design 3 progress bar that tracks how many cards remain in your session.
- **Pre-Loaded Sample Deck**: Standard trivia cards are loaded automatically if the database starts empty to let you test immediately.
- **Robust Offline Storage**: Utilizes an Android Room SQLite database to save your custom study decks securely on-device.

---

## 🛠️ Architecture & Tech Stack

This application is built with modern Android guidelines:
* **Language**: [Kotlin](https://kotlinlang.org/)
* **UI toolkit**: [Jetpack Compose](https://developer.android.com/compose) with structural Material Design 3 (M3) components
* **Local Database**: [Room Database](https://developer.android.com/training/data-storage/room)
* **Design Guidelines**: Material 3 theming (including generous negative space, crisp light/dark palettes, and clear indicator states)
* **Architecture Design**: MVVM (Model-View-ViewModel) pattern using `StateFlow` and safe lifecycle-aware UI collectors.

---

## 🚀 How to Run the App on Your Phone

1. **Download source**: Export this project as a ZIP file from Google AI Studio, or push it straight to GitHub.
2. **Open in IDE**: Open the project folder in **Android Studio** (Ladybug or modern version).
3. **Build**: Let Gradle sync and download dependencies.
4. **Deploy**:
   - Enable **Developer Options** and wireless/USB debugging on your physical device.
   - Run `/gradlew installDebug` or click **Run -> Run 'app'** in Android Studio to launch it on your connected phone.
