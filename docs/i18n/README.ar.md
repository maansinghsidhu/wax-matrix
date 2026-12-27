# WaxMatrix — محقق مصفوفة الفينيل ومفكك تشفير مصفوفة الشمع الميت (Deadwax)

**WaxMatrix** هو تطبيق أندرويد مصمم للعمل بدون إنترنت (Offline-first)، مخصص لعشاق الصوتيات، جامعو الاسطوانات، وباحثو النسخ النادرة لفك تشفير نقوش مصفوفة الأسطوانة (deadwax)، فحص أبعاد حلقات ضغط الفينيل، حساب درجات حالة Goldmine الاحترافية، وإدارة مجموعات الفينيل محلياً أو عبر المزامنة السحابية الاختيارية.

## الميزات الرئيسية

1. **مفكك تشفير مصفوفة Deadwax بدون إنترنت**: مطابقة فورية لقوالب النقوش، مصانع الضغط (Columbia Terre Haute, Monarch, Specialty, RCA, Capitol, RTI, QRP, GZ Media)، مهندسي قطع اللاكيه (RL, Porky, RVG, Wally, BG, KPG, TML)، وفترات الضغط الكلاسيكية.
2. **قرص الدوران الشعقي ومقياس الحلقات**: قرص بصري/لمسي تفاعلي لحلقات ضغط الفينيل من 1.00 بوصة إلى 2.875 بوصة (`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`).
3. **مختبر تقييم Goldmine**: محرك تقييم حتمي من الحالة شبه الجديدة (NM) إلى الضعيفة (P) مع خصومات مستقلة لعيوب الوسائط والأغلفة وتثمين الاستبدال.
4. **خزنة الأسطوانات وويجت الشاشة الرئيسية**: قاعدة بيانات Room محلية تخزن أسطوانات الفينيل المقيمة مع تقييم استبدال مؤمن، استيراد/تصدير CSV آمن للصيغ، تصدير دفتر الأستاذ بنص عادي، وويجت الشاشة الرئيسية Jetpack Glance "Now Spinning & Crate Value".
5. **قارئ الماكرو Pro Gemini 2.5 Flash**: قراءة اختيارية لتشغيل deadwax مدعومة بالذكاء الاصطناعي (`gemini-2.5-flash` عبر Firebase AI Logic) لالتقاط صور الفلاش المائلة لأخدود التشغيل والملصقات المركزية.
6. **تقييم PDF والمزامنة السحابية متعددة المستأجرين الاختيارية**: تقارير تقييم خزنة تحمل علامة تجارية بصيغة PDF للتأمين وأرشيف التركات، بالإضافة إلى تسجيل دخول اختياري عبر Google Credential Manager متزامن مع قاعدة بيانات Cloud Firestore مخصصة (`wax-matrix`).

## سياسة الخصوصية

تلتزم WaxMatrix بخصوصية المستخدم والتخزين المحلي بدون إنترنت.
اقرأ سياستنا الكاملة في [PRIVACY_POLICY.md](PRIVACY_POLICY.md) أو عبر الإنترنت على [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix).

## تعليمات البناء

- **حزمة تطوير الصوفت وير (SDK)**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **بناء ملف APK للتصحيح**:
  ```bash
  ./gradlew assembleDebug
  ```
- **بناء ملف AAB لإصدار Play**:
  ```bash
  ./gradlew bundleRelease
  ```

## الترخيص

مرخص بموجب ترخيص Apache، الإصدار 2.0. راجع [LICENSE](LICENSE). حقوق النشر 2026 شركة Northfield Software LTD.
