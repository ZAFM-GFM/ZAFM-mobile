# Changelog

All notable changes to **ZAFM Worship** are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Automated GitHub Actions CI workflow (`.github/workflows/android-ci.yml`) running unit/Robolectric tests and building debug APKs on pushes and pull requests.
- Automated tag-triggered release workflow (`.github/workflows/android-release.yml`) for `v*.*.*` tags with `SHA256SUMS.txt`, optional signed release APK/AAB builds, and categorized GitHub Releases.
- Release & version tagging guide in `docs/RELEASE.md` and project overview in `README.md`.

### Changed
- **Neumorphism & Motion Polish**: Cached native `Paint` instances in `neumorphicRaised` / `neumorphicCircleRaised` for smoother list scrolling, added spring press-scale feedback across sculpted cards, chips, icon buttons, and nav tabs, and refined recessed wells and active rim highlights.
- **Sanctuary Editorial Headers**: Replaced heavy photo/sticker canopy headers across Home, Hymns, Bible, Favourites, Programs, Settings, and Readers with calm, photo-free editorial headers harmonized with sculpted neumorphic controls and a spring-sliding segmented control.
- **Smooth Micro-Interactions**: Animated Daily Scripture pager indicators, bottom search dock focus border and result count badge, floating nav bar active underline, and Settings theme selector transitions.

## [1.0.0] - 2026-12-26

### Added
- **Offline Shona Hymnal**: Browse, search, filter, sort (Page # / A–Z), jump to page number, copy/share lyrics, and read hymns with adjustable font size, chorus highlighting, centered layout, and keep-screen-on options.
- **Bundled Offline Audio**: Built-in audio playback for hymns 25 and 38 with seek/rewind/forward controls.
- **Complete Dual-Language Holy Bible**: Full 66-book English KJV and ChiShona Bhaibheri Dzvene (Biblica® Open Shona Contemporary Bible™, CC BY-SA 4.0) with full-Bible search, chapter/verse picker, bookmarks, reading guide, auto-scroll, sleep timer, find-in-chapter, and App/Sepia/Night reading themes.
- **Favourites & History**: Persistent saved favourites with undo snackbar and recently sung carousel.
- **Programs & Settings**: Local church programs view (honest empty state awaiting published schedules), appearance themes (System / Soft Light / Forest Dark), and ministry info sheet.
- **Adaptive Design & Accessibility**: Edge-to-edge layout, floating auto-hiding navigation bar with peek restore and long-press shortcuts, `48.dp+` touch targets, TalkBack labels, and system reduced-motion support.
