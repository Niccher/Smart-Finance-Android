# Smart Finance Android (Companion App)

[![Release](https://img.shields.io/badge/Release-v3.5.0-blue.svg)](https://github.com/Niccher/Smart-Finance-Android/releases)
[![Status](https://img.shields.io/badge/Status-Work_in_Progress-orange.svg)](CONTRIBUTING.md)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-API_29+-green.svg)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF.svg)](https://kotlinlang.org/)
[![Master Platform](https://img.shields.io/badge/Master_Platform-Smart--Finance--Platform-blue.svg)](https://github.com/Niccher/Smart-Finance-Platform)

Native Android mobile companion client that captures, encrypts, and synchronizes financial SMS alerts (M-Pesa, Commercial Banks, SACCOs, Digital Lenders) to your self-hosted **Smart Finance Platform** for analytics, ML classification, semantic search, and real-time AI conversational finance.

> [!NOTE]
> **Hobby Project Built to Scale — Work in Progress:** This started as a personal hobby project, engineered with resilient offline-first Android primitives (Room FTS4, Jetpack WorkManager, Glance widgets, OkHttp disk caching, and dynamic-IV AES-128-CBC streaming) so it can scale cleanly across years of transaction history. It is actively evolving and **fellow coders are warmly invited to collaborate** — see [CONTRIBUTING.md](CONTRIBUTING.md) to get involved!

**Tech Stack:** Kotlin 2.0 · Android SDK 35 (API 29+) · Jetpack Compose & Glance Widgets · Room (KSP + FTS4) · WorkManager · Jetpack DataStore · Retrofit 2 & OkHttp 4 · ZXing QR Scanner · BiometricPrompt

**If you only need to run or test the mobile app, this page is enough.** Software engineers: [docs/README.md](docs/README.md).

---

## How This App Interacts with `Smart-Finance-Platform`

This repository is the **mobile edge client**; all backend containers live in [Smart-Finance-Platform](https://github.com/Niccher/Smart-Finance-Platform):

1. **On-Device Capture & Encryption**: Reads financial SMS locally, stages in Room, and encrypts payloads with dynamic-IV AES-128-CBC before leaving the device.
2. **Edge Gateway (`caddy` `:80` / `:443`)**: All app traffic (`POST /api/v1/upload`, `GET /api/v1/financial/*`, `POST /api/v1/chat`) hits Caddy first — internal backend ports are never exposed.
3. **WebApp & Persistence (`web`, `mysql`, `redis`, `minio`)**: CodeIgniter 4 authenticates via Shield SHA-256 tokens, archives encrypted blobs to MinIO S3, stores canonical SMS in MySQL 8.4, and caches sessions/metrics in Redis 7.
4. **AI Enrichment & Chat (`ml`)**: FastAPI + `llama-server` (Qwen 2.5 / DeepSeek / Gemini), Huey task queues, and ChromaDB vector search classify transactions and answer in-app financial chat queries.

---

## What “Running” Looks Like

| Piece | How to Open / Verify | Expected State |
|---|---|---|
| **QR Auto-Pairing** | Launch app → Scan WebApp Dashboard QR | Automatically saves server URL & authenticates device token |
| **Home Dashboard** | Main screen | Shows balance, Safe-to-Spend ring, sync count & spending chart |
| **Glance Widget** | Home screen widget | Live KPI summary + one-tap background sync |
| **AI Financial Chat** | In-App Assistant | Real-time conversational finance in English & Sheng |
| **Foreground / WorkManager Sync** | Tap "Fetch & Sync" | Encrypts & streams SMS batches to `Smart-Finance-Platform` |

---

## Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or newer + **JDK 17+**
- Android phone or emulator running **Android 10.0+ (API 29+)**
- Running [Smart-Finance-Platform](https://github.com/Niccher/Smart-Finance-Platform) backend (`http://10.0.2.2/` for emulator, or your LAN/server URL for physical devices)

---

## Setup and Run (Build from Source)

> [!TIP]
> **Zero-Trust Transparency:** Building from source lets you audit permissions and verify that encryption happens entirely on-device with zero third-party telemetry.

```bash
git clone https://github.com/Niccher/Smart-Finance-Android.git
cd Smart-Finance-Android
./gradlew installDebug
```
1. Log in to your **Smart Finance Platform** Web Dashboard and open your Profile/Settings QR code.
2. Launch the Android app — the QR scanner opens automatically to configure your server URL and pair your device.
3. Grant SMS permissions and tap **Fetch & Sync**.

*(Pre-compiled APKs with SHA-256 checksums are published on [GitHub Releases](https://github.com/Niccher/Smart-Finance-Android/releases)).*

---

## Configuration & Troubleshooting

- **In-App Settings**: Switch Server (Scan QR), Biometric Lock, Dark Theme — full details in [docs/user/configuration.md](docs/user/configuration.md).
- **Emulator networking**: Use `http://10.0.2.2/` instead of `localhost`.
- **Cleartext HTTP blocked / SMS not detected**: See [docs/user/troubleshooting.md](docs/user/troubleshooting.md).

---

## Repository Files, Branches & Contributing

- **Branch Workflow**: `main` holds stable releases; **`dev`** is the active staging branch. Fork, branch off `dev`, and open a Pull/Merge Request targeting `dev`.
- **Standard Repo Files**: [LICENSE](LICENSE) (Apache 2.0) · [CONTRIBUTING.md](CONTRIBUTING.md) · [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) · [SECURITY.md](SECURITY.md) · [CHANGELOG.md](CHANGELOG.md)
- **Engineering Docs**: [Android Architecture](docs/services/android.md) · [Local Dev](docs/engineering/local-development.md) · [Security](docs/engineering/security.md) · [Making Changes](docs/engineering/making-changes.md) · [Platform Architecture](https://github.com/Niccher/Smart-Finance-Platform/tree/main/docs/architecture)
