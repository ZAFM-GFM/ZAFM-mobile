# Security Policy

## Reporting a Vulnerability

If you discover a security vulnerability in **ZAFM Hymns & Worship** (such as credential exposure, unsafe file handling, or insecure network traffic), please do **not** open a public issue with exploit details.

Instead, report it privately via GitHub Security Advisories (`Security` tab -> `Report a vulnerability`) or contact the repository maintainers directly.

## Security Practices in This Project

- **No hardcoded secrets:** Optional Supabase credentials are injected strictly at build time through `BuildConfig` via `.env` / AI Studio Secrets.
- **HTTPS enforcement:** Both `HymnAudioDownloadManager` and `SupabaseProgramsDataSource` reject non-`https://` URLs.
- **Least-privilege permissions:** Only `INTERNET`, `ACCESS_NETWORK_STATE`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, and `POST_NOTIFICATIONS` are declared.
- **Non-exported receiver:** `ProgramReminderReceiver` sets `android:exported="false"`.
- **Parameterized SQL:** All Room DAO queries use bound parameters (`:query`, `:category`, `:translationCode`).
