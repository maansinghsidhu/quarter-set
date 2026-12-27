# Politique de Confidentialité — QuarterSet

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Royaume-Uni  
**Contact :** maanindersinghsidhu@gmail.com  
**URL Web :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quarter-set

## 1. Propriété des données axée sur le local
QuarterSet stocke vos entrées de revenus 1099, déductions de l'Annexe C, paramètres de surface de bureau à domicile et journaux de kilométrage localement sur votre appareil à l'aide d'Android Room et DataStore. Les calculs fiscaux et les exports CSV fonctionnent à 100% hors ligne, sans création de compte ni traqueurs publicitaires.

## 2. Zéro autorisation sensible
QuarterSet **ne demande aucune autorisation de localisation en arrière-plan, caméra, contacts ou stockage**. Lorsque vous sélectionnez optionnellement une photo de reçu pour la classification IA Pro, QuarterSet utilise le sélecteur de photos système Android (`PickVisualMedia`) afin que seule la photo choisie soit lue.

## 3. Sauvegarde cloud optionnelle et classification par IA (QuarterSet Pro)
- **Synchronisation optionnelle Google Sign-In et Cloud Firestore** : Si vous choisissez de l'activer dans les paramètres, vos enregistrements sont stockés sous votre chemin utilisateur isolé (`/users/{uid}/...`) dans notre projet Firebase sécurisé (`fleet-03-maani`). Vous pouvez vous déconnecter ou exporter/supprimer vos données à tout moment.
- **Classificateur de reçus Gemini 2.5 Flash** : Seuls le texte ou les images de reçus que vous soumettez explicitement pour classification sont transmis à Firebase AI Logic.
- **Google Play Billing** : Les abonnements et achats à vie sont traités de manière sécurisée par Google Play.

## 4. Rétention et suppression des données
Les enregistrements locaux sont supprimés lorsque vous effacez des entrées ou désinstallez l'application. Pour demander la suppression des enregistrements cloud optionnels, envoyez un e-mail à `maanindersinghsidhu@gmail.com` ou visitez notre page de suppression de compte.
