# QuarterSet — 1099 Quarterly Tax & Deduction Ledger

QuarterSet (`com.northfield.quarterset`) is an offline-first Android workbench for 1099 contractors, freelancers, and sole proprietors. Built with Kotlin, Jetpack Compose, Material 3, Room, and Jetpack Glance, it computes IRS Schedule C net profit, 15.3% self-employment tax, the 20% QBI deduction, 100%/110% prior-year safe-harbor quarterly installments, home-office square-footage ratios, and zero-battery odometer-delta mileage logs—without forced login walls or background GPS battery drain.

## Core Capabilities

- **Free Offline Workbench**:
  - Quarterly Safe-Harbor Tax Bucket Visualizer (`Canvas`) and Form 1040-ES deadline countdown
  - Schedule C net profit, 15.3% SE tax (92.35% base + half-SE adjustment), 20% QBI deduction, and federal/state projections
  - Interactive Home-Office Floor-Plan Ratio Slider comparing IRS Simplified ($5/sq ft up to $1,500) vs Actual Expense %
  - Unlimited odometer-delta mileage log and sanitized Schedule C / Mileage CSV & JSON exports
  - Glance Home Screen Widget & App Shortcuts for 1-tap trip logging
- **QuarterSet Pro (Google Play Billing v8)**:
  - Gemini 2.5 Flash 1099-NEC & receipt photo Schedule C classifier
  - Branded CPA-ready PDF tax packet export
  - Optional tenant-scoped Google Sign-In & Cloud Firestore multi-device backup
  - Multi-year YoY effective tax rate & quarterly variance analytics

## Privacy & Support

- Privacy Policy: [PRIVACY_POLICY.md](PRIVACY_POLICY.md)
- Developer: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
