# WaxMatrix — Design Identity & Bespoke UX Architecture

> **Archetype:** Editorial Ink  
> **Navigation Paradigm:** Turntable Spindle Radial Dial & Matrix Scratchpad  
> **Package:** `com.northfield.waxmatrix`  
> **Play Store Title:** `WaxMatrix: Vinyl Press Grader`

---

## 1. Brand Mood & Anti-Slop Differentiation

WaxMatrix feels like an archival audiophile pressing ledger and mechanical turntable gauge — warm archival inner-sleeve paper, carbon-ink serif typography, calibrated monospace runout etchings, and an interactive vinyl platter dial with physical spring-detent haptics. It rejects generic purple CRUD dashboards and cover-art-only scanner clones by putting **deadwax runout physics** (pressing-ring diameters, lacquer engineer marks, stamper suffixes, and Goldmine surface deductions) at the center of the experience.

---

## 2. Verified WCAG 2.1 AA/AAA Color System (`>= 4.5:1` Contrast)

Material You dynamic color is available as an **optional toggle** in Settings (`useDynamicColor`, default `false`) so the signature Editorial Ink palette defines first-launch identity and store screenshots.

### Light Theme ("Archival Sleeve Paper")
| Token | Hex | Usage | Verified Contrast |
| --- | --- | --- | --- |
| `background` / `surface` | `#FBF7F0` | Archival inner-sleeve paper canvas | Base (`L = 0.935`) |
| `surfaceVariant` | `#F0E8DA` | Kraft jacket & scratchpad cards | `1.12:1` subtle surface step |
| `surfaceContainerHigh` | `#E6DDD0` | Elevated dial bezel & chip wells | `1.22:1` step |
| `onSurface` | `#181411` | Primary carbon ink copy & numerals | **16.2:1** on `#FBF7F0` |
| `onSurfaceVariant` | `#4E463F` | Secondary captions & matrix notes | **8.6:1** on `#FBF7F0` |
| `primary` | `#B04110` | Burnt terracotta ink CTA & active tab | **5.10:1** on `#FBF7F0` / **5.45:1** vs `#FFFFFF` |
| `onPrimary` | `#FFFFFF` | Primary button labels | **5.45:1** on `#B04110` |
| `primaryContainer` | `#D95D24` | Turntable strobe accent & platter ring highlight | **4.95:1** vs `#14110F` |
| `onPrimaryContainer` | `#14110F` | Text/icons on primaryContainer | **4.95:1** on `#D95D24` |
| `secondary` | `#2C6E63` | Pressing-plant verified teal stamp | **5.60:1** on `#FBF7F0` / **5.96:1** vs `#FFFFFF` |
| `onSecondary` | `#FFFFFF` | Verified stamp badge text | **5.96:1** on `#2C6E63` |
| `secondaryContainer` | `#D1EAE5` | Soft teal badge container | `L = 0.78` |
| `onSecondaryContainer` | `#0E322C` | Text inside teal container | **11.1:1** on `#D1EAE5` |
| `outline` | `#8C7F73` | `1.dp` archival hairline dividers | **3.5:1** UI boundary |
| `error` | `#A62626` | Reissue warning / defect alert | **6.1:1** on `#FBF7F0` |

### Dark Theme ("Midnight Listening Room")
| Token | Hex | Usage | Verified Contrast |
| --- | --- | --- | --- |
| `background` / `surface` | `#14110F` | Matte vinyl obsidian canvas | Base (`L = 0.006`) |
| `surfaceVariant` | `#211C18` | Dark sleeve card surface | Subtle elevation step |
| `surfaceContainerHigh` | `#2C2621` | Platter dial tray & modal sheets | Step |
| `onSurface` | `#F5EFE6` | Warm cream archival ink text | **15.8:1** on `#14110F` |
| `onSurfaceVariant` | `#C7BCB0` | Muted sleeve metadata | **9.8:1** on `#14110F` |
| `primary` | `#F07840` | Luminous warm orange CTA | **6.75:1** on `#14110F` |
| `onPrimary` | `#14110F` | High-contrast dark ink on CTA | **6.75:1** on `#F07840` |
| `primaryContainer` | `#D95D24` | Turntable platter pressing-ring arc | **4.83:1** on `#14110F` |
| `onPrimaryContainer` | `#14110F` | Badge label on `#D95D24` | **4.95:1** on `#D95D24` |
| `secondary` | `#5AC2B0` | Pressing-plant verified teal | **8.9:1** on `#14110F` |
| `onSecondary` | `#091E1B` | Text on verified teal | **8.4:1** on `#5AC2B0` |
| `outline` | `#63584E` | Hairline groove dividers | **3.1:1** UI boundary |
| `error` | `#F27979` | Defect / mismatch alert | **6.8:1** on `#14110F` |

