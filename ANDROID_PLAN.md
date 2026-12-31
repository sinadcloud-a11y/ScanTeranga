# Plan Android

## Phase 1 - Socle

- [x] Ajouter la workspace web existante au dépôt comme sous-module.
- [x] Compiler l'interface HakuNeko comme assets statiques.
- [x] Ajouter la configuration Capacitor Android.
- [x] Vérifier le lancement et l'affichage sur un appareil Android.

**Sortie attendue:** APK qui affiche l'interface HakuNeko en WebView. Le lancement sur appareil est confirmé; le plugin natif AndroidStorage apparaît bien dans les logs.

## Phase 2 - Réseau

- [x] Activer le pont HTTP natif Capacitor et router les requêtes HTTP(S) distantes Android via CapacitorHttp.
- [x] Ajouter les adaptateurs de démarrage pour le runtime Chromium (fenêtre, RPC, Fetch et protection réseau).
- [x] Remonter les erreurs d'ouverture de fenêtre distante au lieu de laisser la promesse suspendue.
- [ ] Diagnostiquer pourquoi la récupération de contenu depuis les sites ne fonctionne pas sur l'appareil.
- [ ] Vérifier les cookies, headers, redirections et credentials sur un site réel.
- [ ] Choisir et valider un plugin de test stable.

L'ouverture de fenêtres navigateur distantes reste explicitement indisponible sur Android; certains plugins qui exécutent du JavaScript dans une page distante ne fonctionneront pas encore.

**Sortie:** catalogue, chapitre et pages accessibles sans navigateur externe.

### Reprise du diagnostic réseau

Dernier état confirmé par le testeur (31 décembre 2026): l'application démarre, l'interface s'affiche et le sélecteur système permet maintenant de choisir un dossier. En revanche, la récupération du contenu depuis les sites ne fonctionne toujours pas. Le log fourni ne contient aucune requête réseau vers un site: il confirme le démarrage de l'interface, pas encore que `CapacitorHttp` est appelé ni que le serveur répond.

Dans le log, `Unable to read file at path public/plugins`, `libpenguin.so` manquant et l'avertissement `hiddenapi` sur `MotionEvent` ne sont pas, à eux seuls, une explication démontrée du problème réseau. Ne pas les traiter comme cause sans preuve liée à l'action de récupération.

Prochaines étapes pour l'agent qui reprend:

1. Demander/relever le nom exact du site ou plugin, les étapes précises (sélection du site, recherche, ouverture d'un chapitre ou téléchargement), le résultat visible et si le même contenu fonctionne sur ordinateur.
2. Reproduire sur Android après avoir vidé le log (`adb logcat -c`), puis collecter les erreurs JavaScript/WebView et les exceptions natives au moment exact de l'action. Utiliser Chrome Remote Debugging (`chrome://inspect`) si le logcat n'affiche pas la console JavaScript. Ne jamais demander ni journaliser cookies, tokens ou en-têtes d'autorisation.
3. Suivre l'appel depuis le plugin/site vers `FetchProvider.Fetch`, puis vérifier si le runtime Android entre dans `FetchAndroid` dans `web/src/engine/platform/browser/FetchProvider.ts` et si `CapacitorHttp.request` aboutit. Ajouter temporairement des traces limitées à la méthode, l'hôte, au statut ou au type d'erreur; ne pas tracer les URL avec paramètres sensibles ni le contenu des requêtes.
4. Distinguer une erreur de transport HTTP (DNS/TLS, statut HTTP, redirection, en-têtes/cookies) d'une erreur de parsing du site ou d'une dépendance à `RemoteBrowserWindow`. Les plugins qui exécutent du JavaScript dans une fenêtre distante restent hors support Android; le message d'erreur doit rester visible plutôt que faire tourner le chargement indéfiniment.
5. Valider d'abord un plugin/site simple qui ne requiert pas de fenêtre distante; comparer les réponses desktop et Android et tester séparément cookies, redirections et chargement d'images. Si `CapacitorHttp` reçoit une réponse mais que le parseur échoue, corriger l'adaptateur du plugin concerné plutôt que le pont HTTP.
6. Après le correctif, faire vérifier par le testeur la navigation jusqu'à un chapitre et le chargement d'au moins une page sur son appareil. Puis vérifier une écriture dans le dossier SAF choisi et relancer l'application pour contrôler que le dossier reste sélectionné.

Points d'entrée utiles: `vendor/haruneko/web/src/engine/platform/browser/FetchProvider.ts` (transport Android), `vendor/haruneko/web/src/engine/platform/FetchProviderCommon.ts` (validation et fenêtres distantes), `vendor/haruneko/web/src/engine/platform/RemoteBrowserWindow.ts` (limite actuelle), et le plugin de site exact trouvé à la première étape.

## Phase 3 - Fichiers

- [x] Ajouter la sélection du dossier de sortie avec le Storage Access Framework Android.
- [x] Écrire les fichiers d'export en flux vers le dossier SAF choisi.
- [x] Persister la référence du dossier Android dans les réglages.
- [ ] Implémenter et vérifier le téléchargement complet d'un chapitre sur Android.
- [x] Vérifier sur l'appareil que le sélecteur Android permet de choisir un dossier.
- [ ] Vérifier que l'application écrit réellement un export dans ce dossier.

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
