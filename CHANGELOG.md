# Changelog

All notable changes to **ZAFM Hymns & Worship** are documented in this file.

## [1.0.0] - 2026-12-25

### Added
- **Home Dashboard:** ZAFM branding and greeting, notifications sheet, featured worship banner, daily Bible verse, four quick-access cards (Hymns, Bible, Programs, Favourites), today's program slot, recently played hymns, devotional preview, and consistent 5-tab navigation.
- **Digital Hymnal (Room + Media3):** 88 bundled Shona hymns (pages 1–49), search by title/page number/lyrics, categories (`All`, `Audio`, `Praise`, `Worship`, `Thanksgiving`, `Prayer`, `Revival`), swipeable hymn reader with `Lyrics | Info | Notes`, favourites, recently played history, Media3 `ExoPlayer` + `MediaSessionService` background playback with notification controls, mini now-playing bar, online/offline awareness, and real HTTPS offline audio download manager.
- **Bilingual Bible Module:** Strictly separated English (`KJV` public-domain excerpts) and Shona (`Bhaibheri` verified hymn-book excerpt) datasets, full 66-book OT/NT canon with exact chapter counts, distraction-free serif reader, verse-by-verse search, bookmarks with notes, favourites, reading history, daily verse, and DataStore typography settings.
- **Church Programs Module:** Upcoming / Ongoing / Past classification, calendar-style date strip, ministry & category filters, Room offline caching preserving local reminder state, authorized Supabase REST synchronization (`BuildConfig` via `.env` / Secrets), program details sheet, and Android `AlarmManager` notification reminders.
- **Open-Source & GitHub Pages:** MIT license, contribution guidelines, Code of Conduct, Security policy, GitHub Actions CI & Pages workflows, and documentation site in `docs/`.
- **Automated Verification:** JVM unit tests and Robolectric Compose UI tests across Home, Hymnal, Media3/offline downloads, Bible, and Church Programs.
