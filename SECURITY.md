# Security Policy

## Supported versions

| Version | Supported |
| --- | --- |
| 1.0.x | Yes |
| Pre-release / local builds | Best effort |

## Reporting a vulnerability

Please use GitHub's **[Report a vulnerability](https://docs.github.com/en/code-security/security-advisories/guidance-on-reporting-and-writing-information-about-vulnerabilities/privately-reporting-a-security-vulnerability)** private security advisory for this repository (Security → Advisories → Report a vulnerability). If private reporting is unavailable, open a minimal issue asking for a private channel without including exploit details.

Please do **not** include real student IDs, passwords, JWXT session cookies, or any personal data from the school systems in a report. Use synthetic examples.

We aim to acknowledge reports within 7 days and provide a remediation plan or explanation within 30 days. This is a volunteer-maintained project, so timelines are best effort.

## In scope

- Android app code under `app/` and Rust core under `rust-core/`
- Android Keystore credential encryption, local state persistence, and data deletion paths
- Network allowlist, redirect handling, and cleartext-traffic configuration
- Build and release configuration that could leak signing material or user data

## Out of scope

- Vulnerabilities in the university's CAS or JWXT servers — report those to the school
- Attacks that require a rooted device, unlocked bootloader, or physical access to an unlocked phone
- The local development signing key mentioned in build docs; it is not part of the repository or release signing configuration

## Privacy and security design

Architecture, permissions, local storage, and deletion behavior are documented in [docs/SECURITY.md](docs/SECURITY.md). For how credentials and JWXT sync work, see [docs/SYNC.md](docs/SYNC.md).