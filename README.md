# ZAFM Worship 🙏

Native Android worship companion built with **Kotlin** and **Jetpack Compose** for **ZAFM Global Faith Ministries**.

[![Android CI](https://img.shields.io/github/actions/workflow/status/ZAFM-GFM/ZAFM-mobile/android-ci.yml?branch=main&label=CI)](https://github.com/ZAFM-GFM/ZAFM-mobile/actions/workflows/android-ci.yml)
[![Release](https://img.shields.io/github/actions/workflow/status/ZAFM-GFM/ZAFM-mobile/android-release.yml?branch=main&label=Release)](https://github.com/ZAFM-GFM/ZAFM-mobile/actions/workflows/android-release.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9-blueviolet.svg?logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.7-blue.svg)](https://developer.android.com/develop/ui/compose)
[![Supabase](https://img.shields.io/badge/Supabase-Enabled-green.svg?logo=supabase)](https://supabase.com/)

---

## 📱 Screenshots

<table>
  <tr>
    <td><b>ZAFM Worship — Home</b></td>
  </tr>
  <tr>
    <td><img src="./screenshots/zafm-worship-home.png" alt="ZAFM Worship Home Screen" width="300"/></td>
  </tr>
</table>

> More screenshots coming soon. Contributions welcome — see [CONTRIBUTING.md](./CONTRIBUTING.md).

---

## 🙌 About

**ZAFM Worship** is the official native Android worship companion for **ZAFM Global Faith Ministries**. It provides offline access to the Shona hymnal, bilingual Bible, bundled hymn audio, live church programs, worship resources, and personal reflection notes — all in a polished, accessible neumorphic UI.

A standalone **ZAFM Admin** app (`:admin` module) allows authorized administrators to manage programs, ministries, notices, and the Home Daily Word without any admin code shipping inside the worshipper client.

---

## ✨ Features

| Area | Feature |
|------|---------|
| **Hymnal** | Offline Shona hymnal with search, category filters, Page # / A–Z sorting, quick page jump, chorus highlighting, centered choir layout, lyric copy/share |
| **Audio** | Bundled offline MP3 playback (hymns 25 & 38) with scrub, rewind, forward controls |
| **Bible** | Full 66-book bilingual Bible — English (KJV, public domain) + ChiShona (*Biblica® Open Shona Contemporary Bible™*, CC BY-SA 4.0) with full-text search, bookmarks, reading guide, auto-scroll, sleep timer, find-in-chapter, App / Sepia / Night themes |
| **Programs** | Live church programs via Supabase with offline caching, calendar export, event bookmarks (read-only in worship app) |
| **Admin** | Standalone ZAFM Admin app with Supabase Auth, encrypted session, full CRUD for programs/ministries/notices/daily word |
| **Resources** | The Lord's Prayer (*Baba Wedu*), Ministry Foreword, 12 worship scripture notes, private per-hymn reflection notes (DataStore) |
| **Themes** | System, Soft Light, Forest Dark themes persisted via DataStore |
| **Accessibility** | `48.dp+` touch targets, TalkBack labels, reduced-motion support, edge-to-edge layout, floating auto-hiding nav bar |

---

## 🏗️ Modules

| Module | App Name | Application ID | Purpose |
|--------|----------|----------------|---------|
| `:app` | ZAFM Worship | `com.zafm.worship` | Read-only worshipper client (hymnal, audio, bilingual Bible, live programs) |
| `:admin` | ZAFM Admin | `com.zafm.admin` | Standalone admin console (Supabase Auth + encrypted session + full CRUD) |

---

## 🗄️ Supabase Setup (Programs & Admin)

1. Run `supabase/schema.sql` once in your Supabase Dashboard **SQL Editor** to create tables, triggers, and strict Row Level Security (RLS) policies.
2. Set `SUPABASE_URL` and `SUPABASE_ANON_KEY` in your environment secrets (never add the `service_role` key to any Android app).
3. Build and install the standalone **ZAFM Admin** app (`:admin`), create your staff account, and promote your email to admin:
   ```sql
   update public.profiles
   set role = 'admin'
   where lower(email) = lower('your-admin-email@example.com');
   ```

---

## 🚀 Quick Start

```bash
# Clone
git clone https://github.com/ZAFM-GFM/ZAFM-mobile.git
cd ZAFM-mobile

# Make gradlew executable
chmod +x gradlew

# Run unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build ZAFM Worship debug APK
./gradlew :app:assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# Build ZAFM Admin debug APK
./gradlew :admin:assembleDebug
# Output: admin/build/outputs/apk/debug/admin-debug.apk
```

---

## 🔄 CI/CD & Releases

| Workflow | Trigger | What it does |
|----------|---------|--------------|
| `android-ci.yml` | Push / PR | Runs unit & Robolectric tests, builds both debug APKs |
| `android-release.yml` | SemVer tag | Builds debug + signed release APKs/AABs, computes `SHA256SUMS.txt`, publishes GitHub Release |

**Tagging:**
```bash
git tag -a v1.0.0 -m "ZAFM Worship v1.0.0" && git push origin v1.0.0      # both apps
git tag -a admin-v1.0.0 -m "ZAFM Admin v1.0.0" && git push origin admin-v1.0.0   # admin only
git tag -a worship-v1.0.0 -m "ZAFM Worship v1.0.0" && git push origin worship-v1.0.0  # worship only
```

See [`docs/RELEASE.md`](./docs/RELEASE.md) for signing secrets, Supabase CI secrets, and full release instructions.

---

## 📂 Project Structure

```
ZAFM-mobile/
├── app/                          # ZAFM Worship (com.zafm.worship)
│   ├── src/main/java/com/example/
│   ├── src/main/res/
│   └── src/test/
├── admin/                        # ZAFM Admin (com.zafm.admin)
│   ├── src/main/java/com/zafm/admin/
│   └── src/main/res/
├── supabase/                     # SQL schema & migrations
│   ├── schema.sql
│   └── fix_permissions.sql
├── docs/
│   └── RELEASE.md
├── screenshots/
│   ├── zafm-logo.png
│   ├── zafm-worship-home.png
│   └── zafm-admin-icon.png
├── public/assets/aistudio/       # Original media assets (audio, PDF, icons)
├── .github/
│   ├── workflows/
│   ├── ISSUE_TEMPLATE/
│   └── PULL_REQUEST_TEMPLATE.md
├── CHANGELOG.md
├── CODE_OF_CONDUCT.md
├── CONTRIBUTING.md
├── SECURITY.md
└── README.md
```

---

## 🤝 Contributing

We welcome contributions! Please see our [Contributing Guide](./CONTRIBUTING.md) for details on how to submit bugs, feature requests, and pull requests.

## 📜 Code of Conduct

This project adheres to the [Contributor Covenant Code of Conduct](./CODE_OF_CONDUCT.md). By participating, you agree to uphold these standards. Please report unacceptable conduct to the project maintainers.

## 🔒 Security

Please review our [Security Policy](./SECURITY.md) before reporting any security vulnerabilities. Never disclose sensitive information (API keys, signing keystore passwords, service_role keys) in issues or pull requests.

## 📄 License

This project is licensed under the [MIT License](https://opensource.org/licenses/MIT). See the LICENSE file for details.

---

## 🙏 Acknowledgments

- **ZAFM Global Faith Ministries** — for the hymnal, worship resources, and ministry vision
- **Biblica®** — Open Shona Contemporary Bible™ (CC BY-SA 4.0)
- **Jetpack Compose** — modern Android UI toolkit
- **Supabase** — backend, auth, and realtime database
- **Kotlin** — programming language

---

**Built with ❤️ for ZAFM Global Faith Ministries**