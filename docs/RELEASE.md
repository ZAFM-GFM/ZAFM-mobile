# Release, APK Build & CI/CD Guide

This guide covers building both **ZAFM Worship** (`:app`) and standalone **ZAFM Admin** (`:admin`) APKs locally, cutting versioned releases with Git tags, and enabling signed release APK/AAB builds in GitHub Actions.

## 1. Build APKs Locally

Make sure JDK 21 is active and Android SDK licenses are accepted.

```bash
# Ensure Gradle wrapper is executable
chmod +x gradlew

# Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build installable Debug APKs for both apps
./gradlew :app:assembleDebug :admin:assembleDebug
```

Output paths:
- **ZAFM Worship** debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- **ZAFM Admin** debug APK: `admin/build/outputs/apk/debug/admin-debug.apk`

> **Debug keystore in CI**: `debug.keystore` is gitignored, while `debug.keystore.base64` is stored in the repository root. Both GitHub Actions workflows automatically decode `debug.keystore.base64` into `debug.keystore` before invoking Gradle.

### Build Signed Release APKs / AABs Locally

Both `app/build.gradle.kts` and `admin/build.gradle.kts` read signing credentials from environment variables (`keyAlias` is `upload`):

```bash
export KEYSTORE_PATH="/path/to/my-upload-key.jks"
export STORE_PASSWORD="your-store-password"
export KEY_PASSWORD="your-key-password"

./gradlew :app:assembleRelease :app:bundleRelease :admin:assembleRelease :admin:bundleRelease
```

Output paths:
- **ZAFM Worship**: `app/build/outputs/apk/release/app-release.apk`, `app/build/outputs/bundle/release/app-release.aab`
- **ZAFM Admin**: `admin/build/outputs/apk/release/admin-release.apk`, `admin/build/outputs/bundle/release/admin-release.aab`

Never commit `.jks`, `.keystore`, or `.env` files to Git.

## 2. GitHub Actions Workflows

| Workflow | Trigger | Outputs |
|---|---|---|
| `.github/workflows/android-ci.yml` | Push / PR to `main` or `master`, manual dispatch | Runs `:app:testDebugUnitTest`, builds `:app:assembleDebug` & `:admin:assembleDebug`, uploads `zafm-worship-debug-apk`, `zafm-admin-debug-apk`, & test reports |
| `.github/workflows/android-release.yml` | Tags `v*.*.*`, `admin-v*.*.*`, `worship-v*.*.*`, or manual dispatch | Builds debug APKs (and signed release APKs/AABs when signing secrets exist), uploads Actions artifacts, creates `SHA256SUMS.txt`, and publishes a GitHub Release with notes from `CHANGELOG.md` |

## 3. Configure GitHub Secrets

In your GitHub repository go to **Settings → Secrets and variables → Actions → New repository secret**:

### Required for Signed Release APKs / AABs (optional — debug APKs still publish without them)

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | Base64-encoded contents of your upload keystore (`base64 -w 0 my-upload-key.jks` on Linux, or `base64 -i my-upload-key.jks \| tr -d '\n'` on macOS) |
| `STORE_PASSWORD` | Keystore password |
| `KEY_PASSWORD` | Upload key password (key alias must be `upload` to match both `build.gradle.kts` files) |

### Optional for Live Supabase Configuration in CI/Release Builds

| Secret | Value |
|---|---|
| `SUPABASE_URL` | Your Supabase project URL (`https://<project-ref>.supabase.co`) |
| `SUPABASE_ANON_KEY` | Your Supabase public anon/publishable key (never use `service_role`) |

## 4. Tagging & Cutting a Release

1. Update `versionCode` (increment integer) and `versionName` (e.g. `"1.1.0"`) in `app/build.gradle.kts` and/or `admin/build.gradle.kts`.
2. Move items from `## [Unreleased]` to a new `## [1.1.0] - YYYY-MM-DD` section in `CHANGELOG.md`.
3. Commit and push your changes to `main`:
   ```bash
   git add app/build.gradle.kts admin/build.gradle.kts CHANGELOG.md
   git commit -m "chore(release): v1.1.0"
   git push origin main
   ```
4. Push an annotated SemVer tag:
   ```bash
   # Release BOTH ZAFM Worship & ZAFM Admin APKs/AABs
   git tag -a v1.1.0 -m "ZAFM Worship & Admin v1.1.0"
   git push origin v1.1.0

   # Or release only ZAFM Admin
   git tag -a admin-v1.1.0 -m "ZAFM Admin v1.1.0"
   git push origin admin-v1.1.0

   # Or release only ZAFM Worship
   git tag -a worship-v1.1.0 -m "ZAFM Worship v1.1.0"
   git push origin worship-v1.1.0
   ```
5. GitHub Actions automatically builds the selected APK(s), generates `SHA256SUMS.txt`, pulls the matching section from `CHANGELOG.md`, uploads workflow artifacts, and publishes the GitHub Release.
