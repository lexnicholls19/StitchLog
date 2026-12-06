# 🧶 StitchLog

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material%203-00BFA5?style=for-the-badge&logo=materialdesign&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Release](https://img.shields.io/github/v/release/lexnicholls19/StitchLog?style=for-the-badge&color=2DD4BF)

An **offline-first** Android app built with Kotlin and Jetpack Compose to organize crochet & amigurumi patterns, track rounds by part, curate project inspiration, and download video tutorials for offline playback.

---

## 📱 Screenshots

| Patterns | Ideas | References | Utilities |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/patterns.jpeg" width="200" alt="Patterns Screen" /> | <img src="docs/screenshots/ideas.jpeg" width="200" alt="Ideas Screen" /> | <img src="docs/screenshots/references.jpeg" width="200" alt="References Screen" /> | <img src="docs/screenshots/utilities.jpeg" width="200" alt="Utilities Screen" /> |

---

## ✨ Key Features

* **🧶 Patterns & Optional Extras**
  * Full CRUD management with reference/result photos, notes, attached PDFs, and direct YouTube or Instagram links.
  * Per-pattern **Extras** toggle to separate accessories (sweaters, bags, hats) from base pattern parts.
* **🔢 Smart Round Counter**
  * Automatic text parser for multi-part instructions and round ranges (`R1`, `R11-13` with sub-round tracking).
  * Compact list layout with active round highlighting and quick `-` / `+` controls.
* **💡 Ideas (Pinterest-Style Gallery)**
  * Staggered grid (`LazyVerticalStaggeredGrid`) for visual project inspiration.
  * **Free / Paid** badges, quick filters, and one-tap conversion into an active pattern.
* **🔖 Creator References**
  * Directory for favorite YouTube channels and Instagram pages with one-tap external launch.
* **🎬 Offline Utilities**
  * Download tutorial videos from YouTube and Instagram (powered by `yt-dlp` with in-app binary updates).
  * 100% offline internal video player built with **Media3 ExoPlayer**.
* **📲 Share to StitchLog (`ACTION_SEND`)**
  * Import links or images directly from YouTube, Instagram, Pinterest, or the gallery via a `ModalBottomSheet`.

---

## 🛠️ Tech Stack & Architecture

* **Language:** Kotlin
* **UI:** Jetpack Compose + Material 3 (Dark Theme with per-tab color identity)
* **Architecture:** MVVM (Model-View-ViewModel)
* **Persistence:** Room Database (with incremental migrations) + local `filesDir` media storage
* **Media:** AndroidX Media3 (ExoPlayer) & `youtubedl-android` (`yt-dlp`)

---

## 📥 Installation

### Option 1: Download APK (Recommended)
1. Go to the [**Releases**](https://github.com/lexnicholls19/StitchLog/releases) page.
2. Download the latest `StitchLog-v1.0.0.apk` asset.
3. Open it on your Android device and allow installation from unknown sources if prompted.

### Option 2: Build from Source
```bash
git clone [https://github.com/lexnicholls19/StitchLog.git](https://github.com/lexnicholls19/StitchLog.git)
cd StitchLog
./gradlew assembleDebug
```

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.

---

## ❤️ Credits

StitchLog is a project focused on creativity and handmade craft, developed with love by [Lex Nicholls](https://github.com/lexnicholls19).
