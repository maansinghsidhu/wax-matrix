# WaxMatrix (`wax-matrix`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #13 of 150 (Wave 1 · Position #13/30)
- **Package ID:** `com.northfield.waxmatrix`
- **Google Play Title (`<= 30` chars):** `WaxMatrix: Vinyl Press Grader`
- **Cluster & Pillar:** `B2` — Collector, Vintage, Numismatic, Horology & Thrift Appraisal Studios (Pillar B — Multimodal AI Scanner, Vision, Audio & Document Studios)
- **Research Rubric Score:** **94/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `wax-matrix-cxeg5`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `wax-matrix`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Decode deadwax matrices & Goldmine grades offline.
- **Competitor Gap Verified:** Play Store and Reddit vinyl-collector reviews slam generic scanner apps for charging $30+/yr subscriptions while misidentifying cheap reissues as original pressings because they only match cover art instead of deadwax runout-groove matrix etchings and pressing-plant stamps.
- **Primary ASO Keyword:** `vinyl matrix identifier`
- **Secondary ASO Keywords:** `vinyl record grader`, `goldmine condition guide`, `runout groove lookup`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Turntable Spindle Radial Dial & Matrix Scratchpad**
- **Design Archetype:** Editorial Ink
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#FBF7F0` · Dark Surface: `#14110F`
  - Primary Accent: `#D95D24` · Secondary Accent: `#2C6E63`
- **Typography Pairing:** Fraunces + JetBrains Mono (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Compose Canvas Turntable Platter Radial Dial with concentric pressing-ring overlay (2.75" Capitol vs 1" RCA deep-groove visual gauge) and spring-detent haptics
- **Native Android Superpower:** Jetpack Glance "Now Spinning & Crate Value" home-screen widget plus Android Share-Sheet receiver for Discogs/photo links
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline deadwax runout-groove matrix parser (plant codes, lacquer engineer initials like RL/Porky, stamper suffixes, RCA/Capitol/Columbia pressing ring diameter matcher) paired with deterministic Goldmine sleeve + media defect deduction engine (VG+ to M-) and crate valuation calculator.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline runout-groove matrix parser & pressing-plant dictionary with zero login wall or ads
- Interactive Goldmine sleeve & vinyl surface defect grading checklist with instant grade badge
- Local Crate Vault supporting full collection logging via Android Photo Picker (zero storage permissions)
- One-tap plain-text & CSV crate export for Discogs-style backup or record-show trading

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`waxmatrix_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`waxmatrix_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`waxmatrix_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash macro deadwax etching & center-label era decoder from angled phone photos
- Multi-device Cloud Firestore crate sync via Google Sign-In with offline-first conflict resolution
- Branded insurance & record-store trade-in PDF appraisal sheet with pressing proof photos
- Crate analytics matrix comparing pressing era distribution, median sold comps, and condition breakdown
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Multimodal Gemini 2.5 Flash macro deadwax & label reader: crops angled flash photos of vinyl runout grooves and center labels to extract matrix strings, pressing plant, and pressing-era confidence JSON without requiring manual squinting.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`records`, `crates`, `wantlist_pressings`, `appraisal_snapshots`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-offline-matrix-parse-and-goldmine-grade.yaml`
- `.maestro/02-turntable-radial-scrub-and-vault-save.yaml`
- `.maestro/03-pro-ai-deadwax-scan-and-pdf-sheet.yaml`
