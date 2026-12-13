# Smart Finance Android App — Agent Ground Truth

## Stack & Layout
- **Role:** Native Android companion client (Kotlin, Jetpack Compose, Room, Retrofit, OkHttp, WorkManager).
- **SDK Targets:** `minSdk = 29`, `targetSdk = 35`, `compileSdk = 35`.
- **Layout:** `app/` (Android module), `docs/` (`mkdocs.yml`), `scripts/lint-docs.py`.

## System Boundaries (Two-Repo Arrangement)
- **Paired Backend:** Communicates **exclusively** with `Smart-Finance-Platform` WebApp REST API gateway (`/api/v1/*`).
- **Strict Isolation:** ZERO direct connections to the internal FastAPI ML service, ChromaDB, Redis, MySQL, or MinIO.

## Verification Commands (Run Before Finishing)
- **Lint & Unit Tests:** `./gradlew lintDebug testDebugUnitTest`
- **Debug Build:** `./gradlew assembleDebug`
- **Docs:** `python3 scripts/lint-docs.py` and `mkdocs build --strict`

## Repo-Specific Constraints
- Treat financial/SMS transaction data as sensitive: keep Room data private, avoid logging raw transaction text, and preserve offline-first sync.
- Never commit `local.properties` or machine-specific paths.
