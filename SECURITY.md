# Security policy

This repository holds test code only and is not deployed anywhere.

- **Reporting:** if you find a secret, a vulnerable dependency or anything unsafe, please use GitHub's "Report a vulnerability" (Security tab) instead of a public issue.
- **Credentials:** the only logins in the repo are made-up practice-site users and the public OrangeHRM demo login printed on that site. Never commit real credentials; pass them as environment variables (see `config.Config`).
- **Dependencies:** Dependabot checks Maven and GitHub Actions weekly. CI runs with read-only repository permissions.
- **Supported version:** only the latest `master`.
