# ZAFM Hymns Architecture & Data Guide

This document summarizes the technical architecture, persistence schema, audio playback service, and optional Supabase sync setup for **ZAFM Hymns & Worship**.

## 1. Architectural Pattern

- **UI Layer:** Jetpack Compose + Material 3 (`Compact` / `Medium` / `Expanded` aware, `48.dp` minimum touch targets, `enableEdgeToEdge()`, dark & light themes).
- **State Layer:** MVVM with `ViewModel`, `StateFlow`, `collectAsStateWithLifecycle()`, and sealed/immutable UI state classes.
- **Data Layer:** Single-source-of-truth repositories backed by **Room v2** (`ZafmDatabase`) and **DataStore Preferences** (`UserPreferencesRepository`).
- **Concurrency:** Kotlin Coroutines and `Flow` throughout.

## 2. Database Schema (`ZafmDatabase` v2)

`MIGRATION_1_2` preserves all existing hymn records, favorites, and recents while adding bilingual Bible and Church Programs tables.

| Module | Tables | Notes |
| --- | --- | --- |
| Digital Hymnal | `hymns`, `hymn_favorites`, `hymn_recents` | Seeded from `assets/hymns.json`; migrates legacy DataStore favorites/recents. |
| Bilingual Bible | `bible_verses`, `bible_bookmarks`, `bible_favorites`, `bible_history` | Every query is strictly scoped by `translation_code` (`en_kjv` or `sn_bhaibheri`) so translations never mix. |
| Church Programs | `church_programs` | Cached locally for offline access; `replaceFromSync` preserves user reminder preferences. |

## 3. Media3 Background Audio & Offline Downloads

- `HymnPlaybackService` extends `MediaSessionService` and manages `ExoPlayer`, audio focus, becoming-noisy pauses, and notification playback controls.
- `HymnMediaController` exposes reactive `HymnAudioState` via `StateFlow`.
- `HymnAudioDownloadManager` downloads remote audio strictly over **HTTPS**, writing to a `.part` temp file before atomic rename inside `filesDir/hymn_audio/`.
- Bundled church-provided MP3s play offline immediately via `asset:///`.

## 4. Optional Supabase Programs Schema (For Church Admins)

When enabling live church program sync via `.env` / CI secrets (`SUPABASE_URL` and `SUPABASE_ANON_KEY`), create a read-only public table using Row Level Security (RLS):

```sql
create table public.church_programs (
  id text primary key,
  title text not null,
  description text not null default '',
  category text not null default 'General',
  ministry text not null default '',
  venue text not null default '',
  starts_at_millis bigint not null,
  ends_at_millis bigint not null,
  updated_at_millis bigint not null,
  is_published boolean not null default true
);

alter table public.church_programs enable row level security;

create policy "Public can read published programs"
  on public.church_programs
  for select
  using (is_published = true);
```

Write access should stay restricted to authorized church administrators via Supabase Dashboard or authenticated admin roles.

## 5. Local Reminders

`ProgramReminderScheduler` schedules exact/inexact alarms through `AlarmManager` (behind a testable `AlarmBackend` interface) and fires `ProgramReminderReceiver` (`exported="false"`) to display a notification when `POST_NOTIFICATIONS` is granted.

## 6. Testing Strategy

All automated tests run locally on the JVM using **JUnit 4**, **Coroutines Test**, and **Robolectric (`@Config(sdk = [36])`)** — no emulator or ADB required:

- `HomeViewModelTest` & `HomeDashboardTest`
- `HymnRoomRepositoryTest` & `HymnalPlaybackAndOfflineTest`
- `BibleModuleTest`
- `ProgramsModuleTest`
- `ExampleUnitTest` & `ExampleRobolectricTest`