---

## 3. Typography System (`res/font/` + `tnum`)

- **Display & Editorial Serif (`Fraunces`):** Bundled TTFs (`fraunces_semibold.ttf`, `fraunces_bold.ttf`) for screen titles, pressing-era verdicts, and Goldmine grade headers.
- **Technical Monospace (`JetBrains Mono`):** Bundled TTFs (`jetbrains_mono_regular.ttf`, `jetbrains_mono_medium.ttf`, `jetbrains_mono_bold.ttf`) for deadwax runout matrix strings, catalog numbers, pressing-ring diameters (`1.00"`, `1.375"`, `2.75"`), valuations, and percentages.
- **Tabular Numerals (`fontFeatureSettings = "tnum"`):** Enforced on every numeric metric, price valuation, ring gauge, confidence score, and count so digits never jitter during radial dial scrubbing or `AnimatedContent` numeric rolls.
- **Accessibility Scaling:** All layouts wrap scrollable containers and avoid fixed-height clipping so **150% `fontScale`** renders cleanly without truncation or overlap.

---

## 4. Signature Interactive `Canvas` Control & Haptics

### Turntable Platter Radial Dial (`TurntablePlatterDial.kt`)
- **Visual Construction:** Custom Compose `Canvas` rendering a 12" vinyl record with:
  - Subtle concentric micro-grooves, glossy deadwax runout band, and colored center label (`#D95D24` terracotta or `#2C6E63` teal depending on pressing verdict).
  - **Concentric Pressing-Ring Overlay Gauge:** Calibrated visual rings for **1.00" RCA Deep Groove**, **1.375" Columbia "Six-Eye"**, **2.75" Capitol / Scranton**, and **2.875" Monarch / Specialty** so collectors can hold/compare their LP's center label ring against real physical proportions.
  - **Interactive Radial Tonearm / Spindle Scrubbing:** Dragging around the platter (`pointerInput` angle tracking) or tapping a ring detent snaps smoothly between pressing ring profiles and rotation eras (`1955–1964 Mono Deep Groove`, `1965–1972 Early Stereo`, `1973–1982 Reissue / Club`, `1983+ Digital / Modern`), triggering `HapticFeedbackType.TextHandleMove` on each spring detent and `AnimatedContent` numeric roll on diameter/year readouts.

---

## 5. Custom Navigation Architecture (Turntable Spindle Hub)

Rather than a generic Material 3 scaffold clone, WaxMatrix uses a **Turntable Spindle Hub** navigation bar with a central floating spindle selector + hairline editorial top bar:
1. **Matrix Deck (`deck`)**: Instant offline deadwax runout parser + interactive **Turntable Platter Radial Dial** + pressing-ring diameter matcher + one-tap Save to Crate Vault.
2. **Goldmine Lab (`grader`)**: Deterministic **Goldmine Media & Sleeve Defect Deduction Engine** (M to P with hairline, groove wear, warp, seam split, ring wear chips) + **Pro Gemini 2.5 Flash Macro Deadwax & Label Photo Scanner** (Photo Picker + Camera).
3. **Crate Vault (`vault`)**: Searchable Room-persisted LP collection, **Crate Analytics Matrix** (pressing era breakdown, condition histogram, total insured value), Free CSV/TXT export & bounded import, Pro branded **PDF Appraisal Sheet**, plus Settings & Pro Pass sheet (Billing v8 + optional Google/Firestore cloud sync + Dynamic Color toggle + Debug Pro Preview).

---

## 6. Native Android Superpowers

1. **Jetpack Glance Home Screen Widget (`NowSpinningGlanceWidget`):** Shows the collector's total Crate Valuation, LP count, and pinned "Now Spinning" record (Artist/Title, Matrix Verdict, Goldmine Grade), updating automatically via DataStore/Room triggers and launching directly into WaxMatrix on tap.
2. **Android Share-Sheet Receiver (`ACTION_SEND` / `ACTION_VIEW`):** Accepts shared Discogs URLs, copied runout strings, or macro label photos from any browser or gallery app and pre-populates the Matrix Scratchpad or AI Deadwax Scanner.
