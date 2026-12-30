# Plan Android

## Phase 1 - Socle

- [x] Ajouter la workspace web existante au dépôt comme sous-module.
- [x] Compiler l'interface HakuNeko comme assets statiques.
- [x] Ajouter la configuration Capacitor Android.
- [ ] Vérifier l'affichage sur un appareil ou émulateur Android.

**Sortie attendue:** APK qui affiche l'interface HakuNeko en WebView. Le log du premier essai a révélé l'absence de l'adaptateur de fenêtre navigateur; l'adaptateur est maintenant ajouté et doit être vérifié avec un nouvel APK.

## Phase 2 - Réseau

- [x] Activer le pont HTTP natif Capacitor.
- [x] Ajouter les adaptateurs de démarrage pour le runtime Chromium (fenêtre, RPC, Fetch et protection réseau).
- [ ] Vérifier les cookies, headers, redirections et credentials sur un site réel.
- [ ] Choisir et valider un plugin de test stable.

L'ouverture de fenêtres navigateur distantes reste explicitement indisponible sur Android; certains plugins qui exécutent du JavaScript dans une page distante ne fonctionneront pas encore.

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
- [x] Ajouter une CI Android qui publie l'APK debug en artefact.

**Sortie:** APK reconstructible depuis le dépôt.
