# M-G FLOW — Version Web Progressive (PWA)

Cette version PWA autonome de **M-G FLOW** reprend les **6 modules complets** de l'application Android en français (bleu marine, blanc et or), fonctionne **hors ligne** grâce au Service Worker (`sw.js`) et conserve les données en local sur le téléphone.

## Contenu du dossier `/pwa`
- `index.html` — Interface mobile-first installable
- `manifest.json` — Métadonnées Web App Manifest (compatible Google Chrome Android)
- `sw.js` — Service Worker hors ligne (mise en cache complète)
- `styles.css` — Design M-G FLOW (Bleu marine `#0D1B2A`, Blanc, Or `#D4AF37`)
- `app.js` — Logique des 6 modules, graphiques Canvas, import/export JSON et guide d'installation
- `icons/` — Icônes PNG (`192x192`, `512x512`, `maskable`, `apple-touch-icon`)
- `assets/hero.jpg` — Bannière industrielle du tableau de bord

## Installation sur Android sans ordinateur (Google Chrome)
1. Hébergez gratuitement le contenu du dossier `pwa/` en **HTTPS** (ex. **Netlify Drop**, **GitHub Pages** ou **Cloudflare Pages**).
2. Ouvrez le lien `https://...` dans **Google Chrome** sur votre téléphone Android.
3. Touchez le bouton **Installer** affiché dans la bannière M-G FLOW, **ou** touchez le menu **⋮** de Chrome en haut à droite.
4. Sélectionnez **« Ajouter à l'écran d'accueil »** (ou **« Installer l'application »**).
5. Confirmez **« Installer »**. L'icône dorée M-G FLOW est ajoutée et l'application fonctionne ensuite même sans connexion Internet.

## Transférer vos données Android existantes vers la PWA
1. Dans l'application Android M-G FLOW, touchez l'icône **Installer / PWA** en haut du Tableau de bord.
2. Touchez **« Exporter les données (JSON) »** pour sauvegarder ou partager votre fichier `.json`.
3. Dans la PWA, touchez **⇅** en haut à droite du Tableau de bord puis sélectionnez votre fichier `.json` dans **« Importer un fichier JSON »**.
