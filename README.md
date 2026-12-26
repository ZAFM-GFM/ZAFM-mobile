# ZAFM Worship

Native Android worship companion built with **Kotlin** and **Jetpack Compose** for **ZAFM Global Faith Ministries**.

## Features

- **Offline Shona Hymnal**: Fast browsing, search, category filters, Page # / A–Z sorting, quick page jump, chorus highlighting, centered choir layout, and lyric copy/share.
- **Bundled Audio**: Offline MP3 playback for hymns 25 and 38 with scrub, rewind, and forward controls.
- **Full 66-Book Bilingual Bible**: English (KJV, public domain) and ChiShona (*Biblica® Open Shona Contemporary Bible™*, CC BY-SA 4.0) with full-text search, bookmarks, reading guide, auto-scroll, sleep timer, find-in-chapter, and App / Sepia / Night reading themes.
- **Neumorphic Editorial UI**: Airy photo-free editorial headers paired with soft sculpted neumorphic cards, recessed input wells, spring press-scale feedback, auto-hiding floating navigation bar, and full reduced-motion & `48.dp+` accessibility support.
- **Live Church Programs (Supabase, Read-Only)**: Sync published church services, events, announcements, ministry departments, and the Home Daily Scripture from Supabase with automatic offline caching, calendar export, and event bookmarks.
- **Standalone Admin App (`:admin`)**: A completely separate Android application (`com.zafm.admin`) for authorized ZAFM administrators to create, publish, feature, and manage programs, notices, ministries, and the Home Daily Word—zero admin code or write paths ship inside the worshipper client app (`:app`).
- **Worship Resources & Personal Notes**: Access The Lord's Prayer (*Baba Wedu*), Ministry Foreword, all 12 worship scripture notes, and private per-hymn reflection notes persisted via DataStore.
- **Themes & Preferences**: System, Soft Light, and Forest Dark themes persisted locally via DataStore.

## Modules

| Module | App Name | Application ID | Purpose |
| --- | --- | --- | --- |
| `:app` | ZAFM Worship | `com.zafm.worship` | Read-only worshipper client (hymnal, audio, bilingual Bible, live published programs) |
| `:admin` | ZAFM Admin | `com.zafm.admin` | Standalone admin console (Supabase Auth + encrypted session + full CRUD) |

## Supabase Setup (Programs & Standalone Admin App)

1. Run `supabase/schema.sql` once in your Supabase Dashboard **SQL Editor** to create the tables, triggers, and strict Row Level Security (RLS) policies.
2. Set `SUPABASE_URL` and `SUPABASE_ANON_KEY` in the **AI Studio Secrets panel** (never add the `service_role` key to any Android app).
3. Build and install the standalone **ZAFM Admin** app (`:admin`), create your staff account, and promote your email to admin in Supabase SQL Editor:
   ```sql
   update public.profiles
   set role = 'admin'
   where lower(email) = lower('your-admin-email@example.com');
   ```

## Quick Commands

```bash
chmod +x gradlew
./gradlew :app:testDebugUnitTest   # Run unit & Robolectric tests
./gradlew :app:assembleDebug       # Build ZAFM Worship client APK (app/build/outputs/apk/debug/app-debug.apk)
./gradlew :admin:assembleDebug     # Build standalone ZAFM Admin APK (admin/build/outputs/apk/debug/admin-debug.apk)
```

## Releases & CI/CD

- **CI**: `.github/workflows/android-ci.yml` tests and builds both debug APKs (`zafm-worship-debug-apk` and `zafm-admin-debug-apk`) on pushes and pull requests.
- **Releases**: Pushing a SemVer tag (`v1.0.0` for both apps, `admin-v1.0.0` for **ZAFM Admin**, or `worship-v1.0.0` for **ZAFM Worship**) triggers `.github/workflows/android-release.yml` to build debug APKs (plus signed release APKs/AABs when signing secrets are configured), compute `SHA256SUMS.txt`, upload workflow artifacts, and publish a GitHub Release using `CHANGELOG.md`.
- See [docs/RELEASE.md](docs/RELEASE.md) for signing secrets, Supabase CI secrets, and full release instructions.
