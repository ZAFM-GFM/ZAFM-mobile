<p align="center">
  <img src="docs/assets/zafm_logo_web.png" alt="ZAFM Global Faith Ministries Logo" width="112" />
</p>

<h1 align="center">ZAFM Hymns &amp; Worship</h1>

<p align="center">
  <strong>ZAFM Global Faith Ministries — Faith Moves Mountains.</strong><br />
  Open-source native Android worship app built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, Media3 ExoPlayer, and optional Supabase sync.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-0E4F31?style=flat-square&logo=android" alt="Platform Android API 24+" />
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-146B42?style=flat-square&logo=kotlin" alt="Kotlin Jetpack Compose" />
  <img src="https://img.shields.io/badge/Material-3-D4A12A?style=flat-square" alt="Material 3" />
  <img src="https://img.shields.io/badge/Tests-35%20passing%20(JVM%2FRobolectric)-1B8754?style=flat-square" alt="35 passing unit and Robolectric tests" />
  <img src="https://img.shields.io/badge/License-MIT%20(code)-0B3A24?style=flat-square" alt="MIT License" />
</p>

---

## Overview

**ZAFM Hymns** brings together a Shona digital hymnal with offline & background audio, a bilingual English/Shona scripture reader with strictly separated translation datasets, and church program tracking with local notification reminders — all wrapped in an emerald-green and gold Material 3 experience.

> **Open-source documentation & live site:** See [`docs/index.html`](docs/index.html) (ready to deploy directly via GitHub Pages using `.github/workflows/pages.yml`).

---

## Screen Showcase &amp; Previews

> **Note:** These are freshly generated **UI Design Previews** representing the ZAFM Hymns emerald-and-gold Material 3 design system across every core screen.

<p align="center">
  <img src="docs/screenshots/zafm_all_screens_showcase.jpg" alt="ZAFM Hymns 8-Screen UI Design Showcase" width="100%" />
</p>

| 01 · Splash Screen | 02 · Home Dashboard | 03 · Hymns Library | 04 · Hymn Reader &amp; Audio |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/01_splash.jpg" alt="Splash screen UI design" width="190" /> | <img src="docs/screenshots/02_home.jpg" alt="Home dashboard UI design" width="190" /> | <img src="docs/screenshots/03_hymns.jpg" alt="Hymns library UI design" width="190" /> | <img src="docs/screenshots/04_hymn_reader.jpg" alt="Hymn reader and audio player UI design" width="190" /> |

| 05 · Bilingual Bible | 06 · Programs &amp; Events | 07 · Saved &amp; Offline | 08 · More &amp; Settings |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/05_bible.jpg" alt="Bilingual Bible reader UI design" width="190" /> | <img src="docs/screenshots/06_programs.jpg" alt="Church programs and events UI design" width="190" /> | <img src="docs/screenshots/07_favorites_offline.jpg" alt="Favorites and offline downloads UI design" width="190" /> | <img src="docs/screenshots/08_settings_more.jpg" alt="Settings and more UI design" width="190" /> |

---

## Core Features

- **Home Dashboard** — ZAFM branding & greeting, daily Bible verse card, quick-access navigation cards (Hymns, Bible, Programs, Favorites), recently played hymns, church program preview, and loading/empty/error states.
- **Digital Hymnal & Reader** — Search by title, hymn number, or lyrics; filter across *Praise*, *Worship*, *Thanksgiving*, *Prayer*, *Revival*, and *Audio*; favorites, recents, adjustable reader typography, chorus highlight, and prev/next navigation.
- **Media3 Background Audio & Offline Downloads** — `MediaSessionService` + `ExoPlayer` with notification controls, persistent mini-player bar, audio focus handling, bundled offline tracks, and atomic HTTPS-only downloads to app-internal storage.
- **Bilingual Bible (`EN · KJV` / `SN · Bhaibheri`)** — 66-book OT/NT canon with separate translation datasets (never mixed), verse search, bookmarks, favourites, reading history, daily verse, DataStore font/line-spacing preferences, and honest unbundled chapter notices.
- **Church Programs & Reminders** — *Upcoming*, *Ongoing*, and *Past* filters, calendar date strip, ministry/category filters, Room caching, optional Supabase REST sync, and `AlarmManager` notification reminders (`POST_NOTIFICATIONS`).
- **Accessibility & Adaptive Design** — Material 3 light & dark themes, edge-to-edge layout, `48.dp` minimum touch targets, semantic `contentDescription`s, and `snake_case` `testTag`s across interactive controls.

---

## Tech Stack

