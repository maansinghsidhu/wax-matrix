# WaxMatrix — Vinyl-Matrix-Prüfer & Deadwax-Matrix-Decoder

**WaxMatrix** ist eine Offline-First-Android-Anwendung, die für Audiophile, Schallplattensammler und Crate-Digger entwickelt wurde, um Runout-Matrix-Gravuren (Deadwax) zu decodieren, Vinyl-Pressring-Dimensionen zu überprüfen, professionelle Goldmine-Zustandsnoten zu berechnen und Vinylsammlungen lokal oder über optionale Cloud-Synchronisierung zu verwalten.

## Hauptfunktionen

1. **Offline-Deadwax-Matrix-Decoder**: Gleicht sofort gravierte Runout-Stampfer, Presswerke (Columbia Terre Haute, Monarch, Specialty, RCA, Capitol, RTI, QRP, GZ Media), Lackfolien-Schneideingenieure (RL, Porky, RVG, Wally, BG, KPG, TML) und Vintage-Presszeiten ab.
2. **Plattenteller-Radialskala & Ringlehre**: Interaktives optisches/haptisches Vinyl-Pressring-Dial von 1,00" bis 2,875" (`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`).
3. **Goldmine-Grading-Labor**: Deterministische Benotungs-Engine von Near-Mint (NM) bis Poor (P) mit unabhängigen Abzügen für Medien- und Cover-Defekte sowie Wiederbeschaffungsbewertung.
4. **Crate Vault & Startbildschirm-Widget**: Lokale Room-Datenbank zur Speicherung Ihrer bewerteten Schallplatten mit versicherter Wiederbeschaffungsbewertung, formelsicherem CSV-Import/Export, Klartext-Ledger-Export und Jetpack Glance Startbildschirm-Widget „Now Spinning & Crate Value“.
5. **Pro Gemini 2.5 Flash Makro-Reader**: Optionaler KI-gestützter Makro-Deadwax-Runout-Reader (`gemini-2.5-flash` über Firebase AI Logic) für schräge Blitzfotos von Runout-Rillen und Center-Labels.
6. **PDF-Bewertung & Optionale Multi-Tenant-Cloud-Synchronisierung**: Marken-PDF-Crate-Bewertungsberichte für Versicherungen und Nachlassarchive sowie optionale Google Credential Manager-Anmeldung, synchronisiert mit einer dedizierten Cloud Firestore-Datenbank.

## Datenschutzrichtlinie

WaxMatrix verpflichtet sich zum Datenschutz der Benutzer und zur lokalen Offline-Speicherung.
Lesen Sie unsere vollständige Richtlinie in [PRIVACY_POLICY.md](PRIVACY_POLICY.md) oder online unter [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix).

## Build-Anweisungen

- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **Debug-APK erstellen**:
  ```bash
  ./gradlew assembleDebug
  ```
- **Release-Play-AAB erstellen**:
  ```bash
  ./gradlew bundleRelease
  ```

## Lizenz

Lizenziert unter der Apache License, Version 2.0. Siehe [LICENSE](LICENSE). Copyright 2026 Northfield Software LTD.
