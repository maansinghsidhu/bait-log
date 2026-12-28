# BaitLog (`bait-log`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #66 of 150 (Wave 3 · Position #6/30)
- **Package ID:** `com.northfield.baitlog`
- **Google Play Title (`<= 30` chars):** `BaitLog: Pest Dilution & Map`
- **Cluster & Pillar:** `A3` — Mobile Field Services, Property Inspection, Cleaning & Specialty Technicians (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `bait-log-k8j5g`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `bait-log`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline EPA tank-mix math, perimeter bait-station maps, and compliance reports.
- **Competitor Gap Verified:** Pest control field apps like Syngenta's mixing tool get ~3.3 stars due to login/loading bugs, while all-in-one suites like QuoteIQ/PestPro cost $30-$299/mo and fail in basements or rural crawlspaces when techs need fast tank-mix dilution math and perimeter bait-station mapping.
- **Primary ASO Keyword:** `pest control dilution calculator`
- **Secondary ASO Keywords:** `bait station map app`, `pest spray mix app`, `EPA treatment log android`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Spatial Pan/Zoom Site Perimeter Canvas & Sticky EPA Dose Drawer**
- **Design Archetype:** Swiss Utility
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F6F7F4` · Dark Surface: `#121410`
  - Primary Accent: `#D97706` · Secondary Accent: `#15803D`
- **Typography Pairing:** Archivo (Industrial headers) + Roboto Mono (EPA Reg #, oz/gal & station IDs tnum) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Custom Compose Canvas pan/zoom perimeter site map where techs drop numbered bait-station pins, cycle consumption states with one tap, and draw exclusion/entry-point markers.
- **Native Android Superpower:** Dynamic App Shortcuts for favorite tank-mix recipes (Termiticide Trench, Perimeter Bifenthrin, Interior Gel) and Android Share Sheet export of station activity maps.
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
EPA label tank-mix dilution engine converting active ingredient rate (fl oz / 1,000 sq ft, % finished spray, linear-ft trenching) across backpack (4 gal), B&G (1 gal), and truck power rigs (50-100 gal) while logging EPA Reg #, lot/batch, target pest, and application method, paired with interactive 2D perimeter bait-station pin status tracker (Intact, Partial Feed, Empty, Damaged).

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- Offline EPA spray tank-mix dilution calculator (1-gal B&G, 4-gal backpack, truck tank, trench linear-ft)
- Interactive 2D property sketchpad for dropping numbered rodent bait-station & trap pins
- EPA Reg #, active ingredient %, and target pest logbook with zero account required
- Instant CSV/text treatment summary export for quick compliance records

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`baitlog_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`baitlog_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`baitlog_pro_lifetime`): `$69.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) jug-label EPA Reg # OCR & dilution rate JSON extractor
- Firebase Auth & Named Cloud Firestore sync for commercial audit trails across route technicians
- State-compliance-ready PDF Pest Treatment & Bait Station Map report with technician license # and signature
- Commercial restaurant/warehouse bait-consumption trend heatmaps and chemical inventory depletion alerts
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  EPA product label & pest-evidence extractor via Firebase AI Logic (gemini-2.5-flash): extracts EPA Reg #, active ingredient %, and min/max dilution rates from photographed jug labels or identifies pest droppings/damage photos into structured JSON treatment notes.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`pest_accounts`, `bait_maps`, `epa_spray_logs`, `chemical_catalog`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `e2e-feature-qa`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-tank-dilution-rate-calculation.yaml`
- `.maestro/02-drop-bait-station-pins-on-canvas.yaml`
- `.maestro/03-log-epa-treatment-and-export.yaml`
