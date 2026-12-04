<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="Color Code app icon" width="96" />
</p>

<h1 align="center">Color Code</h1>

<p align="center">
  A 3D code-breaking puzzle game for Android: crack <b>2,000 levels</b> of color bottle and number lock codes.<br/>
  Built with Kotlin and Jetpack Compose, with Google Sign-In and cloud save on Firebase.
</p>

<p align="center">
  <img src="app/src/main/res/drawable/img_bottles_chapter.jpg" alt="Color Bottles chapter art" width="720" />
</p>

---

## About the game

Every level hides a secret code. You make a guess, tap **CHECK**, and the game tells you how many parts are **Right** (correct item in the correct slot) and how many are **Close** (in the code, but in a different slot). Use that feedback, plus a few clue helpers, to work out the code before you run out of checks.

The game has two separate 1,000-level campaigns:

| Mode | What you solve | How you play |
|---|---|---|
| **Color Bottles** | The order of 3–7 glowing 3D bottles, sometimes with a decoy bottle that isn't in the code | Drag a bottle onto another, or tap two bottles, to swap them |
| **Number Locks** | A 3–7 digit code such as `6830` or `7855` (digits can repeat) | Tap a slot, then tap a digit on the 0–9 keypad |

<p align="center">
  <img src="public/assets/aistudio/image_0eed1e47.png" alt="Bottle shelf with three bottles and the hidden code above" width="300" />
</p>

## Features

- **2,000 levels.** Each mode has 1,000 levels. Difficulty ramps up with more slots, decoys, fewer checks, and Hard, Extra Hard and Boss spikes.
- **Level 1000 Hat-Trick.** The final level in each mode is three rounds in a row (5, 6 and 7 slots) that you must clear back to back.
- **Clue helpers** that fit each mode:

  | Color Bottles | Number Locks |
  |---|---|
  | **Pinpoint**: puts one correct bottle in place and locks it | **Reveal #**: tells you the correct digit for a slot (you type it in yourself) |
  | **Radar**: scan a slot to see if it is exact, misplaced or a decoy | **In Code**: highlights a digit on the keypad that is in the code, and how many times |
  | **Hint Swap**: swaps a correct bottle into place | **Rule Out**: crosses off up to 3 digits that are *not* in the code |

  Harder levels give you more clue charges.
- **Stars and hearts.** Earn up to 3 stars per level based on how many checks you used. Failing a level costs 1 of your 5 hearts, and each heart regrows for free every 5 minutes.
- **Move history.** Every past guess stays listed under the board with its Right and Close counts.
- **8 themes** in dark and light styles: Neon Arcade, Cyber Lab, Sunset Lounge, Candy Pop, Daylight Studio, Mint Breeze, Peach Sorbet and Lavender Sky.
- **Cloud save.** Sign in with Google and your unlocked levels, stars, hearts and theme sync through Firestore.
- **Unlock all.** After you pass level 786 in a mode, you can open every level in that mode.

## Screenshots

<p align="center">
  <img src="public/assets/aistudio/image_372c05f0.png" alt="Level header showing COLOR 9/1000, Normal difficulty" width="420" /><br/>
  <sub>Level header: mode, level number, difficulty and object type</sub>
</p>

<p align="center">
  <img src="public/assets/aistudio/image_374f9401.png" alt="Previous moves list with Right and Close counts" width="380" />
  &nbsp;
  <img src="public/assets/aistudio/image_58233f80.png" alt="Previous moves list in a darker theme" width="380" /><br/>
  <sub>Move history: every check with its Right and Close feedback</sub>
</p>

<table>
  <tr>
    <td align="center"><img src="app/src/main/res/drawable/img_numbers_chapter.jpg" alt="Number Locks chapter art" width="360" /><br/><sub>Number Locks chapter</sub></td>
    <td align="center"><img src="app/src/main/res/drawable/img_hat_trick_finale.jpg" alt="Hat-Trick finale art" width="360" /><br/><sub>Level 1000 Hat-Trick finale</sub></td>
  </tr>
</table>

## Tech stack

