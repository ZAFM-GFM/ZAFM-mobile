# Security Policy

## 🛡️ Supported Versions

| Version | Supported |
|---------|-----------|
| `main` (latest) | ✅ |
| Older releases | ❌ |

We only provide security updates for the latest `main` branch. Please keep your
dependencies and app version up to date.

---

## 🚨 Reporting a Vulnerability

If you discover a security vulnerability, please report it responsibly:

1. **Do NOT** open a public GitHub issue for security concerns.
2. Email the maintainers directly with details of the vulnerability.
3. Include steps to reproduce, affected versions, and potential impact.
4. Allow reasonable time for us to investigate and respond before disclosing
   publicly.

---

## ⚠️ Security Guidelines for Contributors

* **Never commit secrets** — API keys, signing keystore passwords, Supabase
  `service_role` keys, or any credentials.
* Use `.env` / environment variables for local development.
* Review `.gitignore` to ensure sensitive files are excluded.
* Do not log sensitive user data.
* Follow the principle of least privilege for Supabase RLS policies.

---

## 📬 Contact

For security reports, please contact the project maintainers through GitHub or
the organization contact listed on the `ZAFM-GFM` profile.

Thank you for helping keep ZAFM Worship safe and secure for our community.