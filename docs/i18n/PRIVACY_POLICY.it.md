# Informativa sulla Privacy — WaxMatrix

**Data di Efficacia:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`Maani Singh`)  
**Indirizzo Registrato:** 89 Queens Head Road, Birmingham, Regno Unito  
**E-mail di Contatto:** maanindersinghsidhu@gmail.com  
**URL della Politica Online:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

---

## 1. Memorizzazione Locale Offline Prioritaria

WaxMatrix è progettato per funzionare completamente offline senza richiedere un account o una connessione a Internet:

- L'analisi della matrice deadwax, la corrispondenza degli anelli di stampa, la classificazione dei difetti Goldmine e la valutazione della collezione vengono eseguite localmente sul tuo dispositivo.
- I dischi in vinile salvati e le preferenze dell'utente (come il colore dinamico Material You) vengono memorizzati localmente sul tuo dispositivo utilizzando Android Room e Jetpack DataStore.
- WaxMatrix non contiene **alcun SDK pubblicitario di terze parti** e **alcun tracker di analisi comportamentale**.

## 2. Accesso a Fotocamera e Foto (Opzionale)

- **Autorizzazione Fotocamera (`android.permission.CAMERA`)**: Richiesta solo quando tocchi **Cattura Foto** nel Laboratorio di Valutazione Goldmine per fotografare i solchi di runout del vinile o le etichette centrali.
- **Selettore Foto**: Utilizza il selettore foto di Android che preserva la privacy in modo che WaxMatrix ricevi accesso solo all'immagine specifica selezionata.
- Le immagini selezionate rimangono sul tuo dispositivo a meno che tu non avvii esplicitamente una **Scansione IA Pro Gemini 2.5 Flash**.

## 3. Lettore Macro Deadwax IA Opzionale (Funzione Pro)

- Quando sei abbonato a **WaxMatrix Pro** e tocchi manualmente **Analizza Foto Deadwax**, la tua foto selezionata e l'eventuale nota di testo opzionale vengono inviate tramite TLS tramite Firebase AI Logic al modello `gemini-2.5-flash` di Google esclusivamente per estrarre le stringhe della matrice deadwax, i dettagli dello stabilimento di stampa e i suggerimenti sul calibro degli anelli.
- Se sei offline o non hai preparato una foto, WaxMatrix ripiega su un decodificatore di anteprima sul dispositivo senza trasmettere dati.

## 4. Sincronizzazione Cloud Opzionale e Autenticazione

- Puoi scegliere di accedere facoltativamente con il tuo account Google tramite Android Credential Manager (tenant Identity Platform `wax-matrix-cxeg5`) ed eseguire il backup del tuo Crate Vault sul nostro database Cloud Firestore dedicato (`wax-matrix`).
- I dati di sincronizzazione cloud sono limitati esclusivamente al tuo ID utente autenticato (`uid`) all'interno del tenant e del database `wax-matrix`.
- Puoi disconnetterti in qualsiasi momento dalle Impostazioni o richiedere la cancellazione dei tuoi record sincronizzati nel cloud contattando `maanindersinghsidhu@gmail.com`.

## 5. Fatturazione di Google Play

- Gli abbonamenti in-app (`waxmatrix_pro_monthly`, `waxmatrix_pro_yearly`) e i pass a vita (`waxmatrix_pro_lifetime`) sono elaborati in modo sicuro da **Google Play Billing**. WaxMatrix non raccoglie né memorizza numeri di carte di pagamento o indirizzi di fatturazione.

## 6. Privacy dei Minori e Contatti

- WaxMatrix è destinato a un pubblico generale e ai collezionisti e non raccoglie consapevolmente informazioni personali da minori di 13 anni (o dall'età applicabile nella tua giurisdizione).

Per domande sulla privacy, richieste di cancellazione dei dati o supporto, contatta:  
**Northfield Software LTD**  
89 Queens Head Road, Birmingham, Regno Unito  
E-mail: `maanindersinghsidhu@gmail.com`
