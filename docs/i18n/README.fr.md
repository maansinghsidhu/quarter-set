# QuarterSet — Journal d'Impôts Trimestriels et Déductions 1099

QuarterSet (`com.northfield.quarterset`) est un outil de travail Android fonctionnant hors ligne pour les indépendants 1099, freelancers et entrepreneurs individuels. Développé en Kotlin, Jetpack Compose, Material 3, Room et Jetpack Glance, il calcule le bénéfice net de l'Annexe C de l'IRS, la taxe d'auto-entrepreneur de 15,3%, la déduction QBI de 20%, les versements trimestriels Safe-Harbor 1040-ES à 100%/110%, les ratios de surface de bureau à domicile et les journaux de kilométrage au compteur — le tout sans obligation de connexion ni consommation de batterie par GPS en arrière-plan.

## Fonctionnalités Principales

- **Outil de travail hors ligne gratuit** :
  - Visualiseur graphique des poches d'impôt trimestrielles Safe-Harbor (`Canvas`) et compte à rebours des échéances du formulaire 1040-ES.
  - Bénéfice net de l'Annexe C, taxe SE de 15,3% (base 92,35% + ajustement moitié SE), déduction QBI de 20% et projections fédérales/étatiques.
  - Curseur interactif de ratio de plan de bureau à domicile comparant la méthode simplifiée de l'IRS (5 $/pi² jusqu'à 1 500 $) par rapport au % de dépenses réelles.
  - Journal de kilométrage illimité par delta de compteur et exports CSV et JSON nettoyés pour l'Annexe C et le kilométrage.
  - Widget d'écran d'accueil Glance et raccourcis d'application pour l'enregistrement de trajets en 1 clic.
- **QuarterSet Pro (Google Play Billing v8)** :
  - Classificateur de reçus et formulaires 1099-NEC par Gemini 2.5 Flash pour l'Annexe C.
  - Exportation de dossier fiscal PDF avec la marque du CPA.
  - Sauvegarde cloud optionnelle avec Google Sign-In isolé par utilisateur et Google Cloud Firestore.
  - Analyses comparatives YoY des taux effectifs et des variations trimestrielles.

## Confidentialité et Support

- Politique de confidentialité : [PRIVACY_POLICY.fr.md](PRIVACY_POLICY.fr.md)
- Développeur : Northfield Software LTD (`maanindersinghsidhu@gmail.com`)
