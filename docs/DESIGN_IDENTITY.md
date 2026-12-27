# QuarterSet — Bespoke Design Identity (`com.northfield.quarterset`)

## 1. Visual Archetype: **Modernist CPA Workbench**
QuarterSet is engineered for independent 1099 contractors, consultants, and solo LLC owners who want clarity—not neon crypto charts or bloated accounting suites. The aesthetic draws from precision ledger stationery and Swiss architectural drafting: warm bone-paper surfaces, crisp charcoal ink, hairline 1dp ledger dividers, and high-legibility safe-harbor gauges.

## 2. Color System (WCAG AA `>= 4.5:1` Verified)

### Light Theme (Bone Ledger)
- `Background / Surface`: `#F5F5F4` (Warm Stone Bone)
- `SurfaceContainerLowest`: `#FFFFFF` (Crisp Ledger Sheet)
- `SurfaceContainerLow`: `#FAFAF9`
- `SurfaceVariant / SurfaceContainerHigh`: `#E7E5E4`
- `OnSurface`: `#18181B` (Zinc Ink — `15.4:1` contrast on `#F5F5F4`)
- `OnSurfaceVariant`: `#52525B` (`6.9:1` contrast on `#F5F5F4`)
- `Primary`: `#0369A1` (Deep Cobalt Ink — `5.9:1` on `#FFFFFF`, `5.4:1` on `#F5F5F4`)
- `OnPrimary`: `#FFFFFF`
- `PrimaryContainer`: `#E0F2FE` / `OnPrimaryContainer`: `#0C4A6E`
- `Secondary`: `#15803D` (Deduction Shield Green — `5.0:1` on `#FFFFFF`, `4.6:1` on `#F5F5F4`)
- `OnSecondary`: `#FFFFFF`
- `SecondaryContainer`: `#DCFCE7` / `OnSecondaryContainer`: `#14532D`
- `Tertiary`: `#B45309` (IRS Deadline Amber — `5.0:1` on `#FFFFFF`)
- `Error`: `#B91C1C` / `OnError`: `#FFFFFF`
- `OutlineVariant`: `#D6D3D1`

### Dark Theme (Slate Studio)
- `Background / Surface`: `#111315` (Deep Graphite)
- `SurfaceContainerLowest`: `#16191D`
- `SurfaceContainer`: `#1A1E23`
- `SurfaceVariant`: `#232830`
- `OnSurface`: `#F4F4F5` (`16.7:1` contrast on `#111315`)
- `OnSurfaceVariant`: `#A1A1AA` (`7.3:1` contrast on `#111315`)
- `Primary`: `#38BDF8` (Sky Cobalt — `9.2:1` on `#111315`)
- `OnPrimary`: `#082F49`
- `PrimaryContainer`: `#0C4A6E` / `OnPrimaryContainer`: `#E0F2FE`
- `Secondary`: `#4ADE80` (Emerald — `10.5:1` on `#111315`)
- `OnSecondary`: `#052E16`
- `SecondaryContainer`: `#14532D` / `OnSecondaryContainer`: `#DCFCE7`
- `Tertiary`: `#FBBF24` (Warm Amber — `11.1:1` on `#111315`)
- `Error`: `#F87171` / `OnError`: `#450A0A`
- `OutlineVariant`: `#2E343E`

Material You dynamic color is exposed as an **optional toggle** in Settings (`default = false`) so the signature Modernist CPA Workbench palette defines the first launch experience.

## 3. Typography & Numeric Precision
- **Headers / Display**: Clean geometric sans (`Outfit` scale — tight `-0.02em` tracking, SemiBold/Bold).
- **UI & Ledger Body**: Neutral humanist sans (`Public Sans` scale — crisp legibility at `14sp–16sp`, resilient up to `150%` system `fontScale`).
- **Tax Brackets & Currency Numerals**: Monospace tabular figures (`JetBrains Mono` / `FontFamily.Monospace` with `fontFeatureSettings = "tnum"`) across every dollar amount, tax rate, mileage delta, and safe-harbor gauge so columns align vertically.

## 4. Navigation & Signature Interactive Controls
- **Navigation Paradigm**: **Segmented Quarterly Pipeline Dashboard with Bottom-Sheet Deduction Inspector** — persistent top tax-year & `ALL / Q1 / Q2 / Q3 / Q4` segmented quarter selector paired with a 4-destination workbench bar (`Pipeline`, `Ledger`, `Office & Miles`, `CPA Packet`).
- **Signature Compose `Canvas` Controls**:
  1. **Interactive Quarterly Safe-Harbor Tax Bucket Visualizer**: Custom `Canvas` rendering 4 proportional quarterly installment columns/buckets with SE tax, Federal, State, and Paid-Set-Aside waterlines; tapping any quarter bucket selects it with tactile `HapticFeedbackType.TextHandleMove` feedback.
  2. **Floor-Plan Home-Office Square-Footage Ratio Slider**: Custom architectural `Canvas` drawing a scaled floor-plan rectangle dividing dedicated office sq ft inside total home sq ft, synced live with the IRS Simplified (`$5/sqft`, `$1,500` cap) vs Actual Expense % comparison.

## 5. Native Android Superpowers
- **Jetpack Glance Widget (`QuarterSetWidget`)**: Resizable home-screen widget displaying the next IRS Form 1040-ES quarterly deadline countdown, recommended safe-harbor set-aside, and a **1-Tap Odometer Trip** deep-link trigger.
- **Static App Shortcuts (`shortcuts.xml`)**: Direct launcher shortcuts for **Log Odometer Trip** and **Add 1099 Income**.
- **Zero Sensitive Permissions**: Zero location, camera, or storage runtime permissions—uses Android Photo Picker (`PickVisualMedia`) and `FileProvider` share sheets exclusively.
