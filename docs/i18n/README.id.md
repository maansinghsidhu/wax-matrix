# WaxMatrix — Vinyl Matrix Grader & Deadwax Matrix Decoder

**WaxMatrix** adalah aplikasi Android offline-first yang dirancang untuk para audiofil, kolektor piringan hitam, dan pencari barang langka untuk mendekode goresan matriks runout (deadwax), memeriksa dimensi cincin pressing piringan hitam, menghitung tingkat kondisi Goldmine profesional, dan mengelola koleksi piringan hitam secara lokal atau melalui sinkronisasi cloud opsional.

## Fitur Utama

1. **Dekoder Matriks Deadwax Offline**: Mencocokkan instan stamper runout terukir, pabrik pressing (Columbia Terre Haute, Monarch, Specialty, RCA, Capitol, RTI, QRP, GZ Media), insinyur pemotong lacquer (RL, Porky, RVG, Wally, BG, KPG, TML), dan era pressing vintage.
2. **Dial Radial Piringan Turntable & Pengukur Cincin**: Dial optik/haptik cincin pressing piringan hitam interaktif dari 1.00" hingga 2.875" (`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`).
3. **Lab Penilaian Goldmine**: Mesin penilaian deterministik dari Near-Mint (NM) hingga Poor (P) dengan pemotongan cacat media dan sampul independen serta penilaian penggantian.
4. **Crate Vault & Widget Layar Beranda**: Database Room lokal yang menyimpan piringan hitam Anda yang dinilai dengan penilaian penggantian yang diasuransikan, impor/ekspor CSV yang aman dengan rumus, ekspor buku besar teks biasa, dan widget layar beranda Jetpack Glance "Now Spinning & Crate Value".
5. **Pembaca Makro Pro Gemini 2.5 Flash**: Pembaca runout deadwax makro bertenaga AI opsional (`gemini-2.5-flash` melalui Firebase AI Logic) untuk foto kilat bersudut dari alur runout dan label tengah.
6. **Penilaian PDF & Sinkronisasi Cloud Multi-Tenant Opsional**: Laporan Penilaian Crate PDF bermerek untuk asuransi dan arsip warisan, ditambah login Google Credential Manager opsional yang disinkronkan ke database Cloud Firestore khusus (`wax-matrix`).

## Kebijakan Privasi

WaxMatrix berkomitmen pada privasi pengguna dan penyimpanan lokal offline-first.
Baca kebijakan lengkap kami di [PRIVACY_POLICY.md](PRIVACY_POLICY.md) atau secara online di [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix).

## Petunjuk Build

- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **Build APK Debug**:
  ```bash
  ./gradlew assembleDebug
  ```
- **Build AAB Rilis Play**:
  ```bash
  ./gradlew bundleRelease
  ```

## Lisensi

Dilisensikan di bawah Lisensi Apache, Versi 2.0. Lihat [LICENSE](LICENSE). Hak Cipta 2026 Northfield Software LTD.
