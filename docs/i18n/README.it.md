# QuarterSet — Imposte Trimestrali 1099 & Registro Deduzioni

QuarterSet (`com.northfield.quarterset`) è un workbench Android offline-first per appaltatori 1099, freelance e ditte individuali. Realizzato con Kotlin, Jetpack Compose, Material 3, Room e Jetpack Glance, calcola l'utile netto IRS del Quadro C, l'imposta per autonomi del 15,3%, la deduzione QBI del 20%, gli acconti trimestrali safe-harbor 100%/110% dell'anno precedente, i rapporti metratura ufficio domestico e i registri chilometrici delta-contachilometri senza barriere di accesso forzato o consumo di batteria GPS in background.

## Funzionalità Principali

- **Workbench Locale Gratuito**:
  - Visualizzatore di secchi fiscali safe-harbor trimestrali (`Canvas`) e conto alla rovescia scadenze Modulo 1040-ES
  - Utile netto Quadro C, tasse SE 15,3% (base 92,35% + rettifica metà-SE), deduzione QBI 20% e proiezioni federali/statali
  - Cursore interattivo planimetria ufficio domestico che confronta IRS Semplificato ($5/sq ft fino a $1.500) vs % spese effettive
  - Registro chilometrico delta-contachilometri illimitato ed esportazioni CSV e JSON locali di Quadro C / Chilometraggio igienizzate
  - Widget schermata iniziale Glance e scorciatoie app per registrare viaggi in 1 tap
- **QuarterSet Pro (Google Play Billing v8)**:
  - Classificatore foto ricevute & 1099-NEC Gemini 2.5 Flash
  - Esportazione pacchetto fiscale PDF pronto per commercialista
  - Sincronizzazione Google Cloud Firestore multi-dispositivo opzionale isolata per tenant
  - Analisi varianza trimestrale e aliquota effettiva YoY pluriennale

## Privacy & Supporto

- Informativa sulla Privacy: [PRIVACY_POLICY.it.md](PRIVACY_POLICY.it.md)
- Sviluppatore: Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
