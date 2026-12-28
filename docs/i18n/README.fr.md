# BaitLog (`com.northfield.baitlog`) — Français

**Calculateur hors ligne de dilution de bouillie EPA, plan interactif de stations d'appât périmétriques et registre de conformité pour techniciens 3D (nuisibles).**

## Fonctionnalités
- **Moteur de dilution EPA hors ligne** : Compatible avec pulvérisateurs B&G 1 gal, dos 4 gal, camions 50/100 gal et tranchées termiticides (`4 gal / 10 pi linéaires`), convertissant `fl oz / 1 000 pi²`, `fl oz / gal` et `% de matière active final` avec limites automatiques d'étiquette EPA.
- **Canvas périmétrique avec zoom** : Placez des repères numérotés de stations d'appât (`S-01`, `S-02`…), changez le statut (`Intacte`, `Partielle`, `Vide`, `Endommagée`) d'un toque, ajoutez des points d'entrée (`E-01`) et dessinez des murs périmétriques.
- **Registre de conformité et exports sécurisés** : Enregistrez le N° d'enreg. EPA, N° de lot, nuisible cible et méthode d'application. Exportez des fichiers CSV, plans textuels et sauvegardes JSON chiffrés localement.
- **Raccourcis dynamiques et widget Glance** : Lancez directement les tranchées termiticides, la bifenthrine périmétrique ou le gel intérieur, et visualisez les stations sur l'écran d'accueil.
- **BaitLog Pro (Google Play Billing v8)** : Débloque l'OCR d'étiquettes EPA et l'extraction de preuves par IA Gemini 2.5 Flash, les rapports PDF de conformité avec numéro de licence et signature, les cartes thermiques, les alertes de stock et la synchro cloud optionnelle.

## Stack Technologique
- Kotlin, Jetpack Compose, Material 3 (`Archivo` + `Roboto Mono` `tnum`), Room (`exportSchema = true`), DataStore, Glance AppWidget, Google Play Billing v8 (`8.0.0`), Firebase AI Logic (`gemini-2.5-flash`), Identity Platform Tenant Auth + Cloud Firestore.

## Licence & Confidentialité
- [Licence MIT](LICENSE)
- [Politique de Confidentialité](PRIVACY_POLICY.md)
