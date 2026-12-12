# Smart Finance Android (Companion App)

[![Release](https://img.shields.io/badge/Release-v3.6.0-blue.svg)](https://github.com/Niccher/Smart-Finance-Android/releases)
[![Status](https://img.shields.io/badge/Status-Work_in_Progress-orange.svg)](CONTRIBUTING.md)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-API_29+-green.svg)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF.svg)](https://kotlinlang.org/)
[![Master Platform](https://img.shields.io/badge/Master_Platform-Smart--Finance--Platform-blue.svg)](https://github.com/Niccher/Smart-Finance-Platform)

Native Android mobile companion client that captures, encrypts, and synchronizes financial SMS alerts (M-Pesa, Commercial Banks, SACCOs, Digital Lenders) to your self-hosted **Smart Finance Platform** for analytics, ML classification, semantic search, and real-time AI conversational finance.

> [!NOTE]
> **Hobby Project Built for 1–20 Users & Engineered to Scale — Work in Progress:** Designed for personal or family/small-group self-hosting (~1–20 users out of the box), yet engineered with offline-first Android primitives (Room FTS4, WorkManager, Glance widgets, OkHttp caching, and dynamic-IV AES-128-CBC streaming) to scale smoothly with your backend. **Fellow coders are warmly invited to collaborate** — see [CONTRIBUTING.md](CONTRIBUTING.md)!

**Tech Stack:** Kotlin 2.0 · Android SDK 35 (API 29+) · Jetpack Compose & Glance Widgets · Room (KSP + FTS4) · WorkManager · Jetpack DataStore · Retrofit 2 & OkHttp 4 · ZXing QR Scanner · BiometricPrompt

**If you only need to build and run the mobile app, this page is enough.** Software engineers: [docs/README.md](docs/README.md).

---

## How This App Interacts with `Smart-Finance-Platform`

This repository is the **mobile edge client**; all 8 backend containers live in [Smart-Finance-Platform](https://github.com/Niccher/Smart-Finance-Platform):

1. **On-Device Capture & Encryption**: Reads financial SMS locally, stages in Room, and encrypts payloads with dynamic-IV AES-128-CBC using your deployment's unique 16-byte keys from `local.properties`.
2. **Edge Gateway (`caddy` `:80` / `:443`)**: All app traffic (`POST /api/v1/upload`, `GET /api/v1/financial/*`, `POST /api/v1/chat`) routes through Caddy with Shield `Authorization: Bearer` tokens — internal backend ports are never exposed.
3. **WebApp & Persistence (`web`, `mysql`, `redis`, `minio`)**: CodeIgniter 4 verifies your SHA-256 token, enforces strict per-user multi-tenant isolation, archives encrypted blobs to MinIO S3 (90-day ILM), stores canonical SMS in MySQL 8.4, and caches in Redis 7.
4. **AI Enrichment & Chat (`ml`)**: FastAPI + `llama-server` (default `qwen2.5-1.5b-instruct-q4_k_m.gguf` or optional frontier API models), Huey task queues, and ChromaDB cosine vector search classify transactions and answer in-app financial chat queries.

---

## Security-First Installation: Clone & Build in Android Studio

> [!IMPORTANT]
> **Always Build from Source (No Pre-Compiled APKs):** Because this app reads sensitive financial SMS and uses per-deployment AES-128 encryption keys, you must **`git clone` this repository and compile it locally in Android Studio** (never install untrusted third-party APKs). This lets you audit all permissions and bind the APK exclusively to your own server's dynamically generated keys.

### Prerequisites
- **Android Studio** Hedgehog (2023.1.1) or newer + **JDK 17+**
- Android phone or emulator running **Android 10.0+ (API 29+)**
- Running [Smart-Finance-Platform](https://github.com/Niccher/Smart-Finance-Platform) backend (`http://10.0.2.2/` for emulator, or your LAN/HTTPS URL for physical devices)

### Steps
1. Clone the repository:
   ```bash
   git clone https://github.com/Niccher/Smart-Finance-Android.git
   cd Smart-Finance-Android
   ```
2. Open the project in **Android Studio** (this initializes your git-ignored `local.properties` with `sdk.dir`).
3. Copy `MPESA_CRYPT_KEY` and `MPESA_CRYPT_IV` from your server's auto-generated `Smart-Finance-Platform/.env` into `local.properties` (see [local.properties.example](local.properties.example)):
   ```properties
   MPESA_CRYPT_KEY=<16-byte key from server .env>
   MPESA_CRYPT_IV=<16-byte iv from server .env>
   ```
4. Build and install on your device/emulator via Android Studio (**Run ▶**) or Gradle CLI:
   ```bash
   ./gradlew installDebug
   ```
5. Log in to your **Smart Finance Platform** Web Dashboard, open your Profile/Settings QR code, launch the Android app (the QR scanner opens automatically), grant SMS permissions, and tap **Fetch & Sync**.

---

## What “Running” Looks Like

| Piece | How to Open / Verify | Expected State |
|---|---|---|
| **QR Auto-Pairing** | Launch app → Scan WebApp Dashboard QR | Automatically saves server URL & authenticates Bearer token |
| **Home Dashboard** | Main screen | Balance, Safe-to-Spend ring, sync count & spending chart |
| **Glance Widget** | Home screen widget | Live KPI summary + one-tap background sync |
| **AI Financial Chat** | In-App Assistant | Bearer-authenticated conversational finance in English & Sheng |

---

## Configuration & Troubleshooting

- **In-App Settings**: Switch Server (Scan QR), Biometric Lock, Dark Theme — [docs/user/configuration.md](docs/user/configuration.md).
- **Emulator networking**: Use `http://10.0.2.2/` instead of `localhost`.
- **Decryption mismatch / cleartext HTTP**: Verify `MPESA_CRYPT_KEY` & `MPESA_CRYPT_IV` in `local.properties` match your server `.env`; see [docs/user/troubleshooting.md](docs/user/troubleshooting.md).

---

## Repository Files, Branches & Contributing

- **Branch Workflow**: `main` holds stable releases; **`dev`** is the active staging branch. Fork, branch off `dev`, and open a Pull/Merge Request targeting `dev`.
- **Standard Repo Files**: [LICENSE](LICENSE) (Apache 2.0) · [CONTRIBUTING.md](CONTRIBUTING.md) · [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) · [SECURITY.md](SECURITY.md) · [CHANGELOG.md](CHANGELOG.md)
- **Engineering Docs**: [Android Architecture](docs/services/android.md) · [Local Dev](docs/engineering/local-development.md) · [Security](docs/engineering/security.md) · [Making Changes](docs/engineering/making-changes.md) · [Platform Architecture](https://github.com/Niccher/Smart-Finance-Platform/tree/main/docs/architecture)
