# Datenschutzbestimmungen — BaitLog (`com.northfield.baitlog`)

**Inkrafttreten:** 28. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Registrierte Anschrift:** 89 Queens Head Road, Birmingham, Vereinigtes Königreich  
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com  
**Online-Richtlinie:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log

## 1. Lokale Speicherung und Offline-First
BaitLog speichert Ihre Einsatzorte, Koordinaten von Stationspins, Ausschlussmarker, EPA-Sprühprotokolle, Chemikalienbestände und Techniker-Lizenzprofile **lokal auf Ihrem Gerät** über Android Room und DataStore. Tankmischungsberechnungen, Perimetermapping, CSV/JSON-Exporte und PDF-Berichte funktionieren zu 100 % offline ohne Benutzerkonto.

## 2. Google-Anmeldung und optionale Cloud-Synchronisierung (Pro)
Wenn Sie sich in den Einstellungen mit Google anmelden, um Daten geräteübergreifend zu synchronisieren, authentifiziert sich BaitLog über Google Credential Manager und einen mandantenisolierten Firebase Authentication Tenant (`bait-log-k8j5g`). Ihre Immobilien und Protokolle werden streng unter Ihrer Benutzer-ID (`/users/{uid}/...`) in Cloud Firestore (`bait-log`) gespeichert. Sie können sich jederzeit abmelden und BaitLog weiterhin lokal nutzen.

## 3. Kamera und KI-Etikettenscanner (Pro)
BaitLog fordert die Berechtigung `android.permission.CAMERA` nur an, wenn Sie im EPA-Etiketten- und Nachweisscanner auf **Foto aufnehmen** tippen. Aufgenommene oder aus der Galerie ausgewählte Fotos werden ausschließlich an Google Firebase AI Logic (`gemini-2.5-flash`) gesendet, um EPA-Registrierungsnummern, Wirkstoffe, Verdünnungsraten und Behandlungsnotizen zu extrahieren, und werden nicht für Werbezwecke verwendet.

## 4. Zahlungen (Google Play Billing)
Optionale BaitLog Pro-Abonnements (`5,99 $/Mo.`, `39,99 $/Jahr`) und die dauerhafte Freischaltung (`69,99 $`) werden ausschließlich über Google Play Billing abwickelt. Northfield Software LTD empfängt oder speichert niemals Ihre Zahlungskartendaten.

## 5. Datenlöschung und Kontakt
Um die Löschung in der Cloud synchronisierter Daten zu beantragen oder Datenschutzfragen zu stellen, senden Sie eine E-Mail an **maanindersinghsidhu@gmail.com**.
