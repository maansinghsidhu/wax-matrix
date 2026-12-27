# WaxMatrix — Vinyl Press Grader & Deadwax Matrix Decoder

**WaxMatrix** is an offline-first Android application designed for audiophiles, record collectors, and crate diggers to decode deadwax runout matrix etchings, inspect vinyl pressing ring dimensions, calculate professional Goldmine condition grades, and manage vinyl collections locally or via optional cloud sync.

## Key Features

1. **Offline Deadwax Matrix Decoder**: Instantly matches runout etching stampers, pressing plants (Columbia Terre Haute, Monarch, Specialty, RCA, Capitol, RTI, QRP, GZ Media), lacquer cutting engineers (RL, Porky, RVG, Wally, BG, KPG, TML), and vintage pressing eras.
2. **Turntable Platter Radial Dial & Ring Gauge**: Interactive 1.00" to 2.875" vinyl pressing ring optical/haptic dial (`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`).
3. **Goldmine Grading Lab**: Deterministic Near-Mint (NM) to Poor (P) grading engine with independent media and sleeve defect deductions and replacement valuation.
4. **Crate Vault & Home Widget**: Local Room database storing your graded vinyl records with insured replacement valuation, formula-safe CSV import/export, plain-text ledger export, and Jetpack Glance "Now Spinning & Crate Value" home-screen widget.
5. **Pro Gemini 2.5 Flash Macro Reader**: Optional AI-powered macro deadwax runout reading (`gemini-2.5-flash` via Firebase AI Logic) for angled flash photos of runout grooves and center labels.
6. **PDF Appraisal & Optional Multi-Tenant Cloud Sync**: Branded PDF Crate Appraisal reports for insurance and estate archives, plus optional Google Credential Manager sign-in synced to a dedicated Firestore database.

## Privacy Policy

WaxMatrix is committed to user privacy and offline-first local storage.
Read our full policy in [PRIVACY_POLICY.md](PRIVACY_POLICY.md) or online at [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix).

## Build Instructions

- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **Build Debug APK**:
  ```bash
  ./gradlew assembleDebug
  ```
- **Build Release Play AAB**:
  ```bash
  ./gradlew bundleRelease
  ```

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE). Copyright 2026 Northfield Software LTD.
