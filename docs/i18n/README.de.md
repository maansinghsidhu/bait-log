# BaitLog (`com.northfield.baitlog`) — Deutsch

**Offline-EPA-Tankmischungsrechner, interaktiver Perimeter-Köderstations-Lageplan und Prüfbuch für Schädlingsbekämpfer.**

## Funktionen
- **Offline-EPA-Verdünnungs-Engine**: Kompatibel mit B&G 1-gal, Rückenspritzen 4-gal, Fahrzeugtanks und Termitizidgräben (`4 gal / 10 lfd. Fuß`), rechnet `fl oz / 1.000 sq ft`, `fl oz / gal` und `% fertiger Wirkstoff` mit automatischen EPA-Etikettengrenzen um.
- **Perimeter-Canvas mit Zoom**: Platzieren Sie nummerierte Köderstations-Pins (`S-01`, `S-02`…), wechseln Sie den Status (`Intakt`, `Teilbefressen`, `Leer`, `Beschädigt`) mit einem Tipp, setzen Sie Zugangspunkte (`E-01`) und zeichnen Sie Perimeterwände.
- **Prüfbuch & sichere Exporte**: Protokollieren Sie EPA-Reg.-Nr., Chargennummer, Zielschädling und Ausbringungsmethode. Exportieren Sie CSV-Dateien, textbasierte Lagepläne und lokal verschlüsselte JSON-Backups.
- **Dynamische Verknüpfungen & Glance-Widget**: Starten Sie direkt in Termitizidgräben, Perimeter-Bifenthrin oder Innengels und sehen Sie Stationszähler auf dem Startbildschirm.
- **BaitLog Pro (Google Play Billing v8)**: Schaltet EPA-Etiketten-OCR & Nachweisextraktion per Gemini 2.5 Flash KI, behördliche PDF-Prüfberichte mit Lizenznummer & Unterschrift, Verbrauchs-Heatmaps, Bestandsalarme und optionalen Firebase Cloud-Sync frei.

## Technologiestapel
- Kotlin, Jetpack Compose, Material 3 (`Archivo` + `Roboto Mono` `tnum`), Room (`exportSchema = true`), DataStore, Glance AppWidget, Google Play Billing v8 (`8.0.0`), Firebase AI Logic (`gemini-2.5-flash`), Identity Platform Tenant Auth + Cloud Firestore.

## Lizenz & Datenschutz
- [MIT-Lizenz](LICENSE)
- [Datenschutzbestimmungen](PRIVACY_POLICY.md)
