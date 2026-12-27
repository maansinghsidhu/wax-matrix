# WaxMatrix — Vinyl Press Grader & Deadwax Matrix Decoder

**WaxMatrix** is an offline-first Android application designed for audiophiles, record collectors, and crate diggers to decode deadwax runout matrix etchings, inspect vinyl pressing ring dimensions, calculate professional Goldmine condition grades, and manage insured vinyl collections locally or via optional cloud sync.

## Key Features

1. **Offline Deadwax Matrix Decoder**: Instantly matches runout etching stampers, pressing plants (Columbia Terre Haute, Monarch, RTI, Optimal, Pallas), lacquer cutting engineers, and vintage pressing eras.
2. **Precision Pressing Ring Gauge**: Built-in 1.00" to 2.875" vinyl pressing ring optical inspection gauge with haptic ticks.
3. **Goldmine Grading Lab**: Professional Near-Mint (NM) to Poor (P) grading calculator with automated media and sleeve defect weighting.
4. **Photo Picker Crate Vault**: Local encrypted Room database storing your entire vinyl collection with insured replacement valuation and era distributions.
5. **Pro Gemini 2.5 Flash Macro Reader**: Optional AI-powered macro deadwax runout reading for complex hand-etched stamper codes.
6. **Export & Reports**: CSV and plain-text ledger export, plus PDF Crate Appraisal reports for insurance and estate archives.
7. **Dual Tier & Cloud Sync**: Free offline use with optional Pro Pass and multi-device cloud synchronization.

## Privacy Policy

WaxMatrix is fully committed to user privacy. 
Read our Privacy Policy: [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

## Build Instructions

- **SDK**: `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, JDK 17.
- **Build FOSS Debug APK**:
  ```bash
  .\gradlew assembleFossDebug
  ```
- **Build Play AAB**:
  ```bash
  .\gradlew bundlePlayRelease
  ```

## License

Licensed under the Apache License, Version 2.0. Copyright 2026 Northfield Software LTD.
