# Datenschutzrichtlinie — QuarterSet

**Gültigkeitsdatum:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**Kontakt:** maanindersinghsidhu@gmail.com  
**Web-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quarter-set

## 1. Lokale Dateneinführung & Besitz
QuarterSet speichert Ihre 1099-Einnahmen, Anlage-C-Abzüge, Home-Office-Quadratmetereinstellungen und Kilometer-Fahrtenbücher lokal auf Ihrem Gerät über Android Room und DataStore. Die Kernberechnungen und CSV-Exporte funktionieren zu 100 % offline ohne Kontoerstellung und ohne Werbe-Tracker.

## 2. Keine sensiblen Berechtigungen
QuarterSet fordert **keinen Hintergrundstandort, keine Kamera, Kontakte oder Speicherberechtigungen** an. Wenn Sie optional ein Belegfoto für die Pro-KI-Klassifizierung auswählen, verwendet QuarterSet den Android-System-Foto-Picker (`PickVisualMedia`), sodass nur das von Ihnen ausgewählte Foto gelesen wird.

## 3. Optionales Cloud-Backup & KI-Klassifizierung (QuarterSet Pro)
- **Optionales Google-Anmelden & Cloud Firestore Sync**: Wenn Sie sich über die Einstellungen entscheiden, werden Ihre Buchungsdatensätze unter Ihrem isolierten Benutzerpfad (`/users/{uid}/...`) in unserem mandantenisolierten Firebase-Projekt (`fleet-03-maani`) gespeichert. Sie können sich jederzeit abmelden oder Ihre Daten exportieren/löschen.
- **Gemini 2.5 Flash Beleg-Klassifizierer**: Nur Belegtexte oder Bilder, die Sie explizit zur Klassifizierung einreichen, werden an Firebase AI Logic gesendet.
- **Google Play Billing**: Abonnement- und lebenslange Käufe werden sicher von Google Play abgewickelt.

## 4. Aufbewahrung & Löschung von Daten
Lokale Datensätze werden entfernt, wenn Sie Einträge löschen oder die App deinstallieren. Um die Löschung optionaler Cloud-Backup-Datensätze anzufordern, senden Sie eine E-Mail an `maanindersinghsidhu@gmail.com` oder besuchen Sie unsere Konto-Löschseite.
