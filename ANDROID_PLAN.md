# Plan Android

## Phase 1 - Socle

- [ ] Ajouter la workspace web existante au dépôt.
- [x] Compiler une coquille de prototype comme assets statiques.
- [x] Ajouter la configuration Capacitor Android.
- [ ] Vérifier l'affichage sur un appareil ou émulateur Android.

**Sortie attendue:** APK qui affiche l'interface HakuNeko en WebView. Le conteneur et l'écran d'accueil de prototype sont en place; l'interface HakuNeko et une validation Android restent à faire.

## Phase 2 - Réseau

- Ajouter un plugin Capacitor HTTP natif.
- Connecter les opérations `fetch` utilisées par les plugins.
- Ajouter le stockage des cookies.
- Ajouter les headers, redirections et modes credentials.
- Sélectionner un plugin de test stable.

**Sortie:** catalogue, chapitre et pages accessibles sans navigateur externe.

## Phase 3 - Fichiers

- Ajouter un pont SAF/MediaStore.
- Remplacer les sélecteurs de fichiers navigateur.
- Adapter les paramètres de dossier média.
- Implémenter le téléchargement d'un chapitre.

**Sortie:** une page ou un chapitre enregistré sur Android.

## Phase 4 - Persistance

- Adapter le stockage local.
- Vérifier favoris, configuration et cache.
- Ajouter sauvegarde/restauration minimale.

**Sortie:** données conservées après redémarrage.

## Phase 5 - Publication interne

- Ajouter les tests Android essentiels.
- Générer une APK debug et une APK release.
- Documenter le premier build.
- Ajouter une CI Android.

**Sortie:** APK reconstructible depuis le dépôt.
