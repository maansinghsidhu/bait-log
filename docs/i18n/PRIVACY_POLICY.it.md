# Informativa sulla privacy — BaitLog (`com.northfield.baitlog`)

**Data di entrata in vigore:** 28 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo registrato:** 89 Queens Head Road, Birmingham, Regno Unito  
**Email di contatto:** maanindersinghsidhu@gmail.com  
**Informativa online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log

## 1. Archiviazione locale e offline-first
BaitLog memorizza i siti di servizio, le coordinate dei pin delle stazioni di esca, i marcatori di esclusione, i registri di irrorazione EPA, l'inventario chimico e il profilo con licenza **localmente sul tuo dispositivo** tramite Android Room e DataStore. I calcoli delle miscele, la mappatura perimetrale, le esportazioni CSV/JSON e i report PDF operano al 100% offline senza account.

## 2. Accesso Google facoltativo e sincronizzazione cloud (Pro)
Se scegli di accedere con Google nelle impostazioni per sincronizzare i record tra dispositivi, BaitLog si autentica tramite Google Credential Manager e un tenant Firebase isolato (`bait-log-k8j5g`). Le proprietà del sito e i registri EPA sono memorizzati rigorosamente sotto il tuo ID utente autenticato (`/users/{uid}/...`) in Cloud Firestore (`bait-log`). Puoi disconnetterti in qualsiasi momento e continuare a usare BaitLog localmente.

## 3. Fotocamera e scanner IA per etichette (Pro)
BaitLog richiede `android.permission.CAMERA` solo quando tocchi **Scatta foto** nello scanner IA. Le foto catturate o selezionate dalla galleria vengono inviate esclusivamente a Google Firebase AI Logic (`gemini-2.5-flash`) per estrarre numeri di registrazione EPA, ingredienti attivi, tassi di diluizione e note di trattamento, e non vengono utilizzate per scopi pubblicitari.

## 4. Pagamenti (Google Play Billing)
Gli abbonamenti opzionali a BaitLog Pro (`$5,99/mese`, `$39,99/anno`) e lo sblocco a vita (`$69,99`) sono elaborati esclusivamente da Google Play Billing. Northfield Software LTD non riceve né memorizza i dati della tua carta di pagamento.

## 5. Cancellazione dei dati e contatti
Per richiedere la cancellazione dei record sincronizzati sul cloud o per domande sulla privacy, invia un'email a **maanindersinghsidhu@gmail.com**.
