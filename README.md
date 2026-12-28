# CHRONOS

**Your Calendar. Your Time. Your World.**

CHRONOS is an independent, privacy-focused Android calendar and date utility. It is built with Kotlin and Jetpack Compose and is designed to work offline with bundled calendar data and on-device storage.

## Project identity

- **Application:** CHRONOS
- **Developer:** SkyCo
- **Android application ID:** `chronos.skyco.online`
- **Platform:** Android 8.0 (API 26) and newer
- **Core operation:** Offline; no account or remote service required

## First development milestone

The implementation includes a local Bikram Sambat date-mapping engine, a dual-date dashboard, a month view, a date converter, age and date-difference calculators, and a saved English/Nepali language selector. The selector localizes the current screens, including calendar names and Nepali numerals. The calendar engine reads its bundled CSV table and refuses to calculate outside the data range.

## Calendar data and accuracy

The bundled table currently covers BS 1975–2083. It contains year-by-year Gregorian anchors, month lengths, evidence labels, source identifiers, and notes. BS 2081–2083 are marked as checked against published panchangs; other years are labelled consensus or disputed in the source dataset. CHRONOS preserves and displays this provenance rather than presenting all years as equally verified.

**BS 2100 is not yet supported.** The app will only extend its range when the corresponding year data has been sourced and checked. It will not extrapolate month lengths or fabricate dates.

See [Calendar data notes](docs/CALENDAR_DATA.md) and [third-party notices](THIRD_PARTY_NOTICES.md).

## Planned features

- Dual-calendar home dashboard
- Monthly calendar with BS and Gregorian dates
- BS ↔ AD conversion
- Complete localization of the integrated event catalogue and any remaining screens
- Festivals and public holidays with source/status labels
- Personal events, bookmarks, and local backup/restore
- Customisable Android home-screen widgets
- Light, dark, and AMOLED themes

## Build

Open the project in a recent Android Studio version with JDK 17, Android SDK Platform 37.0, and Android SDK Build Tools 36.0.0 installed. The project pins Android Gradle Plugin 9.5.0 and Gradle 9.6.0. The API 37.0 minor platform is selected explicitly in the Gradle compileSdk block and installed as `platforms;android-37.0` in CI.

To build from a machine with Gradle 9.6.0 installed:

```bash
gradle :app:assembleDebug
gradle :app:testDebugUnitTest
```

The debug APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

## Privacy

CHRONOS does not request internet, location, contacts, or account permissions in the initial app. Calendar data is bundled in the APK. Planned user-created data will be stored locally.

## Development status

This repository is under active development. A successful source commit or CI build is not a substitute for installation and testing on a real Android device or emulator. No production APK is claimed until that verification is completed.

The calculators accept Gregorian dates directly and convert Bikram Sambat inputs through the bundled year table. BS birthday anniversaries beyond that table are reported as unavailable rather than estimated.


The language preference is saved with Preferences DataStore. The source-labelled Events screen remains in draft PR #1 and needs localization when that feature is integrated.