# Frontend ExpressLog

Les pages restent des templates Thymeleaf (`src/main/resources/templates`). Rien côté Java/Spring n'a changé,
sauf **une ligne** dans `SecurityConfig` (`/assets/**` en `permitAll`) pour que CSS, JS, polices et icônes se chargent
aussi sur les pages publiques (login, inscription, erreurs).

## Ce qui est servi
| Fichier | Rôle |
|---|---|
| `static/assets/css/app.css` | Tailwind **compilé** (plus de CDN) + système de design. Généré : ne pas éditer à la main. |
| `static/assets/js/app.js` | Motion et interactions (vanilla JS, aucune dépendance). Amélioration progressive. |
| `static/assets/icons.svg` | Sprite d'icônes Phosphor (duotone), généré. |
| `static/assets/fonts/` | Archivo variable (poids + largeur), auto-hébergée. |
| `templates/fragments/layout.html` | `assets`, un ruban de navigation par rôle, `foot`. |

## Recompiler après avoir modifié un template ou `frontend/src/input.css`
```bash
cd frontend
npm install        # une seule fois
npm run build      # icônes + CSS (minifié)
npm run watch      # CSS en continu pendant le développement
```
Les classes Tailwind sont lues dans les templates : toute nouvelle classe demande un `npm run build`.

## Créer ou modifier une page
```html
<head> … <th:block th:replace="~{fragments/layout :: assets}"></th:block> </head>
<body class="app">
  <header th:replace="~{fragments/layout :: admin('/admin/users')}"></header>   <!-- admin | client | commercial | qualite | livreur | operateur | livraison | production -->
  <main id="main" class="page-main space-y-8"> … </main>
  <footer th:replace="~{fragments/layout :: foot}"></footer>
</body>
```
Le paramètre du ruban est le lien du menu à souligner. Pour ajouter un lien de menu : éditer `fragments/layout.html`.
Icônes : `<svg class="ic" aria-hidden="true"><use href="/assets/icons.svg#truck"/></svg>` ; pour une nouvelle icône,
ajouter son nom Phosphor dans `frontend/scripts/icon-map.json` (`extra`) puis `npm run build`.

## Identité
Idée : le fil. Un seul motif, le **point de couture** (tiret à bouts ronds), devient la ligne active du menu,
la route de suivi, le chargeur des boutons, la barre de focus des champs et le filet du pied de page.
Palette (noms Tailwind) : `mat` vert de tapis de coupe (action principale), `tape` jaune de mètre-ruban (accent),
`pin` rouge d'épingle (erreur/destructif), `leaf` succès, `denim` information, `slate` neutres.
Les anciens noms (`indigo`, `amber`…) sont remappés vers cette palette dans `tailwind.config.js`.

## Conventions
- `.surface` / `.surface-inset` : surfaces sans bordure ni ombre. `.tag[data-tone]` : étiquettes d'état. `.field` / `.check` : champs.
- `.btn` : retour de pression (scale .97) + animations d'icônes au survol (souris uniquement).
- `.num` : chiffres clés comptés à l'entrée. `data-enum` : JS rend lisible une valeur d'énumération backend (`EN_TRANSIT` → « En transit ») et choisit le ton de l'étiquette.
- Suivi de livraison : `.route[data-status]` reçoit `tracking.statutActuel` ; l'animation reflète le statut réel.
- Mouvement : transform/opacité seulement, courbes fortes, interface < 300 ms ; `prefers-reduced-motion` respecté.
- Transitions de page : `@view-transition` (Chrome/Edge/Safari récents) ; ailleurs, navigation classique.
- Si l'appli est servie sous un context-path, `app.js` corrige les URLs du sprite d'icônes.
