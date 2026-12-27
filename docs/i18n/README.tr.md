# WaxMatrix — Plak Matris Derecelendiricisi ve Deadwax Matris Kod Çözücü

**WaxMatrix**, odyofiller, plak koleksiyoncuları ve nadir parça avcıları için runout (deadwax) matris kazımalarını kod çözmek, vinil pres halkası boyutlarını incelemek, profesyonel Goldmine kondisyon derecelerini hesaplamak ve plak koleksiyonlarını yerel olarak veya isteğe bağlı bulut senkronizasyonu ile yönetmek üzere tasarlanmış, çevrimdışı öncelikli bir Android uygulamasıdır.

## Temel Özellikler

1. **Çevrimdışı Deadwax Matris Kod Çözücü**: Kazınmış runout stamper'larını, pres fabrikalarını (Columbia Terre Haute, Monarch, Specialty, RCA, Capitol, RTI, QRP, GZ Media), lake kesim mühendislerini (RL, Porky, RVG, Wally, BG, KPG, TML) ve vintage pres dönemlerini anında eşleştirir.
2. **Pikap Tabla Radyal Kadranı & Halka Ölçer**: 1,00" ile 2,875" arası interaktif optik/haptik vinil pres halkası kadranı (`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`).
3. **Goldmine Derecelendirme Laboratuvarı**: Medya ve kapak kusur kesintileri ve ikame değerlemesi ile Near-Mint'ten (NM) Poor'a (P) deterministik derecelendirme motoru.
4. **Crate Vault & Ana Ekran Widget'ı**: Sigortalı ikame değerlemesi ile derecelendirilmiş plaklarınızı saklayan yerel Room veritabanı, formül güvenli CSV içe/dışa aktarımı, düz metin defter dışa aktarımı ve Jetpack Glance "Now Spinning & Crate Value" ana ekran widget'ı.
5. **Pro Gemini 2.5 Flash Makro Okuyucu**: Runout olukları ve orta etiketlerin açılı flaş fotoğrafları için Firebase AI Logic aracılığıyla `gemini-2.5-flash` kullanan isteğe bağlı AI destekli makro deadwax okuma özelliği.
6. **PDF Ekspertiz Raporu & İsteğe Bağlı Çok Kiracılı Bulut Senkronizasyonu**: Sigorta ve tereke arşivleri için markalı PDF Crate ekspertiz raporları, ayrıca adanmış bir Cloud Firestore veritabanıyla (`wax-matrix`) senkronize edilen isteğe bağlı Google Credential Manager oturum açma özelliği.

## Gizlilik Politikası

WaxMatrix, kullanıcı gizliliğine ve çevrimdışı öncelikli yerel depolamaya bağlıdır.
Politikamızın tamamını [PRIVACY_POLICY.md](PRIVACY_POLICY.md) dosyasında veya çevrimiçi olarak [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix) adresinde okuyabilirsiniz.

## Derleme Talimatları

- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **Debug APK Derle**:
  ```bash
  ./gradlew assembleDebug
  ```
- **Release Play AAB Derle**:
  ```bash
  ./gradlew bundleRelease
  ```

## Lisans

Apache Lisansı, Sürüm 2.0 altında lisanslanmıştır. Bkz. [LICENSE](LICENSE). Telif Hakkı 2026 Northfield Software LTD.
