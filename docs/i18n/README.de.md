# QuarterSet — 1099 Vierteljährliche Steuern & Abgaben-Kassenbuch

QuarterSet (`com.northfield.quarterset`) ist eine Offline-First Android-Workstation für 1099-Vertragspartner, Freiberufler und Einzelunternehmer. Entwickelt mit Kotlin, Jetpack Compose, Material 3, Room und Jetpack Glance, berechnet es den Nettogewinn nach IRS Anlage C, 15,3% Selbstständigensteuer, den 20% QBI-Abzug, 100%/110% Vorjahres-Safe-Harbor Vorauszahlungen, Home-Office-Quadratmeterverhältnisse und batterielose Kilometer-Delta-Fahrtenbücher – ganz ohne erzwungene Anmelde-Walls oder Hintergrund-GPS-Akkuverbrauch.

## Kernfunktionen

- **Kostenlose lokale Workbench**:
  - Quartalsweise Safe-Harbor-Steuertopf-Visualisierung (`Canvas`) und Form 1040-ES Frist-Countdown
  - Anlage-C-Nettogewinn, 15,3% SE-Steuer (92,35% Basis + halbe SE-Anpassung), 20% QBI-Abzug und Bund-/Landesprojekten
  - Interaktiver Home-Office-Grundriss-Schieberegler zum Vergleich von IRS Vereinfacht ($5/sq ft bis $1.500) vs. tatsächlichen Ausgaben %
  - Unbegrenztes Kilometer-Delta-Fahrtenbuch und bereinigte Anlage-C-/Meilen-CSV- & JSON-Exporte
  - Glance Startbildschirm-Widget & App-Verknüpfungen für 1-Tipp-Fahrtenaufzeichnung
- **QuarterSet Pro (Google Play Billing v8)**:
  - Gemini 2.5 Flash 1099-NEC & Belegfoto Anlage-C-Klassifizierer
  - StB-fertiger PDF-Steuerpaketexport
  - Optionales mandantenisoliertes Google-Anmelden & Cloud Firestore Multi-Device-Backup
  - Mehrjährige YoY-Effektivsteuersatz- & Quartalsvarianz-Analytik

## Datenschutz & Support

- Datenschutzrichtlinie: [PRIVACY_POLICY.de.md](PRIVACY_POLICY.de.md)
- Entwickler: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
