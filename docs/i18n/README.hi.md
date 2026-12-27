# WaxMatrix — विनाइल प्रेस ग्रेडर और डेडवैक्स मैट्रिक्स डिकोडर

**WaxMatrix** ऑडियोफाइल, रिकॉर्ड संग्रहकर्ताओं और क्रेट डिगर्स के लिए डिज़ाइन किया गया एक ऑफ़लाइन-प्रथम Android ऐप है, जो डेडवैक्स रनआउट मैट्रिक्स नक्काशी (etchings) को डिकोड करने, विनाइल प्रेसिंग रिंग के व्यास की जांच करने, पेशेवर गोल्डमाइन (Goldmine) स्थिति ग्रेड की गणना करने और स्थानीय रूप से या वैकल्पिक क्लाउड सिंक के माध्यम से विनाइल संग्रह को प्रबंधित करने में मदद करता है।

## मुख्य विशेषताएँ

1. **ऑफ़लाइन डेडवैक्स मैट्रिक्स डिकोडर**: रनआउट नक्काशी स्टैम्पर, प्रेसिंग प्लांट (Columbia Terre Haute, Monarch, Specialty, RCA, Capitol, RTI, QRP, GZ Media), लैकर कटिंग इंजीनियर (RL, Porky, RVG, Wally, BG, KPG, TML) और विंटेज प्रेसिंग युग का तुरंत मिलान करता है।
2. **टर्नटेबल प्लैटर रेडियल डायल और रिंग गेज**: हैप्टिक टिक के साथ इंटरैक्टिव 1.00" से 2.875" विनाइल प्रेसिंग रिंग ऑप्टिकल/हैप्टिक डायल (`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`)।
3. **गोल्डमाइन ग्रेडिंग लैब**: स्वतंत्र मीडिया और स्लीव दोष कटौती तथा प्रतिस्थापन मूल्यांकन के साथ नियर-मिंट (NM) से पुअर (P) ग्रेडिंग कैलकुलेटर।
4. **क्रेट वॉल्ट और होम विजेट**: बीमाकृत प्रतिस्थापन मूल्यांकन, फ़ॉर्मूला-सुरक्षित CSV आयात/निर्यात, प्लेन-टेक्स्ट लेज़र निर्यात और Jetpack Glance "Now Spinning & Crate Value" होम-स्क्रीन विजेट वाला स्थानीय Room डेटाबेस।
5. **Pro Gemini 2.5 Flash मैक्रो रीडर**: रनआउट ग्रूव और सेंटर लेबल की तिरछी फ़्लैश फ़ोटो के लिए वैकल्पिक AI-संचालित मैक्रो डेडवैक्स रीडर (`gemini-2.5-flash` Firebase AI Logic के माध्यम से)।
6. **PDF मूल्यांकन और वैकल्पिक मल्टी-टेनेंट क्लाउड सिंक**: बीमा और एस्टेट अभिलेखागार के लिए ब्रांडेड PDF क्रेट मूल्यांकन रिपोर्ट, तथा समर्पित Firestore डेटाबेस (`wax-matrix`) के साथ वैकल्पिक Google Credential Manager साइन-इन।

## गोपनीयता नीति

WaxMatrix उपयोगकर्ता की गोपनीयता और ऑफ़लाइन-प्रथम स्थानीय भंडारण के लिए प्रतिबद्ध है।
हमारी पूरी नीति [PRIVACY_POLICY.hi.md](PRIVACY_POLICY.hi.md) में या ऑनलाइन [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix) पर पढ़ें।

## बिल्ड निर्देश

- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **Debug APK बनाएँ**:
  ```bash
  ./gradlew assembleDebug
  ```
- **Release Play AAB बनाएँ**:
  ```bash
  ./gradlew bundleRelease
  ```

## लाइसेंस

Apache License, Version 2.0 के तहत लाइसेंस प्राप्त। कॉपीराइट 2026 Northfield Software LTD।
