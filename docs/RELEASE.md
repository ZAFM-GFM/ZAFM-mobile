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
| `.github/workflows/android-ci.yml` | Pull requests to `main`/`master`, manual dispatch | Runs `:app:testDebugUnitTest`, builds `:app:assembleDebug` & `:admin:assembleDebug`, uploads `zafm-worship-debug-apk`, `zafm-admin-debug-apk`, & test reports |
| `.github/workflows/android-release.yml` | **Every push to `main`/`master`**, manual tags (`v*.*.*`, `worship-v*.*.*`, `admin-v*.*.*`), or manual dispatch | Runs tests, automatically computes the next SemVer version, builds APKs for **both** apps (plus signed release APKs/AABs when signing secrets exist), pushes git tags (`vX.Y.Z`, `worship-vX.Y.Z`, `admin-vX.Y.Z`), generates `SHA256SUMS.txt`, uploads Actions artifacts, and publishes GitHub Releases for **ZAFM Worship**, **ZAFM Admin**, and the combined release |

## 3. Configure GitHub Permissions & Secrets

### Workflow Permissions (Required for Automatic Tagging & Releases)

In your GitHub repository go to **Settings → Actions → General → Workflow permissions** and select:
- **Read and write permissions**

### Secrets

In your GitHub repository go to **Settings → Secrets and variables → Actions → New repository secret**:

#### Optional: Signed Release APKs / AABs (debug APKs still publish automatically without them)

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | Base64-encoded contents of your upload keystore (`base64 -w 0 my-upload-key.jks` on Linux, or `base64 -i my-upload-key.jks \| tr -d '\n'` on macOS) |
| `STORE_PASSWORD` | Keystore password |
| `KEY_PASSWORD` | Upload key password (key alias must be `upload` to match both `build.gradle.kts` files) |

#### Optional: Live Supabase Configuration in CI/Release Builds

| Secret | Value |
|---|---|
| `SUPABASE_URL` | Your Supabase project URL (`https://<project-ref>.supabase.co`) |
| `SUPABASE_ANON_KEY` | Your Supabase public anon/publishable key (never use `service_role`) |

#### Optional: Custom Debug Keystore

| Secret | Value |
|---|---|
| `DEBUG_KEYSTORE_BASE64` | Only needed if `debug.keystore.base64` is removed from the repo; otherwise the workflow decodes `debug.keystore.base64` automatically (or falls back to a temporary debug keystore) |

## 4. Automatic Releases, Tags & Manual Overrides

### Automatic (Default — Zero Manual Steps)

Every push to `main` or `master` automatically:
1. Runs unit & Robolectric tests (`:app:testDebugUnitTest`).
2. Computes the next SemVer version (starts at `1.0.0` if no release tags exist yet):
   - Commit contains `BREAKING CHANGE` or `feat!:`/`fix!:` → **major** bump
   - Commit starts with `feat:` or `feat(...):` → **minor** bump
   - All other commits → **patch** bump
3. Builds both **ZAFM Worship** (`:app`) and **ZAFM Admin** (`:admin`) APKs (plus signed release APKs & AABs once signing secrets are added).
4. Creates and pushes three annotated tags (only after tests & builds succeed):
   - `vX.Y.Z` — Combined release (**Latest**) with both APKs + `SHA256SUMS.txt`
   - `worship-vX.Y.Z` — **ZAFM Worship** client app release + `SHA256SUMS.txt`
   - `admin-vX.Y.Z` — **ZAFM Admin** console release + `SHA256SUMS.txt`
5. Publishes all three GitHub Releases with notes from `CHANGELOG.md` (or recent commit messages automatically).

To skip an automatic release for a specific commit, include `[skip release]` (or `[skip ci]`) in the commit message. Already-tagged commits are automatically skipped to avoid duplicate releases.

### Manual Dispatch & Explicit Tags (Optional Override)

- Run **Actions → Android Release → Run workflow** to choose a specific `bump` (`auto`, `patch`, `minor`, `major`), `target` (`both`, `worship`, `admin`), or an explicit `tag_name`.
- Or push a manual SemVer tag directly:
  ```bash
  # Combined release (both apps)
  git tag -a v1.1.0 -m "ZAFM Worship & Admin v1.1.0"
  git push origin v1.1.0

  # Client app only
  git tag -a worship-v1.1.0 -m "ZAFM Worship v1.1.0"
  git push origin worship-v1.1.0

  # Admin app only
  git tag -a admin-v1.1.0 -m "ZAFM Admin v1.1.0"
  git push origin admin-v1.1.0
  ```

## 5. In-App Automatic Updates (Worship & Admin)

Both **ZAFM Worship** (`:app`) and **ZAFM Admin** (`:admin`) check GitHub Releases automatically on launch and include manual update controls:
- **ZAFM Worship**: **Settings → App Updates**
- **ZAFM Admin**: **Studio → System & Account → App Updates**

During GitHub Actions builds, the workflows automatically inject:
- `UPDATE_GITHUB_REPO` (`owner/repo` from `github.repository`)
- `APP_VERSION_NAME` (the release SemVer, e.g. `1.0.1`)
- `APP_VERSION_CODE` (monotonically increasing commit count)

When a newer release exists, users are prompted with release notes, APK size, a live download progress bar, automatic SHA-256 verification against `SHA256SUMS.txt`, and a one-tap **Install Now** prompt (guiding them to enable *Install unknown apps* if Android requires it first).

