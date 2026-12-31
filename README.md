# ScanTeranga

![ScanTeranga — Mobile Manga Engine](docs/images/scanteranga-banner.png)

Prototype Android autonome pour piloter le moteur HakuNeko/HaruNeko depuis une interface mobile.

## État du prototype

L'interface web HakuNeko est intégrée comme sous-module et compilée dans l'APK. Android utilise le pont HTTP natif Capacitor pour les requêtes HTTP(S) distantes, ainsi qu'un sélecteur système SAF pour le dossier média et l'écriture des exports via le fournisseur de documents Android. Les sites exigeant une fenêtre distante avec exécution de scripts ne sont pas encore pris en charge; leurs erreurs sont maintenant remontées au lieu de laisser le chargement tourner sans fin.

## Démarrage du socle

Prérequis: Node.js 24+, npm 11+ et Android Studio/SDK installé.

```sh
npm install
npm run android:sync
```

Le build initialise le sous-module HakuNeko, installe ses dépendances web et compile l'interface. Les premières constructions nécessitent une connexion Internet.

Pour ouvrir le projet Android dans Android Studio:

```sh
npm run android:open
```

Pour construire l'APK debug sans Android Studio:

```sh
cd android
./gradlew assembleDebug
```

L'APK est générée dans `android/app/build/outputs/apk/debug/`. Le build requiert le JDK supporté par Android Gradle Plugin et le SDK Android 37.

Chaque push sur `main` déclenche aussi une compilation Android. L'APK debug est téléchargeable pendant 14 jours dans les artefacts du workflow GitHub Actions.

## Objectif

Produire une application Android installable en APK qui embarque:

- l'interface web Svelte du projet HakuNeko;
- un moteur de récupération compatible avec les plugins manga;
- un stockage local Android des mangas et favoris;
- les téléchargements accessibles depuis l'application.

Le projet ne doit pas dépendre de Termux ni demander qu'un ordinateur reste allumé.

## Architecture cible

Le prototype sera construit autour de trois couches:

1. **Web UI:** interface Svelte actuelle, compilée et chargée dans une WebView Android.
2. **Pont natif Android:** plugin Capacitor pour les requêtes réseau, les cookies, les fichiers et les notifications.
3. **Adaptateur moteur:** implémentation mobile des interfaces actuelles `FetchProvider`, `StorageController` et gestion des exports.

La compilation web de HakuNeko est chargée depuis `vendor/haruneko/web/build`; les API navigateur Android insuffisantes seront remplacées progressivement.

## Portage détaillé

### 1. Base du dépôt

- Récupérer la workspace HakuNeko en conservant son historique;
- nommer les modules de manière explicite pour éviter les modifications directes d'origine;
- ajouter les commandes de build Android;
- conserver les licences et les crédits du projet source.

### 2. WebView et empaquetage

- Initialiser Capacitor;
- intégrer `vendor/haruneko/web/build` dans le projet Android;
- configurer HTTPS, WebView, scripts et stockage;
- gérer les orientations portrait/paysage;
- fournir une application Android moderne avec écran de démarrage et icône.

### 3. Pont réseau

- Implémenter une variante Android de `FetchProvider`;
- fournir les méthodes HTML, JSON, CSS, GraphQL et requêtes binaires;
- utiliser une API HTTP native pour contourner les restrictions du navigateur;
- gérer les headers, cookies de session, redirections, challenges et User-Agent;
- conserver les cookies uniquement dans les stores autorisés par Android;
- tester d'abord un plugin simple, puis un plugin utilisant des headers personnalisés.

### 4. Pont fichiers

- Remplacer `showOpenFilePicker`, `showSaveFilePicker` et `showDirectoryPicker`;
- utiliser SAF pour choisir les dossiers accessibles;
- utiliser MediaStore pour les exports visibles dans Documents/Galerie;
- conserver les favoris dans les fichiers internes de l'application;
- adapter les exports CBZ, EPUB/PDF et dossiers d'images;
- gérer les permissions au bon moment, sans exiger des permissions obsolètes.

### 5. Stockage et favoris

- Identifier les fonctions IndexedDB/localStorage actuelles;
- ajouter un adaptateur mobile persistant;
- préserver les dossiers de cache et les favoris;
- prévoir les migrations et sauvegardes;
- ne pas écrire directement dans des dossiers non accessibles.

### 6. Fonctionnement Android

- Ajouter les permissions réseau et stockage nécessaires;
- fournir un téléchargement en premier-plan au début;
- ajouter ensuite le mode arrière-plan si les limites Android le permettent;
- afficher l'avancement, les erreurs et les notifications;
- gérer la mise en veille, les reprises et les annulations.

### 7. Validation

- Ouvrir un catalogue manga depuis l'application;
- charger les chapitres;
- ouvrir les images dans le lecteur;
- télécharger un chapitre en CBZ ou dans un dossier;
- relancer l'application et vérifier la persistance;
- tester sur Android 10+ avec une architecture ARM64 au minimum.

## Prototype P0

Le premier objectif mesurable est:

1. lancer l'interface HakuNeko dans une APK;
2. ouvrir un plugin manga sélectionné;
3. charger les mangas, chapitres et pages;
4. afficher les pages dans le lecteur;
5. enregistrer au moins une image dans le stockage Android.

Le P0 doit être terminé avant d'intégrer les autres formats d'export ou les téléchargements en arrière-plan.

## Hors périmètre initial

- Publication sur Google Play;
- mise à jour automatique;
- DRM complexe;
- téléchargement massif optimisé;
- compatibilité d'export avec tous les plugins;
- intégration desktop Electron/NW.js.

## Critères d'acceptation du prototype

- Aucun démarrage depuis Termux requis;
- aucune fenêtre navigateur externe requise;
- l'interface reste entièrement dans l'activité Android;
- le moteur peut effectuer des requêtes réseau depuis Android;
- au moins un chapitre peut être lu et enregistré;
- le dépôt contient des instructions reproductibles de build APK.