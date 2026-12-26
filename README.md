# ZAFM Worship

Native Android worship companion built with **Kotlin** and **Jetpack Compose** for **ZAFM Global Faith Ministries**.

## Features

- **Offline Shona Hymnal**: Fast browsing, search, category filters, Page # / A–Z sorting, quick page jump, chorus highlighting, centered choir layout, and lyric copy/share.
- **Bundled Audio**: Offline MP3 playback for hymns 25 and 38 with scrub, rewind, and forward controls.
- **Full 66-Book Bilingual Bible**: English (KJV, public domain) and ChiShona (*Biblica® Open Shona Contemporary Bible™*, CC BY-SA 4.0) with full-text search, bookmarks, reading guide, auto-scroll, sleep timer, find-in-chapter, and App / Sepia / Night reading themes.
- **Neumorphic Editorial UI**: Airy photo-free editorial headers paired with soft sculpted neumorphic cards, recessed input wells, spring press-scale feedback, auto-hiding floating navigation bar, and full reduced-motion & `48.dp+` accessibility support.
- **Themes & Preferences**: System, Soft Light, and Forest Dark themes persisted locally via DataStore.

## Quick Commands

```bash
chmod +x gradlew
./gradlew :app:testDebugUnitTest   # Run unit & Robolectric tests
./gradlew :app:assembleDebug       # Build debug APK
```

## Releases & CI/CD

- **CI**: `.github/workflows/android-ci.yml` tests and builds the debug APK on pushes and pull requests.
- **Releases**: Pushing a SemVer tag (`git tag -a v1.0.0 -m "ZAFM Worship v1.0.0" && git push origin v1.0.0`) triggers `.github/workflows/android-release.yml` to build APKs (plus signed release APK/AAB when secrets are configured), compute SHA-256 checksums, and publish a GitHub Release using `CHANGELOG.md`.
- See [docs/RELEASE.md](docs/RELEASE.md) for signing secrets and full release instructions.
