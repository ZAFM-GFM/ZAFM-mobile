# Content & Media Licensing Policy

**ZAFM Hymns & Worship** separates open-source **software** licensing from **worship content** licensing.

## 1. Software Source Code

All Kotlin, Jetpack Compose, Gradle, documentation, and GitHub Actions source files are licensed under the **MIT License** (see [`LICENSE`](../LICENSE)).

## 2. Shona Hymns & Audio Recordings

- Bundled hymn lyrics and church audio recordings (such as *Mweya Mutsvene* and *Matakura Kuipa Jesu*) are provided by or attributed to **ZAFM Global Faith Ministries** and their respective rights holders.
- They are **not** relicensed under MIT simply by appearing in this repository.
- External forks or redistribution of ministry branding, logo assets, or audio recordings require written permission from ZAFM Global Faith Ministries.

## 3. Bible Translations

- **English (KJV):** Public domain excerpts bundled in `app/src/main/assets/bible_en_kjv.json`.
- **Shona (Bhaibheri):** Treated as a strictly separate dataset in `app/src/main/assets/bible_sn_bhaibheri.json`. Only verified, authorized excerpts are included until formal distribution licensing for a full Shona translation is confirmed.
- Book, chapter, and verse numbering remain strictly separated per translation so texts are never mixed.

## 4. Church Programs & Schedules

- Official church schedules, venues, and announcements must come from authorized church administrators (e.g., via the optional Supabase table).
- The app intentionally shows honest empty/offline states rather than fabricating official church events.

## 5. Reporting Rights Concerns

If you believe any text, audio recording, or image in this repository infringes copyright or lacks authorization, please open a GitHub issue labeled `licensing` or contact the maintainers via `SECURITY.md` instructions.
