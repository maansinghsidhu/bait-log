# BaitLog (`com.northfield.baitlog`) — Guida in italiano

**Calcolatore di diluizione per miscele EPA offline, mappa interattiva delle stazioni di esca perimetrali e registro di conformità sul campo per tecnici di disinfestazione.**

## Funzionalità
- **Motore di diluizione EPA offline**: Supporta B&G da 1 gal, zaino da 4 gal, motopompe da 50/100 gal e trincee antitermiti lineari (`4 gal / 10 ft lineari`), convertendo `fl oz / 1.000 sq ft`, `fl oz / gal` e `% di IA finito` con limiti automatici di etichetta EPA.
- **Canvas perimetrale interattivo**: Posiziona pin numerati per stazioni di roditori (`S-01`, `S-02`...), cambia stato (`Intatta`, `Consumo parziale`, `Vuota`, `Danneggiata`) con un tocco, posiziona marcatori di accesso (`E-01`) e disegna muri perimetrali.
- **Registro di conformità ed esportazione**: Registra numero EPA, lotto, parassita bersaglio e metodo di applicazione. Esporta log CSV sicuri, mappe di attività testuali e backup JSON offline.
- **Collegamenti rapidi app e widget Glance**: Avvia direttamente le preimpostazioni per trincea antitermiti, Bifentrin perimetrale o gel interno, e visualizza i conteggi delle stazioni sulla schermata iniziale.
- **BaitLog Pro (Google Play Billing v8)**: Sblocca OCR etichette EPA con Gemini 2.5 Flash, report PDF di conformità statale con numero di licenza e firma, mappe di calore commerciali, avvisi di scorte chimiche e sincronizzazione Firebase Cloud Sync opzionale.

## Stack tecnologico
- Kotlin, Jetpack Compose, Material 3 (`Archivo` + `Roboto Mono` `tnum`), Room (`exportSchema = true`), DataStore, Glance AppWidget, Google Play Billing v8 (`8.0.0`), Firebase AI Logic (`gemini-2.5-flash`), Identity Platform Tenant Auth + Cloud Firestore.

## Licenza e privacy
- [Licenza MIT](LICENSE)
- [Informativa sulla privacy](PRIVACY_POLICY.md)
