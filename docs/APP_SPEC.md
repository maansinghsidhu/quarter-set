# QuarterSet (`quarter-set`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #58 of 150 (Wave 2 · Position #28/30)
- **Package ID:** `com.northfield.quarterset`
- **Google Play Title (`<= 30` chars):** `QuarterSet: 1099 Tax & Ledger`
- **Cluster & Pillar:** `C4` — Personal Wealth Modeling, Tax/Freelance Ops, Home Lifecycle & Travel Planning (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **95/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `quarter-set-jdpck`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `quarter-set`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quarter-set`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline 1099 quarterly tax set-aside, home-office & odometer deduction ledger
- **Competitor Gap Verified:** 1099 tax and mileage trackers (Hurdlr, Stride, MileIQ, Everlance, QuickBooks Self-Employed) draw intense 1-star complaints for sudden renewal price hikes locking historical records, broken bank feeds, strict 30-40 drive free caps, and Android background GPS battery drain/missed trips. QuarterSet uses zero-battery odometer/preset mileage logging and transparent local-first safe-harbor math.
- **Primary ASO Keyword:** `1099 quarterly tax calculator`
- **Secondary ASO Keywords:** `self employed tax tracker`, `freelance deduction mileage log`, `home office tax calculator`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Segmented Quarterly Pipeline Dashboard with Bottom-Sheet Deduction Inspector**
- **Design Archetype:** Modernist CPA Workbench — crisp ink on bone surfaces, clean Schedule-C ledger rows, and unmistakable safe-harbor tax gauges
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F5F5F4` · Dark Surface: `#111315`
  - Primary Accent: `#0369A1` · Secondary Accent: `#15803D`
- **Typography Pairing:** Outfit (Headers) + Public Sans (UI) + JetBrains Mono (Tax Bracket Numerals) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Quarterly Safe-Harbor Tax Bucket Visualizer paired with a Floor-Plan Home-Office Square-Footage Ratio Slider
- **Native Android Superpower:** Glance Quarterly Tax Deadline Countdown, Safe-Harbor Set-Aside & 1-Tap Odometer Trip Widget
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Deterministic sole-trader/1099 tax engine computing Schedule C net profit, 15.3% SE tax (92.35% base + half-SE adjustment), 20% QBI deduction, IRS standard ($5/sqft) vs actual home-office percentage, unlimited odometer-delta mileage ledger, and 100%/110% prior-year safe-harbor quarterly installments.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline quarterly tax set-aside calculator (Federal, SE 15.3%, State, QBI) with zero login or ads
- Unlimited manual/odometer business mileage & home-office % deduction ledger
- Interactive Quarterly Safe-Harbor Bucket visualizer & deadline tracker
- IRS-formatted Schedule C summary & mileage log CSV export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`quarterset_pro_monthly`): `$5.99/mo`
  - Annual Subscription (`quarterset_pro_yearly`): `$39.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`quarterset_pro_lifetime`): `$69.99`
- **Pro Features:**
- Gemini 2.5 Flash 1099-NEC & receipt photo Schedule C auto-categorizer
- Encrypted multi-device backup & sync via Firebase Auth & Cloud Firestore
- CPA-ready Branded PDF Tax Packet + ZIP receipt bundle export
- Multi-year YOY effective tax rate, deduction velocity & quarterly variance analytics
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash 1099-NEC & Supply Receipt Tax Classifier: parses uploaded 1099 forms, invoices, or expense photos into structured IRS Schedule C expense categories with deductible ratio notes.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`tax_years`, `income_entries`, `deduction_ledger`, `mileage_trips`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `android-qa-testing`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-quarterly-tax-estimate.yaml`
- `.maestro/02-home-office-mileage-log.yaml`
- `.maestro/03-schedule-c-csv-export.yaml`