| Category | Libraries & Tools |
| --- | --- |
| Language & UI | Kotlin, Jetpack Compose, Material 3 |
| Architecture | MVVM, `ViewModel`, `StateFlow`, Kotlin Coroutines & Flow |
| Persistence | Room `2.7.0` (database v2 with `MIGRATION_1_2`) + Jetpack DataStore |
| Media Playback | AndroidX Media3 `1.11.2` (`ExoPlayer`, `MediaSessionService`) |
| Optional Sync | Supabase REST API over HTTPS (`BuildConfig` env-injected) |
| Testing | JUnit 4, Coroutines Test, Compose UI Test, Robolectric (`@Config(sdk = [36])`) |
| CI / Pages | GitHub Actions (`android-ci.yml` & `pages.yml`) |

---

## Project Structure

```text
.
├── .github/
│   ├── ISSUE_TEMPLATE/        # Bug report & feature request templates
│   ├── PULL_REQUEST_TEMPLATE.md
│   └── workflows/             # Android CI & GitHub Pages deployment
├── app/
│   └── src/
│       ├── main/
│       │   ├── assets/        # hymns.json, bible_en_kjv.json, bible_sn_bhaibheri.json
│       │   └── java/com/example/
│       │       ├── bible/     # BibleViewModel
│       │       ├── data/      # Room v2 (local/, bible/, programs/) & DataStore
│       │       ├── media/     # Media3 service, controller & offline downloader
│       │       ├── model/     # Hymn models
│       │       ├── programs/  # Reminder receiver, scheduler & ViewModel
│       │       └── ui/        # Theme, components & Compose screens
│       └── test/java/com/example/
│           ├── BibleModuleTest.kt
│           ├── HomeDashboardTest.kt
│           ├── HomeViewModelTest.kt
│           ├── HymnRoomRepositoryTest.kt
│           ├── HymnalPlaybackAndOfflineTest.kt
│           └── ProgramsModuleTest.kt
├── docs/                      # GitHub Pages website, previews, architecture & licensing
├── CHANGELOG.md
├── CODE_OF_CONDUCT.md
├── CONTRIBUTING.md
├── LICENSE
├── README.md
└── SECURITY.md
```

---

## Getting Started

The app builds and passes all tests **with no API keys required**.

### Prerequisites

- JDK 21 (or Android Studio compatible JDK)
- Android SDK matching `compileSdk = 37` / `minSdk = 24`

### Build & Run Tests

```bash
# Clone the repository
git clone https://github.com/<your-org>/<repo-name>.git
cd <repo-name>

# Run all 35 unit & Robolectric tests (no emulator needed)
./gradlew :app:testDebugUnitTest

# Assemble debug APK
./gradlew :app:assembleDebug
```

### Optional: Supabase Sync for Church Programs

Never hardcode API keys or commit `.env`. To connect live church programs from an authorized Supabase project:

1. Copy `.env.example` to `.env` (or configure secrets in the **AI Studio Secrets panel** / GitHub Actions Secrets).
2. Add your values:

```env
SUPABASE_URL=https://YOUR_PROJECT.supabase.co
SUPABASE_ANON_KEY=YOUR_PUBLIC_ANON_KEY
```

3. See the SQL schema & Row Level Security policy in [`docs/architecture.md`](docs/architecture.md#4-optional-supabase-programs-schema-for-church-admins).

Without these values, the app compiles cleanly and runs the Programs module in offline/local cache mode.

### Enabling GitHub Pages

1. Push this repository to GitHub (branch `main`).
2. Open **Settings → Pages**.
3. Under **Build and deployment**, select **GitHub Actions** as the source.
4. The workflow `.github/workflows/pages.yml` automatically deploys `docs/` on every push to `main`.

---

## Documentation

- [GitHub Pages Site (`docs/index.html`)](docs/index.html)
- [Architecture & Data Guide (`docs/architecture.md`)](docs/architecture.md)
- [Content & Media Licensing Policy (`docs/content-licensing.md`)](docs/content-licensing.md)
- [Changelog (`CHANGELOG.md`)](CHANGELOG.md)
- [Contributing Guide (`CONTRIBUTING.md`)](CONTRIBUTING.md)
- [Code of Conduct (`CODE_OF_CONDUCT.md`)](CODE_OF_CONDUCT.md)
- [Security Policy (`SECURITY.md`)](SECURITY.md)

---

## Content & Licensing

- **Source Code:** Licensed under the [MIT License](LICENSE).
- **Hymns, Audio, Branding & Scripture:** Covered separately under [`docs/content-licensing.md`](docs/content-licensing.md). Please do not submit unauthorized copyrighted lyrics, Bible translations, or fabricated official church schedules in pull requests.
