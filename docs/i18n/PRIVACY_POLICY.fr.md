# Politique de Confidentialité — BaitLog (`com.northfield.baitlog`)

**Date d'entrée en vigueur :** 28 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**E-mail de contact :** maanindersinghsidhu@gmail.com  
**Politique en ligne :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log

## 1. Stockage local et mode hors ligne (Offline-First)
BaitLog stocke vos sites d'intervention, coordonnées de repères de stations, points d'exclusion, registres de pulvérisation EPA, inventaire de produits et profil de licence d'applicateur **localement sur votre appareil** via Android Room et DataStore. Les calculs de bouillie, le cartographie périmétrique, les exports CSV/JSON et les rapports PDF fonctionnent à 100 % hors ligne sans aucun compte.

## 2. Connexion Google et Synchronisation Cloud optionnelle (Pro)
Si vous choisissez de vous connecter avec Google dans les Paramètres pour synchroniser vos données entre plusieurs appareils, BaitLog s'authentifie via Google Credential Manager et un locataire isolé Firebase Authentication (`bait-log-k8j5g`). Vos propriétés et registres sont stockés strictement sous votre ID utilisateur (`/users/{uid}/...`) dans Cloud Firestore (`bait-log`). Vous pouvez vous déconnecter à tout moment et continuer à utiliser BaitLog localement.

## 3. Appareil photo et Scanner d'étiquettes IA (Pro)
BaitLog demande l'autorisation `android.permission.CAMERA` uniquement lorsque vous touchez **Prendre une photo** dans le scanner d'étiquettes et de preuves EPA. Les photos capturées ou sélectionnées dans la galerie sont envoyées exclusivement à Google Firebase AI Logic (`gemini-2.5-flash`) pour extraire les numéros d'enregistrement EPA, matières actives, taux de dilution et notes de traitement, et ne sont pas utilisées à des fins publicitaires.

## 4. Paiements (Google Play Billing)
Les abonnements optionnels BaitLog Pro (`5,99 $/mois`, `39,99 $/an`) et l'achat définitif (`69,99 $`) sont traités exclusivement par Google Play Billing. Northfield Software LTD ne reçoit ni ne stocke jamais les détails de votre carte bancaire.

## 5. Suppression des données et contact
Pour demander la suppression des données synchronisées dans le cloud ou poser des questions sur la confidentialité, envoyez un e-mail à **maanindersinghsidhu@gmail.com**.
