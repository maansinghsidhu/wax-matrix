# WaxMatrix — Décodeur de matrice de vinyle et de deadwax

**WaxMatrix** est une application Android conçue d'abord hors ligne, destinée aux audiophiles, collectionneurs de disques et chineurs pour décoder les gravures de matrices de runout (deadwax), inspecter les dimensions des anneaux de pressage de vinyle, calculer des notes de condition Goldmine professionnelles et gérer les collections de vinyle localement ou via une synchronisation cloud optionnelle.

## Fonctionnalités Clés

1. **Décodeur de Matrice Deadwax Hors Ligne**: Correspond instantanément aux matrices de runout gravées, usines de pressage (Columbia Terre Haute, Monarch, Specialty, RCA, Capitol, RTI, QRP, GZ Media), ingénieurs de gravure de laque (RL, Porky, RVG, Wally, BG, KPG, TML) et époques de pressage vintage.
2. **Cadran Radial et Jauge d'Anneau de Plateau Tourne-disque**: Cadran optique/tactile interactif d'anneaux de pressage de vinyle de 1.00" à 2.875" (`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`).
3. **Laboratoire de Notation Goldmine**: Moteur de notation déterministe de Near-Mint (NM) à Poor (P) avec déductions indépendantes des défauts de média et de pochette et évaluation de remplacement.
4. **Crate Vault & Widget d'Écran d'Accueil**: Base de données Room locale stockant vos disques vinyles notés avec évaluation de remplacement assurée, importation/exportation CSV sécurisée par formule, exportation de grand livre en texte brut et widget d'écran d'accueil Jetpack Glance "Now Spinning & Crate Value".
5. **Lecteur Macro Pro Gemini 2.5 Flash**: Lecture macro optionnelle de runout deadwax alimentée par l'IA (`gemini-2.5-flash` via Firebase AI Logic) pour les photos avec flash en angle des rainures de runout et des étiquettes centrales.
6. **Évaluation en PDF et Synchronisation Cloud Multi-Tenant Optionnelle**: Rapports d'évaluation Crate en PDF marqués pour les assurances et les archives de succession, plus une connexion optionnelle via Google Credential Manager synchronisée avec une base de données Cloud Firestore dédiée.

## Politique de Confidentialité

WaxMatrix s'engage à respecter la confidentialité des utilisateurs et le stockage local hors ligne.
Lisez notre politique complète dans [PRIVACY_POLICY.md](PRIVACY_POLICY.md) ou en ligne sur [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix).

## Instructions de Compilation

- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **Compiler l'APK de Débogage**:
  ```bash
  ./gradlew assembleDebug
  ```
- **Compiler l'AAB de Version Play**:
  ```bash
  ./gradlew bundleRelease
  ```

## Licence

Sous licence Apache, Version 2.0. Voir [LICENSE](LICENSE). Copyright 2026 Northfield Software LTD.