| Area | Library / tool |
|---|---|
| Language | Kotlin 2.4 |
| UI | Jetpack Compose, Material 3, custom Canvas-drawn 3D objects |
| Architecture | Single activity, `GameViewModel` + `StateFlow` |
| Sign-in | Credential Manager + Sign in with Google → Firebase Authentication |
| Cloud save | Cloud Firestore (named database), with security rules in `firestore.rules` |
| Build | Gradle 9.3, Android Gradle Plugin 9.1, `compileSdk`/`targetSdk` 36, `minSdk` 24 |
| Tests | JUnit, Robolectric, Compose UI tests, Firestore rules tests (`node:test`) |

## Project structure

```
app/src/main/java/com/example/
├── MainActivity.kt              # Auth gate: sign-in screen or game
├── data/
│   ├── UserProgressRepository.kt   # Firestore read/write of player progress
│   └── FirestoreErrorHandler.kt
├── model/
│   ├── GameState.kt             # All game UI state
│   ├── LevelConfig.kt           # The 2,000 level definitions and Hat-Trick rounds
│   ├── BottleColor.kt           # Bottle colors and 3D object shapes
│   ├── GameTheme.kt             # The 8 visual themes
│   └── GameProgressStorage.kt   # Local progress storage
├── viewmodel/GameViewModel.kt   # Game rules, clues, scoring, hearts, cloud sync
└── ui/
    ├── auth/                    # Sign-in screen and Google Sign-In helpers
    ├── screens/GameScreen.kt    # Main game screen, keypad, dialogs
    ├── components/              # 3D bottles, shelf, side menu
    └── theme/
firestore.rules                  # Firestore security rules
firestore.test.js                # Security rules tests (run against the emulator)
```

## Getting started

### Requirements

- A recent Android Studio that supports Android Gradle Plugin 9.1
- JDK 17 or newer
- A Firebase project (for sign-in and cloud save)

### 1. Clone

```bash
git clone https://github.com/g-vidhulakripali/Color-Code-3D.git
cd Color-Code-3D
```

### 2. Create a debug signing key

Debug builds are signed with `debug.keystore` in the project root. The file is git-ignored, so create your own:

```bash
keytool -genkeypair -v -keystore debug.keystore -alias androiddebugkey \
  -storepass android -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"
```

Then print its fingerprints. You'll need them for Firebase in the next step:

```bash
keytool -list -v -keystore debug.keystore -alias androiddebugkey -storepass android
```

### 3. Set up Firebase

1. In the [Firebase console](https://console.firebase.google.com), add an **Android app** with the package name `com.aistudio.colorcode.kxpmrv`. If you change `applicationId` in `app/build.gradle.kts`, use your new ID here.
2. Add the **SHA-1** and **SHA-256** fingerprints from step 2. Google Sign-In fails without them.
3. Under **Authentication → Sign-in method**, enable **Google**.
4. Create a **Cloud Firestore** database. Put its database ID in `app/src/main/res/values/firebase_applet_config.xml` (`firestore_database_id`) and in `firebase.json`.
5. Download `google-services.json` and place it at `app/google-services.json`. It's git-ignored.
6. Deploy the security rules:

   ```bash
   firebase deploy --only firestore:rules
   ```

### 4. Build and run

Open the project in Android Studio and run the `app` configuration, or from the command line:

```bash
gradle :app:installDebug
```

## Testing

**Unit and Robolectric tests** (game rules, clues, scoring, hearts):

```bash
gradle :app:testDebugUnitTest
```

**Firestore security rules tests** run against the local emulator:

```bash
npm install --no-save @firebase/rules-unit-testing
firebase emulators:exec --only firestore "node --test firestore.test.js"
```

## Release builds

Release builds are signed with an upload key, read from environment variables:

| Variable | Meaning | Default |
|---|---|---|
| `KEYSTORE_PATH` | Path to the upload keystore | `my-upload-key.jks` in the project root |
| `STORE_PASSWORD` | Keystore password | none |
| `KEY_PASSWORD` | Password for the `upload` key alias | none |

```bash
gradle :app:bundleRelease
```

When you publish through Google Play, add the **Play App Signing SHA-1** from Play Console to your Firebase Android app too. Otherwise Google Sign-In won't work in builds installed from the Play Store.

> **Never commit** `google-services.json`, keystores (`*.jks`, `debug.keystore`) or `.env`. They're already listed in `.gitignore`.
