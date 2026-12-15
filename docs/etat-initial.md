# Cartographie Initiale de l'Application `GestionCommandeLivraison`

Ce document constitue la référence d'état initial de l'application (LOT 0). Il recense l'ensemble des contrôleurs REST, contrôleurs Web Thymeleaf, et règles de sécurité afin de vérifier qu'aucun endpoint ni règle n'a disparu au terme du projet.

---

## 1. Règles de Sécurité (`SecurityConfig.java`)

| Pattern d'URL / Méthode | Rôle / Permission requis |
|---|---|
| `/login`, `/register`, `/error-403`, `/api/auth/register`, `GET /api/products/**` | `permitAll()` |
| `/admin/**`, `/api/users/**`, `POST/PUT/DELETE /api/products/**`, `/api/pricing-grids/**`, `/api/statistics/**`, `/api/history/**` | `ROLE_ADMIN` |
| `/client/**`, `POST /api/orders/**` | `ROLE_CLIENT` |
| `/commercial/**`, `POST /api/production-orders` | `ROLE_COMMERCIAL` |
| `/production/**` | `ROLE_RESPONSABLE_PRODUCTION` |
| `/operateur/**` | `ROLE_OPERATEUR` |
| `/qualite/**` | `ROLE_CONTROLEUR_QUALITE` |
| `/livraison/**` | `ROLE_RESPONSABLE_LIVRAISON` |
| `/livreur/**` | `ROLE_LIVREUR` |
| `/api/clients/**` | `ROLE_CLIENT`, `ROLE_COMMERCIAL`, `ROLE_ADMIN` |
| `/api/delivery-orders/**` | `ROLE_CLIENT`, `ROLE_ADMIN`, `ROLE_RESPONSABLE_LIVRAISON`, `ROLE_LIVREUR` |
| `/api/production-orders/**` | `ROLE_CLIENT`, `ROLE_COMMERCIAL`, `ROLE_ADMIN`, `ROLE_RESPONSABLE_PRODUCTION`, `ROLE_OPERATEUR`, `ROLE_CONTROLEUR_QUALITE`, `ROLE_RESPONSABLE_LIVRAISON` |
| `/api/deliverers/**` | `ROLE_RESPONSABLE_LIVRAISON`, `ROLE_ADMIN`, `ROLE_LIVREUR` |
| `/api/vehicles/**`, `/api/zones/**` | `ROLE_RESPONSABLE_LIVRAISON`, `ROLE_ADMIN` |
| `/api/incidents/**`, `/api/assignments/**` | `ROLE_RESPONSABLE_LIVRAISON`, `ROLE_ADMIN`, `ROLE_LIVREUR` |

---

## 2. Contrôleurs REST (`/api/**`)

| Contrôleur | Endpoints REST |
|---|---|
| `AuthRestController` | `POST /api/auth/register` |
| `UserRestController` | `GET/POST /api/users`, `GET/PUT/DELETE /api/users/{id}` |
| `ClientRestController` | `GET/POST /api/clients`, `GET/PUT/DELETE /api/clients/{id}` |
| `DelivererRestController` | `GET/POST /api/deliverers`, `GET/PUT/DELETE /api/deliverers/{id}`, `PUT /api/deliverers/{id}/status`, `GET /api/deliverers/{id}/statistics` |
| `DeliveryOrderRestController` | `GET/POST /api/delivery-orders`, `GET /api/delivery-orders/{id}`, `POST /api/delivery-orders/{id}/cancel`, `POST /api/delivery-orders/{id}/packages` |
| `OrderRestController` | `POST /api/orders` |
| `PricingGridRestController` | `GET/POST /api/pricing-grids`, `GET/PUT/DELETE /api/pricing-grids/{id}` |
| `ProductRestController` | `GET/POST /api/products`, `GET/PUT/DELETE /api/products/{id}` |
| `ProductionOrderRestController` | `GET/POST /api/production-orders`, `GET /api/production-orders/{id}`, `PUT /api/production-orders/{id}`, `POST /api/production-orders/{id}/lines`, `PUT/DELETE /api/production-orders/{id}/lines/{lineId}`, `GET /api/production-orders/delayed` |
| `ProductionWorkflowRestController` | `POST /api/production-workflow/orders/{orderId}/start`, `POST /api/production-workflow/steps/{stepId}/start`, `POST /api/production-workflow/steps/{stepId}/complete`, `POST /api/production-workflow/steps/{stepId}/quantity`, `GET /api/production-workflow/my-steps` |
| `ProofOfDeliveryRestController` | `GET/POST /api/delivery-orders/{orderId}/proof` |
| `QualityControlRestController` | `GET /api/quality-control/queue`, `POST /api/quality-control/orders/{orderId}/decision` |
| `ShippingBridgeRestController` | `POST /api/shipping/ship`, `POST /api/shipping/confirm-reception` |
| `StatisticsRestController` | `GET /api/statistics/delivery`, `GET /api/statistics/production`, `GET /api/statistics/revenue` |
| `VehicleRestController` | `GET/POST /api/vehicles`, `GET/PUT/DELETE /api/vehicles/{id}` |
| `ZoneRestController` | `GET/POST /api/zones`, `GET/PUT/DELETE /api/zones/{id}` |
| `AssignmentRestController` | `GET /api/assignments/orders/{orderId}/candidates`, `POST /api/assignments/auto`, `POST /api/assignments/manual`, `POST /api/assignments/{id}/confirm`, `POST /api/assignments/{id}/refuse` |
| `IncidentRestController` | `GET/POST /api/incidents`, `GET /api/incidents/{id}`, `POST /api/incidents/{id}/resolve`, `POST /api/incidents/{id}/notify-client` |
| `HistoryRestController` | `GET /api/history/orders/{orderId}` |

---

## 3. Contrôleurs Web Thymeleaf

- Admin : `/admin/dashboard`, `/admin/users`, `/admin/deliverers`, `/admin/pricing-grids`, `/admin/catalog`, `/admin/vehicles`, `/admin/zones`, `/admin/statistics`
- Client : `/client/catalog`, `/client/orders`, `/client/track`
- Commercial : `/commercial/clients`, `/commercial/production-orders`
- Responsable Production : `/production/dashboard`, `/production/orders`, `/production/workflow`
- Opérateur : `/operateur/steps`
- Contrôleur Qualité : `/qualite/queue`
- Responsable Livraison : `/livraison/dashboard`, `/livraison/orders`, `/livraison/pending-orders`, `/livraison/assign`, `/livraison/incidents`
- Livreur : `/livreur/deliveries/current`, `/livreur/assignments`, `/livreur/history`, `/livreur/availability`, `/livreur/incidents`

---

*Document de référence créé au LOT 0.*
