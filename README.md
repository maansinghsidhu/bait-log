# BaitLog (`com.northfield.baitlog`)

**Offline EPA tank-mix dilution calculator, interactive perimeter bait-station map, and field compliance logbook for pest control technicians.**

## Features
- **Offline EPA Dilution Engine**: Supports 1-gal B&G, 4-gal backpack, 50-gal / 100-gal truck power rigs, and linear-ft termiticide trenching (`4 gal / 10 linear ft`), converting `fl oz / 1,000 sq ft`, `fl oz / gal`, and `% finished AI` with automatic EPA min/max label guardrails.
- **Spatial Pan/Zoom Site Perimeter Canvas**: Drop numbered rodent bait-station pins (`S-01`, `S-02`…), cycle status (`Intact`, `Partial Feed`, `Empty`, `Damaged`) with one tap, place entry/exclusion markers (`E-01`), and sketch perimeter walls.
- **Compliance Logbook & Safe Exports**: Log EPA Reg #, Lot/Batch #, target pest, and application method. Export formula-safe CSV logs, plain-text site activity maps, and bounded JSON backups offline.
- **Dynamic App Shortcuts & Glance Widget**: Launch straight into Termiticide Trench, Perimeter Bifenthrin, or Interior Gel presets, plus view live station counts on your home screen.
- **BaitLog Pro (Play Billing v8)**: Unlocks Gemini 2.5 Flash EPA jug-label OCR & pest-evidence extraction, state-compliance PDF reports with applicator license # & signature block, commercial consumption heatmaps, chemical inventory depletion alerts, and optional tenant-isolated Firebase Cloud Sync.

## Tech Stack
- Kotlin, Jetpack Compose, Material 3 (`Archivo` + `Roboto Mono` `tnum`), Room (`exportSchema = true`), DataStore, Glance AppWidget, Google Play Billing v8 (`8.0.0`), Firebase AI Logic (`gemini-2.5-flash`), Identity Platform Tenant Auth + Named Cloud Firestore.

## License & Privacy
- [MIT License](LICENSE)
- [Privacy Policy](PRIVACY_POLICY.md)
