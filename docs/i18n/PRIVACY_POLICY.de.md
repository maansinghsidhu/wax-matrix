# Datenschutzrichtlinie — WaxMatrix

**Gültigkeitsdatum:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (`Maani Singh`)  
**Eingetragene Adresse:** 89 Queens Head Road, Birmingham, Großbritannien  
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com  
**Online-Richtlinien-URL:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

---

## 1. Lokale Offline-Speicherung

WaxMatrix ist so konzipiert, dass es vollständig offline funktioniert, ohne dass ein Konto oder eine Internetverbindung erforderlich ist:

- Deadwax-Matrix-Parsing, Pressring-Abgleich, Goldmine-Defekt-Grading und Crate-Bewertung laufen lokal auf Ihrem Gerät.
- Gespeicherte Schallplatten und Benutzereinstellungen (wie Material You Dynamic Color) werden lokal auf Ihrem Gerät mithilfe von Android Room und Jetpack DataStore gespeichert.
- WaxMatrix enthält **keine Werbe-SDKs von Drittanbietern** und **keine Verhaltensanalyse-Tracker**.

## 2. Kamera- und Fotozugriff (Optional)

- **Kameraberechtigung (`android.permission.CAMERA`)**: Wird nur angefordert, wenn Sie im Goldmine-Grading-Labor auf **Foto aufnehmen** tippen, um Vinyl-Runout-Rillen oder Center-Labels zu fotografieren.
- **Foto-Auswahl**: Verwendet die datenschutzfreundliche Foto-Auswahl von Android, sodass WaxMatrix nur Zugriff auf das von Ihnen ausgewählte spezifische Bild erhält.
- Ausgewählte Bilder verbleiben auf Ihrem Gerät, es sei denn, Sie starten explizit einen **Pro Gemini 2.5 Flash KI-Scan**.

## 3. Optionaler KI-Deadwax-Makro-Reader (Pro-Funktion)

- Wenn Sie Abonnent von **WaxMatrix Pro** sind und manuell auf **Deadwax-Foto analysieren** tippen, werden Ihr ausgewähltes Foto und die optionale Notizblock-Notiz über TLS per Firebase AI Logic an das `gemini-2.5-flash`-Modell von Google gesendet, ausschließlich um Deadwax-Matrix-Strings, Presswerkdetails und Ringlehnenhinweise zu extrahieren.
- Wenn Sie offline sind oder kein Foto bereitgestellt haben, greift WaxMatrix auf einen On-Device-Vorschau-Decoder zurück, ohne Daten zu übertragen.

## 4. Optionale Cloud-Synchronisierung und Authentifizierung

- Sie können sich optional mit Ihrem Google-Konto über den Android Credential Manager anmelden (Identity Platform Mandant `wax-matrix-cxeg5`) und Ihren Crate Vault in unserer dedizierten Cloud Firestore-Datenbank (`wax-matrix`) sichern.
- Cloud-Synchronisierungsdaten sind ausschließlich auf Ihre authentifizierte Benutzer-ID (`uid`) innerhalb des Mandanten und der Datenbank `wax-matrix` beschränkt.
- Sie können sich jederzeit in den Einstellungen abmelden oder die Löschung Ihrer in der Cloud synchronisierten Datensätze beantragen, indem Sie sich an `maanindersinghsidhu@gmail.com` wenden.

## 5. Google Play Billing

- In-App-Abonnements (`waxmatrix_pro_monthly`, `waxmatrix_pro_yearly`) und Lifetime-Pässe (`waxmatrix_pro_lifetime`) werden sicher über **Google Play Billing** abgewickelt. WaxMatrix erfasst oder speichert keine Zahlungskartennummern oder Rechnungsadressen.

## 6. Datenschutz für Kinder und Kontakt

- WaxMatrix ist für ein allgemeines Publikum und Sammler gedacht und sammelt nicht wissentlich personenbezogene Daten von Kindern unter 13 Jahren (oder dem in Ihrer Jurisdiktion geltenden Alter).

Bei Fragen zum Datenschutz, Anträgen auf Datenlöschung oder Support wenden Sie sich an:  
**Northfield Software LTD**  
89 Queens Head Road, Birmingham, Großbritannien  
E-Mail: `maanindersinghsidhu@gmail.com`
