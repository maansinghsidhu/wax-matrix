# Kebijakan Privasi — WaxMatrix

**Tanggal Berlaku:** 27 Desember 2026  
**Pengembang:** Northfield Software LTD (`Maani Singh`)  
**Alamat Terdaftar:** 89 Queens Head Road, Birmingham, UK  
**Email Kontak:** maanindersinghsidhu@gmail.com  
**URL Kebijakan Online:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

---

## 1. Penyimpanan Lokal Prioritas Offline

WaxMatrix dirancang untuk bekerja sepenuhnya secara offline tanpa memerlukan akun atau koneksi internet:

- Penguraian matriks deadwax, pencocokan cincin pressing, penilaian cacat Goldmine, dan valuasi crate berjalan secara lokal di perangkat Anda.
- Piringan hitam yang disimpan dan preferensi pengguna (seperti warna dinamis Material You) disimpan secara lokal di perangkat Anda menggunakan Android Room dan Jetpack DataStore.
- WaxMatrix tidak berisi **SDK iklan pihak ketiga** dan **tidak ada pelacak analisis perilaku**.

## 2. Akses Kamera & Foto (Opsional)

- **Izin Kamera (`android.permission.CAMERA`)**: Diminta hanya saat Anda mengetuk **Ambil Foto** di Lab Penilaian Goldmine untuk memfoto alur runout piringan hitam atau label tengah.
- **Pemilih Foto**: Menggunakan Pemilih Foto Android yang menjaga privasi sehingga WaxMatrix hanya menerima akses ke gambar spesifik yang Anda pilih.
- Gambar yang dipilih tetap berada di perangkat Anda kecuali Anda secara eksplisit memulai **Pemindaian AI Pro Gemini 2.5 Flash**.

## 3. Pembaca Makro Deadwax AI Opsional (Fitur Pro)

- Saat Anda berlangganan **WaxMatrix Pro** dan secara manual mengetuk **Analisis Foto Deadwax**, foto pilihan Anda dan catatan opsional dikirimkan melalui TLS via Firebase AI Logic ke model `gemini-2.5-flash` Google semata-mata untuk mengekstrak string matriks deadwax, detail pabrik pressing, dan petunjuk pengukur cincin.
- Jika Anda sedang offline atau belum menyiapkan foto, WaxMatrix kembali ke dekoder pratinjau di dalam perangkat tanpa mentransmisikan data.

## 4. Sinkronisasi Cloud Opsional & Autentikasi

- Anda dapat memilih untuk masuk secara opsional dengan akun Google Anda melalui Android Credential Manager (penyewa Identity Platform `wax-matrix-cxeg5`) dan mencadangkan Crate Vault Anda ke database Cloud Firestore khusus kami (`wax-matrix`).
- Data sinkronisasi cloud dicakup secara eksklusif untuk ID pengguna yang diautentikasi (`uid`) Anda di dalam penyewa dan database `wax-matrix`.
- Anda dapat keluar kapan saja dari Pengaturan, atau meminta penghapusan catatan yang disinkronkan di cloud dengan menghubungi `maanindersinghsidhu@gmail.com`.

## 5. Penagihan Google Play

- Langganan dalam aplikasi (`waxmatrix_pro_monthly`, `waxmatrix_pro_yearly`) dan tiket seumur hidup (`waxmatrix_pro_lifetime`) diproses secara aman oleh **Penagihan Google Play**. WaxMatrix tidak mengumpulkan atau menyimpan nomor kartu pembayaran atau alamat penagihan.

## 6. Privasi Anak-anak & Kontak

- WaxMatrix ditujukan untuk khalayak umum dan kolektor serta tidak dengan sengaja mengumpulkan informasi pribadi dari anak-anak di bawah usia 13 tahun (atau usia yang berlaku di yurisdiksi Anda).

Untuk pertanyaan privasi, permintaan penghapusan data, atau dukungan, hubungi:  
**Northfield Software LTD**  
89 Queens Head Road, Birmingham, UK  
Email: `maanindersinghsidhu@gmail.com`
