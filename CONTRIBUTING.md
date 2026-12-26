# Contributing to ZAFM Worship

Thank you for your interest in contributing to **ZAFM Worship**! We welcome
bug reports, feature suggestions, documentation improvements, and pull requests.

Please read this guide before contributing.

---

## 📋 Table of Contents

- [Getting Started](#getting-started)
- [Reporting Bugs](#reporting-bugs)
- [Suggesting Features](#suggesting-features)
- [Pull Request Process](#pull-request-process)
- [Coding Standards](#coding-standards)
- [License](#license)

---

## 🏁 Getting Started

1. **Fork the repository** on GitHub.
2. **Clone your fork:**
   ```bash
   git clone https://github.com/YOUR-USERNAME/ZAFM-mobile.git
   cd ZAFM-mobile
   ```
3. **Create a branch:**
   ```bash
   git checkout -b feature/your-feature-name
   # or
   git checkout -b fix/your-fix-name
   ```
4. **Make your changes** and test them locally:
   ```bash
   chmod +x gradlew
   ./gradlew :app:testDebugUnitTest   # worship app tests
   ./gradlew :admin:testDebugUnitTest # admin app tests
   ./gradlew :app:assembleDebug       # build worship APK
   ./gradlew :admin:assembleDebug     # build admin APK
   ```
5. **Commit your changes** with a clear message:
   ```bash
   git add -A
   git commit -m "feat: add your feature description"
   ```
6. **Push to your fork:**
   ```bash
   git push origin feature/your-feature-name
   ```
7. **Open a Pull Request** against the `main` branch of `ZAFM-GFM/ZAFM-mobile`.

---

## 🐛 Reporting Bugs

Use the [Bug Report template](./.github/ISSUE_TEMPLATE/bug_report.md). Include:

* A clear, descriptive title
* Steps to reproduce the issue
* Expected vs. actual behavior
* Device model and Android version
* Screenshots or logs (if applicable)
* Your `ZAFM Worship` app version

---

## 💡 Suggesting Features

Use the [Feature Request template](./.github/ISSUE_TEMPLATE/feature_request.md). Describe:

* The problem your feature solves
* The proposed solution
* Alternatives you considered
* Any design or UI considerations

---

## 🔀 Pull Request Process

1. Ensure your branch is up to date with `main`.
2. Run the full test suite and confirm all tests pass.
3. Update the [CHANGELOG.md](./CHANGELOG.md) if your change is user-facing.
4. Update documentation (`README.md`, `docs/`) if needed.
5. Open the PR and link any related issues.
6. A maintainer will review your PR. Be prepared to make changes based on feedback.

**PR naming convention:** `type(scope): short description`

Examples:
* `feat(app): add hymn search filter`
* `fix(admin): resolve Supabase session expiry`
* `docs(readme): add screenshot section`
* `chore(deps): update kotlin version`

---

## 📐 Coding Standards

* **Language:** Kotlin 1.9+
* **UI:** Jetpack Compose
* **Formatting:** Follow [kotlinlang.org coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
* **Naming:** Use descriptive names; avoid abbreviations unless widely understood
* **Comments:** Explain *why*, not *what*. Keep comments up to date.
* **Secrets:** Never commit API keys, keystore passwords, or `service_role` keys. Use `.env` / environment variables.

---

## 📄 License

By contributing, you agree that your contributions will be licensed under the
[MIT License](https://opensource.org/licenses/MIT).

---

## 🙏 Code of Conduct

Please read and follow our [Code of Conduct](./CODE_OF_CONDUCT.md).