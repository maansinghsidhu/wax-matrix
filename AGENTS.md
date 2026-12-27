# AGENTS.md — WaxMatrix (`com.northfield.waxmatrix`)

## Non-Negotiable Build Contract
1. **100% BESPOKE — ZERO STARTER TEMPLATES OR BOILERPLATE CLONES**:
   - Do **NOT** copy `D:\App Factory\templates\android-compose-starter` or copy files from other apps in `D:\App Factory\apps\`.
   - Author every Gradle file (`settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`, `app/build.gradle.kts`, `app/proguard-rules.pro`), package hierarchy (`com.northfield.waxmatrix`), theme, custom navigation (`Turntable Spindle Radial Dial & Matrix Scratchpad`), interactive `Canvas` control, domain engine, and test suite bespoke for **WaxMatrix**.
   - Only copy the standard Gradle Wrapper binary (`gradle/wrapper/gradle-wrapper.jar`, `gradle-wrapper.properties`, `gradlew`, `gradlew.bat`) and Detekt rule config if needed so `./gradlew` executes cleanly on GitHub Actions Ubuntu runners (`git update-index --chmod=+x gradlew`).

2. **STRICT ZERO LOCAL COMPUTE (`0%` Windows PC CPU/RAM Load)**:
   - **NEVER** run `./gradlew`, Kotlin compilation, lint, Robolectric, or Android emulators locally on this Windows PC.
   - Push branches to `https://github.com/maansinghsidhu/wax-matrix` so **GitHub Actions** executes all compiling, Spotless, Detekt, Android Lint, JVM/Robolectric tests, R8 full mode, 16 KB page-size alignment, KVM Maestro E2E, and signed `bundleRelease` Play AAB verification in the cloud.
   - **NEVER open external Chrome**; any browser usage must stay inside the Antigravity built-in browser (`TypeName="browser"`).

3. **GitHub CLI Auth Guardrail (`maansinghsidhu`)**:
   - Antigravity's `github` plugin injects `GH_TOKEN` for another account on bare `gh` commands. Always unset `GH_TOKEN` before invoking `C:\Program Files\GitHub CLI\gh.exe` (e.g. `$env:GH_TOKEN = $null; & "C:\Program Files\GitHub CLI\gh.exe" ...`) and push with:
     `GIT_TERMINAL_PROMPT=0 git -c credential.helper= -c credential.helper="!'C:/Program Files/GitHub CLI/gh.exe' auth git-credential" push origin <branch>`

4. **Single-Flavor Play-First Commercial Stack & Proven API 36 Guardrails**:
   - Single commercial Android app (`applicationId = "com.northfield.waxmatrix"`, `namespace = "com.northfield.waxmatrix"`, `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, `versionCode = 10000`, `versionName = "1.0.0"`, JDK 17).
   - `BuildConfig` fields:
     - `FIREBASE_PROJECT_ID = "fleet-02-maani"`
     - `FIREBASE_TENANT_ID = "wax-matrix-cxeg5"`
     - `FIRESTORE_DATABASE_ID = "wax-matrix"`
   - Conditional Google Services plugin in `app/build.gradle.kts`:
     `if (file("google-services.json").exists()) { apply(plugin = "com.google.gms.google-services") }`
   - Release signing config supporting BOTH `keystore.properties` AND `PLAY_KEYSTORE_PATH` / `PLAY_KEYSTORE_PASSWORD` / `PLAY_KEY_ALIAS` / `PLAY_KEY_PASSWORD` env vars, with `isMinifyEnabled = true`, `isShrinkResources = true`, `ndk { debugSymbolLevel = "FULL" }`.
   - `gradle.properties`: `ksp.useKSP2=false`, `android.suppressUnsupportedCompileSdk=36`, `android.enableR8.fullMode=true`, `android.r8.optimizedShrinking=true`, `org.gradle.jvmargs=-Xmx4g -XX:MaxMetaspaceSize=1g`.
   - `app/src/test/resources/robolectric.properties`: `sdk=35` (required for Robolectric 4.14.1 on `targetSdk = 36`).
   - Wrap all `DataStore.edit` / `.data.first()` calls in `withContext(Dispatchers.IO)` to prevent Main-thread deadlocks.
   - Set `Modifier.semantics { testTagsAsResourceId = true }` on the root Compose container so Maestro E2E selectors resolve `Modifier.testTag(...)` deterministically.
   - Escape leading `=`, `+`, `-`, `@`, `\t`, `\r` cells in CSV exports and bound imported file/collection sizes.
   - Include complete 13-locale `res/values-<locale>/strings.xml` and Fastlane metadata (`en-US`, `es-ES`, `pt-BR`, `fr-FR`, `de-DE`, `it-IT`, `ja-JP`, `ko-KR`, `zh-CN`, `hi-IN`, `id`, `tr-TR`, `ar`).
