# Contributing to ZAFM Hymns & Worship

Thank you for helping improve **ZAFM Hymns & Worship** for congregations and believers everywhere!

## How You Can Contribute

- **Bug reports** — Use the Bug Report issue template with device model, Android version, and steps to reproduce.
- **Feature suggestions** — Open a Feature Request issue before starting large architectural changes.
- **UI & accessibility polish** — All interactive controls must preserve `48.dp` minimum touch targets, meaningful `contentDescription` labels, and light/dark emerald & gold contrast.
- **Hymn / Scripture corrections** — Only submit church-approved, licensed, or verified public-domain text. Do **not** submit copyrighted hymns, audio recordings, or Bible translations without written authorization.

## Development Workflow

1. Fork the repository and create a branch from `main` (`feat/...`, `fix/...`, or `docs/...`).
2. Keep secrets out of Git. Copy `.env.example` to `.env` locally (or use AI Studio Secrets) for optional `SUPABASE_URL` / `SUPABASE_ANON_KEY`.
3. Follow MVVM + Repository conventions:
   - UI in `app/src/main/java/com/example/ui/`
   - Room entities, DAOs, and repositories in `app/src/main/java/com/example/data/`
   - Background audio (`MediaSessionService`) and offline downloads in `app/src/main/java/com/example/media/`
   - Programs reminders (`AlarmManager` + `BroadcastReceiver`) in `app/src/main/java/com/example/programs/`
4. Run verification before opening a pull request:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ./gradlew :app:assembleDebug
   ```
5. Open a pull request describing what changed, screenshots/previews if UI was modified, and test coverage added.

## Code Style

- Kotlin exclusively, formatted cleanly with idiomatic Jetpack Compose and Material 3.
- Use `StateFlow` / `collectAsStateWithLifecycle()` for reactive UI state.
- Assign `snake_case` `Modifier.testTag(...)` to interactive elements used in Compose UI tests.
- Keep unit and Robolectric tests pinned to `@Config(sdk = [36])` and avoid emulator-only Espresso tests unless explicitly requested.

## Community Standards

By participating, you agree to abide by our [Code of Conduct](CODE_OF_CONDUCT.md).
