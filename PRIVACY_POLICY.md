# Privacy Policy — BaitLog (`com.northfield.baitlog`)

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (Maani Singh)  
**Registered Address:** 89 Queens Head Road, Birmingham, UK  
**Contact Email:** maanindersinghsidhu@gmail.com  
**Online Policy:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log

## 1. Offline-First & Local Data Storage
BaitLog stores your service sites, bait-station pin coordinates, exclusion markers, EPA spray logs, chemical inventory, and applicator license profile **locally on your device** using Android Room and DataStore. Core tank-mix calculations, perimeter mapping, CSV/JSON exports, and PDF compliance reports operate 100% offline without an account.

## 2. Optional Google Sign-In & Cloud Sync (Pro)
If you choose to sign in with Google in Settings to sync records across devices, BaitLog authenticates via Google Credential Manager and a tenant-isolated Firebase Authentication tenant (`bait-log-k8j5g`). Your site properties and EPA spray logs are stored strictly under your authenticated user ID (`/users/{uid}/...`) in Cloud Firestore (`bait-log`). You may sign out at any time and continue using BaitLog locally.

## 3. Camera & AI Label Scanner (Pro)
BaitLog requests `android.permission.CAMERA` only when you tap **Take Photo** inside the AI EPA Label & Pest Evidence Scanner. Captured photos or selected gallery images are sent solely to Google Firebase AI Logic (`gemini-2.5-flash`) to extract EPA registration numbers, active ingredients, dilution rates, and structured treatment notes, and are not used for advertising.

## 4. Payments (Google Play Billing)
Optional BaitLog Pro subscriptions (`$5.99/mo`, `$39.99/yr`) and the lifetime unlock (`$69.99`) are processed exclusively by Google Play Billing. Northfield Software LTD never receives or stores your payment card details.

## 5. Data Deletion & Contact
- **In-App Cloud & Account Deletion:** If you opted into optional Google Sign-In & Cloud Sync, open **Settings -> Optional Multi-Device Cloud Sync -> Delete Cloud Account & Data** to permanently delete your Firestore records (`users/{uid}/...` in database `bait-log`) and tenant authentication account directly from BaitLog. Local device data can be cleared anytime via Android System Settings or uninstalling the app.
- **Web Request & Support:** Submit deletion requests online at https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log or email **maanindersinghsidhu@gmail.com**.
