# Politique de Confidentialité — WaxMatrix

**Date d'Entrée en Vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (`Maani Singh`)  
**Adresse Enregistrée :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**E-mail de Contact :** maanindersinghsidhu@gmail.com  
**URL de la Politique en Ligne :** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

---

## 1. Stockage Local Prioritaire Hors Ligne

WaxMatrix est conçu pour fonctionner entièrement hors ligne sans nécessiter de compte ni de connexion Internet :

- L'analyse de matrice deadwax, la correspondance des anneaux de pressage, la notation des défauts Goldmine et l'évaluation de crate s'exécutent localement sur votre appareil.
- Les disques vinyles enregistrés et les préférences utilisateur (telles que la couleur dynamique Material You) sont stockés localement sur votre appareil à l'aide d'Android Room et de Jetpack DataStore.
- WaxMatrix ne contient **aucun SDK publicitaire tiers** et **aucun traqueur d'analyse comportementale**.

## 2. Accès à la Caméra et aux Photos (Optionnel)

- **Autorisation de Caméra (`android.permission.CAMERA`)** : Demandée uniquement lorsque vous appuyez sur **Capturer une Photo** dans le Laboratoire de Notation Goldmine pour photographier les rainures de runout de vinyle ou les étiquettes centrales.
- **Sélecteur de Photos** : Utilise le sélecteur de photos respectueux de la vie privée d'Android afin que WaxMatrix ne reçoive l'accès qu'à l'image spécifique que vous sélectionnez.
- Les images sélectionnées restent sur votre appareil, sauf si vous lancez explicitement un **Scan IA Pro Gemini 2.5 Flash**.

## 3. Lecteur Macro Deadwax IA Optionnel (Fonctionnalité Pro)

- Lorsque vous êtes abonné à **WaxMatrix Pro** et que vous appuyez manuellement sur **Analyser la Photo Deadwax**, votre photo sélectionnée et l'indice optionnel du bloc-notes sont envoyés via TLS via Firebase AI Logic au modèle `gemini-2.5-flash` de Google exclusivement pour extraire les chaînes de matrice deadwax, les détails de l'usine de pressage et les indices de jauge d'anneau.
- Si vous êtes hors ligne ou n'avez pas préparé de photo, WaxMatrix se rabat sur un décodeur de prévisualisation sur l'appareil sans transmettre de données.

## 4. Synchronisation Cloud Optionnelle et Authentification

- Vous pouvez choisir de vous connecter en option avec votre compte Google via Android Credential Manager (locataire Identity Platform `wax-matrix-cxeg5`) et de sauvegarder votre Crate Vault sur notre base de données Cloud Firestore dédiée (`wax-matrix`).
- Les données de synchronisation cloud sont strictement limitées à votre ID utilisateur authentifié (`uid`) dans le locataire et la base de données `wax-matrix`.
- Vous pouvez vous déconnecter à tout moment depuis les Paramètres ou demander la suppression de vos enregistrements synchronisés dans le cloud en contactant `maanindersinghsidhu@gmail.com`.

## 5. Facturation Google Play

- Les abonnements intégrés (`waxmatrix_pro_monthly`, `waxmatrix_pro_yearly`) et les pass à vie (`waxmatrix_pro_lifetime`) sont traités en toute sécurité par la **Facturation Google Play**. WaxMatrix ne collecte ni ne stocke les numéros de carte de paiement ou les adresses de facturation.

## 6. Confidentialité des Enfants et Contact

- WaxMatrix est destiné au grand public et aux collectionneurs et ne collecte pas sciemment d'informations personnelles auprès d'enfants de moins de 13 ans (ou de l'âge applicable dans votre juridiction).

Pour toute question relative à la confidentialité, demande de suppression de données ou support, contactez :  
**Northfield Software LTD**  
89 Queens Head Road, Birmingham, Royaume-Uni  
E-mail : `maanindersinghsidhu@gmail.com`
