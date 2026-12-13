# Smart Finance Android (Companion App)

[![Release](https://img.shields.io/badge/Release-v3.6.0-blue.svg)](https://github.com/Niccher/Smart-Finance-Android/releases)
[![Status](https://img.shields.io/badge/Status-Work_in_Progress-orange.svg)](CONTRIBUTING.md)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-API_29--35-3DDC84.svg)](app/build.gradle.kts)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF.svg)](app/build.gradle.kts)
[![Master Platform](https://img.shields.io/badge/Master_Platform-Smart--Finance--Platform-blue.svg)](https://github.com/Niccher/Smart-Finance-Platform)

Native Android mobile companion client that captures, encrypts, and synchronizes financial SMS alerts (M-Pesa, Commercial Banks, SACCOs, Digital Lenders) to your self-hosted **Smart Finance Platform** for analytics, ML classification, semantic search, and real-time AI conversational finance.

> [!NOTE]
> **Hobby Project Built for 1–20 Users & Engineered to Scale — Work in Progress:** Designed for personal or family/small-group self-hosting (~1–20 users out of the box), yet engineered with offline-first Android primitives (Room FTS4, WorkManager, Glance widgets, OkHttp caching, and dynamic-IV AES-128-CBC streaming) to scale smoothly with your backend. **Fellow coders are warmly invited to collaborate** — see [CONTRIBUTING.md](CONTRIBUTING.md)!

**If you only need to build and run the mobile app, this page is enough.**  
Software engineers & contributors: see [docs/README.md](docs/README.md) and [AGENTS.md](AGENTS.md).

---

## Key Capabilities & Feature Matrix

| Capability | How It Works | Status |
| :--- | :--- | :---: |
| **Encrypted SMS Capture & Sync** | Reads financial SMS locally, stages in Room FTS4, and encrypts payloads with dynamic-IV AES-128-CBC before upload | Implemented |
| **1-Tap QR Auto-Pairing** | ZXing QR scanner reads the WebApp Profile/Settings QR code to store server URL & Shield Bearer token | Implemented |
| **Offline-First Search & Sync** | Room FTS4 full-text local search + `WorkManager` background sync queue with OkHttp caching | Implemented |
| **Glance Home Screen Widget** | Live KPI summary (balance, Safe-to-Spend) + one-tap background sync trigger | Implemented |
| **AI Financial Chat** | Bearer-authenticated in-app assistant supporting conversational finance in English & Sheng | Implemented |
| **Biometric Security & Themes** | `BiometricPrompt` app lock and Material 3 Light/Dark themes | Implemented |

---

## High-Level Two-Repo Architecture

```mermaid
flowchart LR
    subgraph Mobile["Smart-Finance-Android (Mobile Edge Client)"]
        SMS["SMS Capture & AES-128-CBC\nDynamic-IV Encryption"]
        UI["Jetpack Compose UI &\nGlance Home Widget"]
        DB["Room SQLite (FTS4 + app/schemas/)\n& Jetpack DataStore"]
        SYNC["WorkManager + OkHttp/Retrofit\nBearer Token (/api/v1/*)"]
        SMS --> DB
        UI <--> DB
        SYNC --> DB
        UI --> SYNC
    end

    subgraph Platform["Smart-Finance-Platform (Backend Monorepo)"]
        Caddy["Caddy Edge Gateway\n(:80 / :443)"]
        Web["CodeIgniter 4 WebApp\nShield Auth · Multi-Tenant Isolation"]
        Data["MySQL 8.4 · Redis 7 · MinIO S3 (90d ILM)"]
        ML["FastAPI ML + llama-server + ChromaDB\nClassification · Semantic Search · Chat"]
        Caddy <--> Web
        Web <--> Data
        Web <--> ML
    end

    SYNC -- "POST /api/v1/upload · GET /api/v1/financial/* · POST /api/v1/chat" --> Caddy
```

> **Strict Boundary:** This mobile client talks **exclusively** to [Smart-Finance-Platform](https://github.com/Niccher/Smart-Finance-Platform) through Caddy (`/api/v1/*`). It has **zero** direct connections to FastAPI ML, ChromaDB, Redis, MySQL, or MinIO.

---

## Tech Stack Summary

| Layer | Technology | Role |
| :--- | :--- | :--- |
| **Language & UI** | Kotlin 2.0, Jetpack Compose (Material 3), Jetpack Glance | Home dashboard, Safe-to-Spend ring, charts, AI chat, home-screen widget |
| **Local Persistence** | AndroidX Room (KSP, FTS4, `app/schemas/`), Jetpack DataStore | Offline transaction staging, full-text search, and preference storage |
| **Background & Net** | WorkManager, OkHttp 4, Retrofit 2 / Moshi | Reliable background sync, HTTP caching, and Bearer-authenticated REST calls |
| **Crypto & Security** | Dynamic-IV AES-128-CBC, AndroidX BiometricPrompt | Per-deployment payload encryption + biometric app lock |
| **Hardware & Export** | ZXing QR Scanner, iText PDF | QR server auto-pairing and local statement export |
| **SDK Targets** | `minSdk = 29`, `targetSdk = 35`, `compileSdk = 35` | Android 10+ through Android 15 |

---

## Security-First Installation: Clone & Build Locally

> [!IMPORTANT]
> **Always Build from Source (No Pre-Compiled APKs):** Because this app reads sensitive financial SMS and uses per-deployment AES-128 encryption keys, you must **`git clone` this repository and compile it locally in Android Studio** (never install untrusted third-party APKs). This lets you audit all permissions and bind the APK exclusively to your own server's keys.

### Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or newer + **JDK 17+**
- Android phone or emulator running **Android 10.0+ (API 29+)**
- A running [Smart-Finance-Platform](https://github.com/Niccher/Smart-Finance-Platform) backend (`http://10.0.2.2/` for emulator, or your LAN/HTTPS URL for physical devices)

### Quick Start

```bash
# 1. Clone the repository
git clone https://github.com/Niccher/Smart-Finance-Android.git
cd Smart-Finance-Android
```

2. Open the project in **Android Studio** (initializes your git-ignored `local.properties` with `sdk.dir`).
3. Copy `MPESA_CRYPT_KEY` and `MPESA_CRYPT_IV` from your server's auto-generated `Smart-Finance-Platform/.env` into `local.properties` (see [local.properties.example](local.properties.example)):
   ```properties
   MPESA_CRYPT_KEY=<16-byte key from server .env>
   MPESA_CRYPT_IV=<16-byte iv from server .env>
   ```
4. Build and install on your device/emulator via Android Studio (**Run ▶**) or Gradle CLI:
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```
5. Log in to your **Smart Finance Platform** Web Dashboard, open your Profile/Settings QR code, launch the Android app (QR scanner opens automatically), grant SMS permissions, and tap **Fetch & Sync**.

### What "Running" Looks Like

| Screen / Component | How to Open / Verify | Expected State |
| :--- | :--- | :--- |
| **QR Auto-Pairing** | Launch app → Scan WebApp Dashboard QR | Automatically saves server URL & authenticates Bearer token |
| **Home Dashboard** | Main screen | Balance, Safe-to-Spend ring, sync count, and spending chart |
| **Glance Widget** | Add Android home-screen widget | Live KPI summary + one-tap background sync |
| **AI Financial Chat** | In-App Assistant tab | Bearer-authenticated conversational finance in English & Sheng |

---

## Configuration Reference

| Setting / Property | Location | Purpose |
| :--- | :--- | :--- |
| `MPESA_CRYPT_KEY` / `MPESA_CRYPT_IV` | `local.properties` (git-ignored) | Exact 16-byte AES-128-CBC keys injected into `BuildConfig` at compile time |
| **Server URL & Token** | In-app Settings (Scan QR) | Switches backend host and refreshes Shield Bearer token |
| **Biometric Lock & Theme** | In-app Settings | Enables BiometricPrompt lock and Light/Dark Material 3 theme |

Full configuration reference: [docs/user/configuration.md](docs/user/configuration.md).

---

## Verification & Testing Commands

Run these checks locally before opening a pull request:

```bash
# Run Android Lint & JVM unit tests
./gradlew lintDebug testDebugUnitTest

# Build debug APK (also validates KSP + Room schema export to app/schemas/)
./gradlew assembleDebug

# Lint docs & validate strict MkDocs build
python3 scripts/lint-docs.py
mkdocs build --strict
```

---

## Troubleshooting Quick Reference

| Symptom | Likely Cause | Fix |
| :--- | :--- | :--- |
| Emulator cannot reach backend | Using `localhost` instead of emulator host bridge | Use `http://10.0.2.2/` instead of `localhost` |
| Server decryption mismatch | `MPESA_CRYPT_KEY` / `MPESA_CRYPT_IV` differ from server `.env` | Copy exact 16-byte values from `Smart-Finance-Platform/.env` into `local.properties` and rebuild |
| Sync fails with `401 Unauthorized` | Expired or revoked Shield Bearer token | Re-scan the pairing QR code from the WebApp Profile/Settings page |

Full troubleshooting guide: [docs/user/troubleshooting.md](docs/user/troubleshooting.md).

---

## Project Layout & Documentation Map

```text
Smart-Finance-Android/
├── app/
│   ├── build.gradle.kts          # Kotlin 2.0, Compose, Glance, KSP, Room schema export
│   ├── schemas/                  # Exported Room JSON schemas for safe DB migrations
│   └── src/main/                 # Compose screens, Room FTS4 DB, WorkManager, Glance widgets
├── docs/                         # Android service docs, security, local dev, ADRs
├── local.properties.example      # Safe template for MPESA_CRYPT_KEY / MPESA_CRYPT_IV
├── scripts/lint-docs.py          # Automated documentation linter
└── AGENTS.md                     # Ground-truth boundaries & commands for AI coding agents
```

| Audience | Document |
| :--- | :--- |
| **Engineers (Start Here)** | [docs/README.md](docs/README.md) · [AGENTS.md](AGENTS.md) |
| **Android Architecture & Dev** | [docs/services/android.md](docs/services/android.md) · [docs/engineering/local-development.md](docs/engineering/local-development.md) |
| **Security & Making Changes** | [docs/engineering/security.md](docs/engineering/security.md) · [docs/engineering/making-changes.md](docs/engineering/making-changes.md) |
| **Paired Backend Platform** | [Smart-Finance-Platform](https://github.com/Niccher/Smart-Finance-Platform) |
| **Governance & Releases** | [CONTRIBUTING.md](CONTRIBUTING.md) · [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) · [SECURITY.md](SECURITY.md) · [CHANGELOG.md](CHANGELOG.md) |

---

## Roadmap, Contributing & License

- **Branch Workflow:** `main` holds stable releases; **`dev`** is the active staging branch. Fork, branch off `dev`, and open a Pull Request targeting `dev`.
- **License:** Released under the [Apache License 2.0](LICENSE).
