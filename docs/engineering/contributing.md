# Contributing Guidelines — Smart Finance Android

Guidelines for submitting pull requests and code modifications to the Android application.

---

## 1. Branching Strategy

- **Main branches**: `main` (stable releases) and `dev` (active staging branch — target all PRs/MRs here).
- Develop all features and bug fixes on dedicated branches off `dev` (`feature/chart-legend-filter`, `fix/sms-date-parsing`).
- Open pull/merge requests against **`dev`**.

---

## 2. Pull Request Checklist

1. Verify the project builds cleanly:
   ```bash
   ./gradlew assembleDebug
   ```
2. Ensure unit tests pass:
   ```bash
   ./gradlew test
   ```
3. Run the documentation quality linter:
   ```bash
   python3 scripts/lint-docs.py .
   ```
4. Verify no API keys, private tokens, or credentials are hardcoded.
