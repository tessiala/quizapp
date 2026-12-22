# Quiz Culture Générale — Application Android

Jeu de quiz de culture générale en français, fonctionnant localement et sans connexion réseau.

## Modes de jeu

Au lancement (ou en appuyant sur « Rejouer »), choisissez le nombre de questions :

- **20 questions** — partie rapide
- **50 questions** — partie complète

Les questions et les options de réponse sont mélangées à chaque partie.

## Interface

Interface modernisée : carte de question avec catégorie, barre de progression,
boutons de réponse arrondis avec retour visuel vert (bonne réponse) / rouge (mauvaise réponse).

## Compilation automatique

Le workflow GitHub Actions **Build Android APK** compile l'application (à chaque PR et sur `main`).
Ouvrir l'onglet Actions, lancer le workflow, puis télécharger l'artefact `QuizCulture-debug-apk` à la fin de l'exécution. L'APK est `app-debug.apk`.

Android minimum : 7.0 (API 24). APK debug destiné à l'installation et aux tests.
