# 📱 Explorateur de Capteurs Android (Labo Dev Mobile)

Ce projet est une application Android complète permettant d'explorer, de visualiser et d'analyser les données provenant des différents capteurs embarqués dans un smartphone. Développée dans un cadre pédagogique, elle met en œuvre des concepts avancés de gestion des capteurs, de traitement de signal et d'interfaces utilisateur personnalisées.

## 🚀 Fonctionnalités principales

L'application est organisée de manière modulaire avec un menu latéral pour accéder aux différentes sections :

1.  **🔍 Liste des Capteurs** : Affiche tous les capteurs disponibles sur l'appareil avec leurs caractéristiques techniques (Résolution, Fabricant, Consommation, etc.).
2.  **📈 Visualisation en Temps Réel** : Un composant graphique personnalisé (`CustomGraphView`) permet de suivre l'évolution des données (Température, Humidité, Champ Magnétique, Proximité).
3.  **🏃 Analyse de Mouvement** : Utilisation de l'accéléromètre, du gyroscope et de la gravité pour mesurer les déplacements et rotations.
4.  **👣 Podomètre Intelligent** : Compte le nombre de pas effectués depuis le démarrage et durant la session actuelle, avec gestion des permissions modernes.
5.  **🧭 Boussole Numérique** : Détermination de l'orientation cardinale (Nord, Est, Sud, Ouest) en combinant les données du magnétomètre et de l'accéléromètre.
6.  **🧠 Reconnaissance d'Activité** : Algorithme simple basé sur un filtre passe-bas et l'écart-type pour détecter si l'utilisateur marche, saute ou est immobile.

## 🛠️ Architecture du Projet

Le code a été structuré selon les bonnes pratiques pour assurer maintenabilité et clarté :

*   **`com.example.labdev21.logic`** : Contient la logique métier, notamment `SensorDataConverter` pour le formatage des données.
*   **`com.example.labdev21.ui.fragments`** : Regroupe tous les écrans de l'application (fragments modulaires).
*   **`com.example.labdev21.ui.custom`** : Contient `CustomGraphView`, une vue Android personnalisée dessinée sur un `Canvas`.
*   **`res/values/strings.xml`** : Toutes les chaînes de caractères sont externalisées pour faciliter la traduction et la maintenance.

## 📺 Démo Vidéo

Voici une démonstration de l'application en action :

> **Note** : Insérez le lien ou le fichier de votre vidéo ci-dessous.
> 
> [![Démonstration de l'application](https://img.shields.io/badge/🎥_Voir_la_Démo-Vidéo-red?style=for-the-badge)](https://github.com/user-attachments/assets/ee871368-c30d-4c10-8a46-11f5830d06a2)

*(Vous pouvez également glisser-déposer votre fichier vidéo directement dans ce README si vous utilisez une plateforme comme GitHub).*

## 🛠️ Installation et Test

1. Cloner le projet.
2. Ouvrir avec **Android Studio (Koala ou plus récent)**.
3. Synchroniser le projet avec **Gradle**.
4. Lancer sur un appareil physique (recommandé pour tester les capteurs réels) ou sur l'émulateur Android (pour la simulation).

---
**Développé avec ❤️ pour le cours de Développement Mobile.**
