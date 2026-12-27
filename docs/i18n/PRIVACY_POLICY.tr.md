# Gizlilik Politikası — WaxMatrix

**Yürürlük Tarihi:** 27 Aralık 2026  
**Geliştirici:** Northfield Software LTD (`Maani Singh`)  
**Kayıtlı Adres:** 89 Queens Head Road, Birmingham, BK  
**İletişim E-postası:** maanindersinghsidhu@gmail.com  
**Çevrimiçi Politika URL'si:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

---

## 1. Yerel Öncelikli Çevrimdışı Depolama

WaxMatrix, bir hesap veya internet bağlantısı gerektirmeden tamamen çevrimdışı çalışacak şekilde tasarlanmıştır:

- Deadwax matris ayrıştırma, pres halkası eşleştirme, Goldmine kusur derecelendirme ve kasa değerlemesi cihazınızda yerel olarak çalışır.
- Kaydedilen plaklar ve kullanıcı tercihleri (Material You dinamik rengi gibi), Android Room ve Jetpack DataStore kullanılarak cihazınızda yerel olarak saklanır.
- WaxMatrix **üçüncü taraf reklam SDK'ları** ve **hiçbir davranışsal analiz takipçisi** içermez.

## 2. Kamera ve Fotoğraf Erişimi (İsteğe Bağlı)

- **Kamera İzni (`android.permission.CAMERA`)**: Yalnızca Goldmine Derecelendirme Laboratuvarı'nda **Fotoğraf Çek** seçeneğine dokunduğunuzda, plak runout oluklarını veya orta etiketleri fotoğraflamak için istenen izin.
- **Fotoğraf Seçici**: Gizliliği koruyan Android Fotoğraf Seçici'yi kullanır, böylece WaxMatrix yalnızca seçtiğiniz belirli görüntüye erişim elde eder.
- Seçilen görüntüler, açıkça bir **Pro Gemini 2.5 Flash AI Taraması** başlatmadığınız sürece cihazınızda kalır.

## 3. İsteğe Bağlı AI Deadwax Makro Okuyucu (Pro Özellik)

- **WaxMatrix Pro** aboneliği olduğunuzda ve manuel olarak **Deadwax Fotoğrafını Analiz Et** seçeneğine dokunduğunuzda, seçtiğiniz fotoğraf ve isteğe bağlı not defteri ipucu, Firebase AI Logic aracılığıyla TLS üzerinden Google'ın `gemini-2.5-flash` modeline yalnızca deadwax matris dizelerini, pres fabrikası detaylarını ve halka ölçer ipuçlarını çıkarmak amacıyla gönderilir.
- Çevrimdışıysanız veya bir fotoğraf hazırlamadıysanız, WaxMatrix veri iletmeden cihaz içi önizleme kod çözücüsüne geri döner.

## 4. İsteğe Bağlı Bulut Senkronizasyonu ve Kimlik Doğrulama

- Android Credential Manager (Identity Platform kiracısı `wax-matrix-cxeg5`) aracılığıyla Google hesabınızla isteğe bağlı olarak oturum açabilir ve Crate Vault'unuzu özel Cloud Firestore veritabanımıza (`wax-matrix`) yedekleyebilirsiniz.
- Bulut senkronizasyon verileri, `wax-matrix` kiracısı ve veritabanı içindeki kimliği doğrulanmış kullanıcı kimliğiniz (`uid`) ile sıkı bir şekilde sınırlandırılmıştır.
- Ayarlardan istediğiniz zaman oturum kapatabilir veya `maanindersinghsidhu@gmail.com` adresine e-posta göndererek bulutta senkronize edilen kayıtlarınızın silinmesini talep edebilirsiniz.

## 5. Google Play Faturalandırma

- Uygulama içi abonelikler (`waxmatrix_pro_monthly`, `waxmatrix_pro_yearly`) ve ömür boyu geçişler (`waxmatrix_pro_lifetime`), **Google Play Faturalandırma** tarafından güvenli bir şekilde işlenir. WaxMatrix ödeme kartı numaralarını veya fatura adreslerini toplamaz veya saklamaz.

## 6. Çocukların Gizliliği ve İletişim

- WaxMatrix genel kitlelere ve koleksiyonculara yöneliktir ve 13 yaşın altındaki (veya yargı bölgenizdeki geçerli yaş) çocuklardan bilerek kişisel bilgi toplamaz.

Gizlilik soruları, veri silme talepleri veya destek için iletişime geçin:  
**Northfield Software LTD**  
89 Queens Head Road, Birmingham, BK  
E-posta: `maanindersinghsidhu@gmail.com`
