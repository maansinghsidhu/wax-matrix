# WaxMatrix — Decodificatore di matrici in vinile e deadwax

**WaxMatrix** è un'applicazione Android incentrata sull'offline, progettata per audiofili, collezionisti di dischi e cercatori di rarità per decodificare le incisioni della matrice del solco di uscita (deadwax), ispezionare le dimensioni degli anelli di stampa del vinile, calcolare valutazioni professionali delle condizioni Goldmine e gestire le collezioni di vinile localmente o tramite sincronizzazione cloud opzionale.

## Caratteristiche Principali

1. **Decodificatore di Matrici Deadwax Offline**: Corrisponde istantaneamente a matrici di runout incise, stabilimenti di stampa (Columbia Terre Haute, Monarch, Specialty, RCA, Capitol, RTI, QRP, GZ Media), ingegneri del taglio di lacca (RL, Porky, RVG, Wally, BG, KPG, TML) ed ere di stampa vintage.
2. **Quadrante Radiale e Calibro per Anelli del Piatto Gira-dischi**: Quadrante ottico/tattile interattivo per anelli di stampa in vinile da 1,00" a 2,875" (`RCA Deep Groove`, `Columbia Eye`, `Capitol Press Ring`, `Monarch / Specialty`, `Flat / DMM`).
3. **Laboratorio di Valutazione Goldmine**: Motore di classificazione deterministico da Near-Mint (NM) a Poor (P) con deduzioni indipendenti per difetti di supporto e copertina e stima di sostituzione.
4. **Crate Vault & Widget per la Schermata Iniziale**: Database Room locale che archivia i tuoi dischi in vinile valutati con stima di sostituzione assicurata, importazione/esportazione CSV sicura per formule, esportazione del registro in testo semplice e widget per la schermata iniziale Jetpack Glance "Now Spinning & Crate Value".
5. **Lettore Macro Pro Gemini 2.5 Flash**: Lettura macro opzionale delle runout deadwax basata sull'intelligenza artificiale (`gemini-2.5-flash` tramite Firebase AI Logic) per foto con flash angolate dei solchi di runout e delle etichette centrali.
6. **Stima in PDF e Sincronizzazione Cloud Multi-Tenant Opzionale**: Rapporti di valutazione Crate in PDF brandizzati per assicurazioni e archivi di successione, oltre all'accesso opzionale tramite Google Credential Manager sincronizzato con un database Cloud Firestore dedicato.

## Informativa sulla Privacy

WaxMatrix si impegna a rispettare la privacy degli utenti e la memorizzazione locale offline.
Leggi la nostra informativa completa in [PRIVACY_POLICY.md](PRIVACY_POLICY.md) o online su [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix).

## Istruzioni di Compilazione

- **SDK**: `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, JDK 17.
- **Compila APK di Debug**:
  ```bash
  ./gradlew assembleDebug
  ```
- **Compila AAB di Rilascio Play**:
  ```bash
  ./gradlew bundleRelease
  ```

## Licenza

Concesso in licenza sotto la Licenza Apache, Versione 2.0. Vedi [LICENSE](LICENSE). Copyright 2026 Northfield Software LTD.
