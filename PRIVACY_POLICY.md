# Privacy Policy — WaxMatrix

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (`Maani Singh`)  
**Registered Address:** 89 Queens Head Road, Birmingham, UK  
**Contact Email:** maanindersinghsidhu@gmail.com  
**Online Policy URL:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

---

## 1. Offline-First Local Storage

WaxMatrix is designed to work completely offline without requiring an account or internet connection:

- Deadwax matrix parsing, pressing-ring matching, Goldmine defect grading, and crate valuation run locally on your device.
- Saved vinyl records and user preferences (such as Material You dynamic color) are stored locally on your device using Android Room and Jetpack DataStore.
- WaxMatrix contains **no third-party advertising SDKs** and **no behavioral analytics trackers**.

## 2. Camera & Photo Access (Optional)

- **Camera Permission (`android.permission.CAMERA`)**: Requested only when you tap **Capture Photo** in the Goldmine Grading Lab to photograph vinyl runout grooves or center labels.
- **Photo Picker**: Uses Android's privacy-preserving Photo Picker so WaxMatrix receives access only to the specific image you select.
- Selected images remain on your device unless you explicitly initiate a **Pro Gemini 2.5 Flash AI Scan**.

## 3. Optional AI Deadwax Macro Reader (Pro Feature)

- When you are subscribed to **WaxMatrix Pro** and manually tap **Analyze Deadwax Photo**, your selected photo and optional scratchpad hint are sent over TLS via Firebase AI Logic to Google's `gemini-2.5-flash` model solely to extract deadwax matrix strings, pressing plant details, and ring gauge hints.
- If you are offline or have not staged a photo, WaxMatrix falls back to an on-device preview decoder without transmitting data.

## 4. Optional Cloud Sync & Authentication

- You may choose to sign in optionally with your Google account via Android Credential Manager (Identity Platform tenant `wax-matrix-cxeg5`) and back up your Crate Vault to our dedicated Cloud Firestore database (`wax-matrix`).
- Cloud sync data is scoped exclusively to your authenticated user ID (`uid`) inside the `wax-matrix` tenant and database.
- You can sign out at any time from Settings, or request deletion of your cloud-synced records by contacting `maanindersinghsidhu@gmail.com`.

## 5. Google Play Billing

- In-app subscriptions (`waxmatrix_pro_monthly`, `waxmatrix_pro_yearly`) and lifetime passes (`waxmatrix_pro_lifetime`) are processed securely by **Google Play Billing**. WaxMatrix does not collect or store payment card numbers or billing addresses.

## 6. Children's Privacy & Contact

WaxMatrix is intended for general audiences and collectors and does not knowingly collect personal information from children under 13 (or the applicable age in your jurisdiction).

For privacy questions, data deletion requests, or support, contact:  
**Northfield Software LTD**  
89 Queens Head Road, Birmingham, UK  
Email: `maanindersinghsidhu@gmail.com`
