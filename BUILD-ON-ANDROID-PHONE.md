# Compiler Private Link depuis un téléphone Android

Cette archive inclut un workflow GitHub Actions qui compile l'APK dans le cloud.

1. Ouvrir https://github.com dans Chrome et créer un compte ou se connecter.
2. Créer un dépôt (repository) neuf, par exemple `PrivateLink-Android`.
3. Dans le dépôt, choisir **Add file > Upload files** et téléverser le contenu du dossier `PrivateLink` décompressé (y compris le dossier caché `.github`).
   - Important : le fichier `.github/workflows/build-apk.yml` doit se trouver exactement à ce chemin dans le dépôt.
4. Valider avec **Commit changes** sur la branche `main`.
5. Ouvrir l'onglet **Actions** du dépôt, puis le workflow **Build Private Link APK**.
6. Attendre la fin du travail avec un statut vert **Success**.
7. Ouvrir l'exécution terminée, descendre à **Artifacts**, puis télécharger `PrivateLink-debug-apk`.
8. Extraire le ZIP téléchargé et installer `app-debug.apk`. Autoriser Chrome ou le gestionnaire de fichiers à installer des applications inconnues si Android le demande.

Si le workflow ne démarre pas automatiquement : onglet **Actions** > **Build Private Link APK** > **Run workflow**.

## Important
- L'APK produit est une version **debug** destinée aux essais, pas une version de publication signée pour le Play Store.
- Android peut afficher un avertissement lors de l'installation d'un APK debug.
- Ce prototype ne permet pas encore de vrais appels audio/vidéo. Il s'agit d'une compilation de l'interface et des fonctions d'invitation/QR déjà présentes.
- Ne partage pas de mot de passe ou de clé privée dans le dépôt.
