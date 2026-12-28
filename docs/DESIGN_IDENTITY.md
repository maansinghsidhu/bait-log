# BaitLog — Bespoke Design Identity (`com.northfield.baitlog`)

## 1. Visual Archetype: Swiss Utility
BaitLog is an industrial pest-control field instrument engineered for harsh real-world lighting: dim crawlspaces, dark commercial basements, and sun-glared exterior perimeters. It rejects generic consumer cards and decorative clutter in favor of:
- **8dp strict Swiss layout grid** with crisp `1dp` hairline dividers and high-contrast typographic hierarchy.
- **Spatial Pan/Zoom Site Perimeter Canvas & Sticky EPA Dose Drawer**: The app launches directly onto the live interactive perimeter blueprint canvas with an anchored, expandable EPA Tank-Mix Dose Drawer at the bottom — zero login wall, zero onboarding carousel, zero bottom-tab boilerplate.

## 2. Verified Brand Color System (`>= 4.5:1` WCAG AA Contrast)
- **Light Mode**:
  - Background / Surface: `#F6F7F4` (Warm Field Limestone)
  - Surface Container: `#ECEEE8` · Surface Container High: `#E2E5DC`
  - OnSurface / Ink: `#141712` (Contrast vs `#F6F7F4` = `17.6:1`)
  - OnSurfaceVariant: `#454A41` (Contrast vs `#F6F7F4` = `8.3:1`)
  - Primary Brand Accent: `#D97706` (Signal Hazard Amber) with `#141712` `onPrimary` (`5.7:1`), and `#9A4A03` `primaryTextOnLight` for links/labels on light background (`5.9:1`)
  - Secondary Accent: `#15803D` (Field Perimeter Green) with `#FFFFFF` `onSecondary` (`5.0:1`), and `4.66:1` against `#F6F7F4`
  - Error / Critical Alert: `#B91C1C` with `#FFFFFF` (`6.4:1`)
- **Dark Mode** (Basement / Crawlspace High-Legibility):
  - Background / Surface: `#121410` (Deep Carbon Slate)
  - Surface Container: `#1C1F19` · Surface Container High: `#252922`
  - OnSurface: `#F1F3EE` (Contrast vs `#121410` = `16.4:1`)
  - OnSurfaceVariant: `#B8BEB2` (Contrast vs `#121410` = `9.6:1`)
  - Primary: `#F59E0B` (`9.2:1` vs `#121410`) with `#141712` `onPrimary` (`8.9:1`) and `#D97706` container accent (`5.6:1` vs `#121410`)
  - Secondary: `#4ADE80` (`11.1:1` vs `#121410`) with `#052E16` `onSecondary` (`10.2:1`), and `#15803D` secondary container with `#FFFFFF` (`5.0:1`)
  - Error: `#FCA5A5` (`10.2:1` vs `#121410`) with `#450A0A` `onError` (`9.3:1`)
- **Material You Dynamic Color**: Optional toggle in Settings (defaults to `false` so BaitLog's Swiss Utility amber/green identity is unmistakable).

## 3. Typography Pairing (`res/font/`)
- **Display / Industrial Headers (`Archivo`)**: `archivo_variable.ttf` — tight geometric authority for site headers, mode chips, and compliance badges.
- **Technical & Tabular Metrics (`Roboto Mono`)**: `roboto_mono_variable.ttf` with `fontFeatureSettings = "tnum"` on ALL EPA Reg #s, fl oz / mL doses, tank gallons, linear feet, station IDs (`S-01`), and pricing.
- **Font Scale Resilience**: Tested up to `150%` (`1.5x`) system font scale using `heightIn(min = 48.dp)` and scrollable containers so zero text clips or overlaps.

## 4. Signature Custom Compose `Canvas` & Tactile Micro-Interactions
- **Interactive Perimeter Site Map (`SitePerimeterCanvas`)**:
  - Multi-touch pan & pinch-to-zoom (`0.6x`–`3.0x`) over a precision architectural grid with perimeter walls, exclusion/entry-point markers (`E-01`), and numbered rodent bait station pins (`S-01`..`S-N`).
  - **One-Tap Station Cycle**: Tapping a station pin cycles `Intact -> Partial Feed -> Empty -> Damaged` with `HapticFeedbackType.TextHandleMove`, animated consumption ring arc, and immediate persistence to Room.
  - **Numeric Dose Roll**: `AnimatedContent` numeric updates in the Sticky EPA Dose Drawer when switching between 1-gal B&G, 4-gal Backpack, 50/100-gal Truck Rigs, and Trench Linear-Ft modes.

## 5. Native Android Superpowers
1. **Dynamic App Shortcuts (`ShortcutManagerCompat`)**: Instant launch into 3 field tank-mix presets — `Termiticide Trench`, `Perimeter Bifenthrin`, and `Interior Gel` — preloading the Sticky EPA Dose Drawer immediately on launch or `onNewIntent`.
2. **Android Share Sheet Export**: Instant `Intent.ACTION_SEND` export of station activity maps, formula-safe CSV treatment logs, and Pro state-compliance PDF reports via `FileProvider`.
3. **Jetpack Glance Home Screen Widget (`BaitLogSummaryWidget`)**: Live station status counts (`Intact / Partial / Empty / Damaged`) and active site summary right on the field tablet/phone home screen.
