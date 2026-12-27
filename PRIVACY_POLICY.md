# Privacy Policy — QuarterSet

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Contact:** maanindersinghsidhu@gmail.com  
**Web URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quarter-set

## 1. Local-First Data Ownership
QuarterSet stores your 1099 income entries, Schedule C deductions, home-office square-footage settings, and odometer mileage logs locally on your device using Android Room and DataStore. Core tax calculations and CSV exports work 100% offline with zero account creation and zero advertising trackers.

## 2. Zero Sensitive Permissions
QuarterSet requests **no background location, camera, contacts, or storage permissions**. When you optionally select a receipt photo for Pro AI classification, QuarterSet uses the system Android Photo Picker (`PickVisualMedia`) so only the photo you choose is read.

## 3. Optional Cloud Backup & AI Classification (QuarterSet Pro)
- **Optional Google Sign-In & Cloud Firestore Sync**: If you opt in via Settings, your ledger records are stored under your isolated user path (`/users/{uid}/...`) in our tenant-locked Firebase project (`fleet-03-maani`). You can sign out or export/delete your data at any time.
- **Gemini 2.5 Flash Receipt Classifier**: Only receipt text or images you explicitly submit for classification are sent to Firebase AI Logic.
- **Google Play Billing**: Subscription and lifetime purchases are processed securely by Google Play.

## 4. Data Retention & Deletion
Local records are removed when you delete entries or uninstall the app. To request deletion of optional cloud backup records, email `maanindersinghsidhu@gmail.com` or visit our account-deletion page.
