# Plan Android

## Phase 1 - Socle

- [x] Ajouter la workspace web existante au dépôt comme sous-module.
- [x] Compiler l'interface HakuNeko comme assets statiques.
- [x] Ajouter la configuration Capacitor Android.
- [ ] Vérifier l'affichage sur un appareil ou émulateur Android.

**Sortie attendue:** APK qui affiche l'interface HakuNeko en WebView. Le log du premier essai a révélé l'absence de l'adaptateur de fenêtre navigateur; l'adaptateur est maintenant ajouté et doit être vérifié avec un nouvel APK.

## Phase 2 - Réseau

- [x] Activer le pont HTTP natif Capacitor et router les requêtes HTTP(S) distantes Android via CapacitorHttp.
- [x] Ajouter les adaptateurs de démarrage pour le runtime Chromium (fenêtre, RPC, Fetch et protection réseau).
- [x] Remonter les erreurs d'ouverture de fenêtre distante au lieu de laisser la promesse suspendue.
- [ ] Vérifier les cookies, headers, redirections et credentials sur un site réel.
- [ ] Choisir et valider un plugin de test stable.

L'ouverture de fenêtres navigateur distantes reste explicitement indisponible sur Android; certains plugins qui exécutent du JavaScript dans une page distante ne fonctionneront pas encore.

**Sortie:** catalogue, chapitre et pages accessibles sans navigateur externe.

## Phase 3 - Fichiers

- [x] Ajouter la sélection du dossier de sortie avec le Storage Access Framework Android.
- [x] Écrire les fichiers d'export en flux vers le dossier SAF choisi.
- [x] Persister la référence du dossier Android dans les réglages.
- [ ] Implémenter et vérifier le téléchargement complet d'un chapitre sur Android.
- [ ] Vérifier la sélection et l'écriture sur un appareil Android.

**Sortie:** une page ou un chapitre enregistré sur Android.

## Phase 4 - Persistance

- Adapter le stockage local.
- Vérifier favoris, configuration et cache.
- Ajouter sauvegarde/restauration minimale.

**Sortie:** données conservées après redémarrage.

## Phase 5 - Publication interne

- [x] Ajouter le logo ScanTeranga comme icône de l'application Android et la bannière du README.
- Ajouter les tests Android essentiels.
- Générer une APK debug et une APK release.
- Documenter le premier build.
- [x] Ajouter une CI Android qui publie l'APK debug en artefact.

Le build Gradle n'a pas été exécuté pour cette mise à jour; la compilation et les essais sur appareil sont à faire côté développeur avec le SDK Android disponible.

**Sortie:** APK reconstructible depuis le dépôt.
