# Fidel Studio — Native Android (Kotlin + Jetpack Compose)

This folder contains the **100% offline native Android Kotlin** version of Fidel Studio so you can open it in **Android Studio** and build an APK just like your previous Kotlin mobile projects.

## What's Included
- **No Internet Required**: `AndroidManifest.xml` has no `INTERNET` permission — everything runs locally on the device.
- **Hamburger Menu (`ModalNavigationDrawer`)**: Includes your author profile (**Fiseha Gebremedhn** / `fisehagebremedhn1@gmail.com`) with an inline Edit dialog, voice speed slider, mute switch, and buttons to test **ትክክል ነህ** (Correct) and **ተሳስተሃል** (Wrong).
- **Interactive 3D Flashcards**: Starter 70 and full 231 Ge'ez Fidel characters (33 base families × 7 vowel orders) with `SharedPreferences` progress saving.
- **Write & Trace Canvas**: Jetpack Compose `Canvas` supporting finger drawing, undo, clear, tracing guide toggle, and 7-order family rows.
- **Beginner Quiz + Amharic Voice Feedback**: Uses Android's built-in `TextToSpeech` targeting `Locale("am", "ET")` (with phonetic fallback if no Amharic voice pack is installed) plus `ToneGenerator` audio cues.
- **Offline Dictionary**: Instant search across Amharic script, phonetic transliteration, and English with bookmarks and example sentences.

## How to Open & Build APK
1. Download/export the project and open the `/android` folder in **Android Studio** (Ladybug or newer).
2. Let Gradle sync.
3. Connect your Android phone or emulator and press **Run (`▶`)**, or choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. *(Tip for native Amharic voice)* On your Android phone, open **Settings → System → Languages → Text-to-speech output → Install voice data** and download **Amharic (Ethiopia)** if available.
