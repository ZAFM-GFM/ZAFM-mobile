# Release, APK Build & CI/CD Guide

This guide covers building **ZAFM Worship** APKs locally, cutting versioned releases with Git tags, and enabling signed release APK/AAB builds in GitHub Actions.

## 1. Build APKs Locally

Make sure JDK 21 is active and Android SDK licenses are accepted.

```bash
# Ensure Gradle wrapper is executable
chmod +x gradlew

# Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build installable Debug APK
./gradlew :app:assembleDebug
```

Output path:
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

> **Debug keystore in CI**: `debug.keystore` is gitignored, while `debug.keystore.base64` is stored in the repository root. Both GitHub Actions workflows automatically decode `debug.keystore.base64` into `debug.keystore` before invoking Gradle.

### Build a Signed Release APK / AAB Locally

`app/build.gradle.kts` reads signing credentials from environment variables (`keyAlias` is `upload`):

```bash
export KEYSTORE_PATH="/path/to/my-upload-key.jks"
export STORE_PASSWORD="your-store-password"
export KEY_PASSWORD="your-key-password"

./gradlew :app:assembleRelease :app:bundleRelease
```

Output paths:
- Release APK: `app/build/outputs/apk/release/app-release.apk`
- Play Store App Bundle: `app/build/outputs/bundle/release/app-release.aab`

Never commit `.jks`, `.keystore`, or `.env` files to Git.

## 2. GitHub Actions Workflows

| Workflow | Trigger | Outputs |
|---|---|---|
| `.github/workflows/android-ci.yml` | Push / PR to `main` or `master`, manual dispatch | Runs `:app:testDebugUnitTest`, builds `:app:assembleDebug`, uploads `zafm-worship-debug-apk` & test reports |
| `.github/workflows/android-release.yml` | Git tag matching `v*.*.*`, manual dispatch | Runs tests, builds debug APK (and signed release APK/AAB when secrets exist), creates `SHA256SUMS.txt`, publishes GitHub Release with notes from `CHANGELOG.md` |

## 3. Configure GitHub Secrets for Signed Releases

In your GitHub repository go to **Settings → Secrets and variables → Actions → New repository secret** and add:

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | Base64-encoded contents of your upload keystore (`base64 -w 0 my-upload-key.jks` on Linux, or `base64 -i my-upload-key.jks \| tr -d '\n'` on macOS) |
| `STORE_PASSWORD` | Keystore password |
| `KEY_PASSWORD` | Upload key password (key alias must be `upload` to match `app/build.gradle.kts`) |

If these secrets are not yet configured, the release workflow still succeeds safely and publishes the installable debug APK with a notice.

## 4. Tagging & Cutting a Release

1. Update `versionCode` (increment integer) and `versionName` (e.g. `"1.1.0"`) in `app/build.gradle.kts`.
2. Move items from `## [Unreleased]` to a new `## [1.1.0] - YYYY-MM-DD` section in `CHANGELOG.md`.
3. Commit your changes to `main`:
   ```bash
   git add app/build.gradle.kts CHANGELOG.md
   git commit -m "chore(release): v1.1.0"
   git push origin main
   ```
4. Create and push an annotated SemVer tag:
   ```bash
   git tag -a v1.1.0 -m "ZAFM Worship v1.1.0"
   git push origin v1.1.0
   ```
5. GitHub Actions automatically builds the APK(s), generates `SHA256SUMS.txt`, pulls the matching section from `CHANGELOG.md`, and publishes the GitHub Release.
