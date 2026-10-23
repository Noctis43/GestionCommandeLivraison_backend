# Plan de Vérification et d'Alignement des Endpoints REST avec les Web Controllers

Ce document recense l'intégralité des endpoints des contrôleurs Web, vérifie leur comportement business, et définit la correspondance exacte dans les contrôleurs REST pour assurer une équivalence 100%.

---

## 1. Inventaire Exhaustif des Web Controllers vs REST Controllers

| # | Web Controller & Mapping | Action / Service Appelé | REST Controller Correspondant | Endpoint REST Existants / À ajouter | Statut |
|---|--------------------------|-------------------------|-------------------------------|--------------------------------------|--------|
| **1** | `AssignmentWebController` (`/livraison/orders/{id}`) | | `AssignmentRestController` | | |
| 1.1 | `GET /livraison/orders/{id}/assignment` | `assignmentService.findCandidates`, `delivererService.findAvailable` | `AssignmentRestController` & `DelivererRestController` | `GET /api/delivery-orders/{id}/candidates`<br>`GET /api/deliverers/available` | ✅ Conforme |
| 1.2 | `POST /livraison/orders/{id}/assign-auto` | `assignmentService.proposeAutomatic(id)` | `AssignmentRestController` | `POST /api/delivery-orders/{id}/assignments` | ✅ Conforme |
| 1.3 | `POST /livraison/orders/{id}/assign-manual` | `assignmentService.assignManually(id, delivererId)` | `AssignmentRestController` | `POST /api/delivery-orders/{id}/assign?delivererId=` | ✅ Conforme |
| **2** | `CatalogWebController` (`/admin/products`) | | `ProductRestController` | | |
| 2.1 | `GET /admin/products` | `productService.findAll(pageable, search, type)` | `ProductRestController` | `GET /api/products` | ✅ Conforme |
| 2.2 | `GET /admin/products/new` | Affiche formulaire HTML | N/A (Vue HTML) | N/A | N/A |
| 2.3 | `POST /admin/products` | `productService.create(request)` | `ProductRestController` | `POST /api/products` | ✅ Conforme |
| 2.4 | `GET /admin/products/{id}/edit` | `productService.findById(id)` | `ProductRestController` | `GET /api/products/{id}` | ✅ Conforme |
| 2.5 | `POST /admin/products/{id}` | `productService.update(id, request)` | `ProductRestController` | `PUT /api/products/{id}` | ✅ Conforme |
| 2.6 | `POST /admin/products/{id}/delete` | `productService.delete(id)` | `ProductRestController` | `DELETE /api/products/{id}` | ✅ Conforme |
| **3** | `ClientCatalogWebController` (`/client`) | | `ProductRestController`, `OrderRestController` | | |
| 3.1 | `GET /client/catalog` | `productService.findAll(pageable, search, type)` | `ProductRestController` | `GET /api/products` | ✅ Conforme |
| 3.2 | `GET /client/catalog/{id}` | `productService.findById(id)` | `ProductRestController` | `GET /api/products/{id}` | ✅ Conforme |
| 3.3 | `GET /client/order/new` | Affiche formulaire commande HTML | N/A (Vue HTML) | N/A | N/A |
| 3.4 | `POST /client/order` | `orderRoutingService.createOrder(clientId, request)` | `OrderRestController` | `POST /api/orders` | ✅ Conforme |
| 3.5 | `GET /client/order/confirmation` | Page confirmation HTML | N/A (Vue HTML) | N/A | N/A |
| **4** | `ClientWebController` (`/client`) | | `ClientRestController`, `UserRestController` | | |
| 4.1 | `GET /client/addresses` | `adresseService.findByClient(clientId)` | `ClientRestController` | `GET /api/clients/{id}/addresses` | ✅ Conforme |
| 4.2 | `POST /client/addresses` | `adresseService.create(clientId, request)` | `ClientRestController` | `POST /api/clients/{id}/addresses` | ✅ Conforme |
| 4.3 | `GET /client/profile` | `userService.findById(clientId)` | `UserRestController` | `GET /api/users/{id}` (ou `/me`) | ✅ Conforme |
| 4.4 | `POST /client/profile` | `userService.updateUser(clientId, request)` | `UserRestController` | `PUT /api/users/{id}` | ✅ Conforme |
| **5** | `CommercialClientWebController` (`/commercial/clients`) | | `ClientRestController`, `UserRestController` | | |
| 5.1 | `GET /commercial/clients` | `userService.searchClients(search, pageable)` | `ClientRestController` | `GET /api/clients` | ✅ Conforme |
| 5.2 | `GET /commercial/clients/new` | Formulaire HTML | N/A | N/A | N/A |
| 5.3 | `POST /commercial/clients/new` | `userService.createUser(request)` | `UserRestController` | `POST /api/users` | ✅ Conforme |
| **6** | `CommercialProductionOrderWebController` (`/commercial/production-orders`) | | `ProductionOrderRestController` | | |
| 6.1 | `GET /commercial/production-orders` | `productionOrderService.findCreatedByCommercial(commercialId, pageable)` | `ProductionOrderRestController` | `GET /api/production-orders/commercial` | ⚠️ **À ajouter** |
| 6.2 | `GET /commercial/production-orders/new` | Formulaire HTML | N/A | N/A | N/A |
| 6.3 | `POST /commercial/production-orders` | `productionOrderService.createOrderForClient` | `ProductionOrderRestController` | `POST /api/production-orders` | ✅ Conforme |
| **7** | `DashboardWebController` | | `DashboardRestController` | | |
| 7.1 | `GET/POST /admin/dashboard` | `dashboardService.getDashboard()` | `DashboardRestController` | `GET /api/dashboard/admin` | ⚠️ **À ajouter** |
| 7.2 | `GET/POST /production/dashboard` | `statisticsService.getProductionStatistics`, `findDelayed` | `StatisticsRestController`, `ProductionOrderRestController` | `GET /api/statistics/production`<br>`GET /api/production-orders/delayed` | ✅ Conforme |
| 7.3 | `GET/POST /livraison/dashboard` | `deliveryOrderService.findAll`, `incidentService.findAll`, `findAvailable` | `DeliveryOrderRestController`, `IncidentRestController`, `DelivererRestController` | `GET /api/delivery-orders`<br>`GET /api/incidents`<br>`GET /api/deliverers/available` | ✅ Conforme |
| **8** | `DelivererWebController` (`/livraison`) | | `DelivererRestController`, `VehicleRestController`, `ZoneRestController` | | |
| 8.1 | `GET /livraison/deliverers` | `delivererService.findAll(pageable, statut)` | `DelivererRestController` | `GET /api/deliverers` | ✅ Conforme |
| 8.2 | `GET /livraison/deliverers/new` | Formulaire HTML | N/A | N/A | N/A |
| 8.3 | `POST /livraison/deliverers/new` | `delivererService.create(userRequest)` | `DelivererRestController` | `POST /api/deliverers` | ✅ Conforme |
| 8.4 | `GET /livraison/deliverers/{id}/edit` | `delivererService.findById(id)` | `DelivererRestController` | `GET /api/deliverers/{id}` | ✅ Conforme |
| 8.5 | `POST /livraison/deliverers/{id}/edit` | `delivererService.update(id, updateRequest)` | `DelivererRestController` | `PUT /api/deliverers/{id}` | ✅ Conforme |
| 8.6 | `GET /livraison/vehicles` | `vehicleService.findAll(pageable)` | `VehicleRestController` | `GET /api/vehicles` | ✅ Conforme |
| 8.7 | `POST /livraison/vehicles` | `vehicleService.create(vehicleRequest)` | `VehicleRestController` | `POST /api/vehicles` | ✅ Conforme |
| 8.8 | `GET /livraison/zones` | `zoneService.findAll(pageable)` | `ZoneRestController` | `GET /api/zones` | ✅ Conforme |
| 8.9 | `POST /livraison/zones` | `zoneService.create(zoneRequest)` | `ZoneRestController` | `POST /api/zones` | ✅ Conforme |
| **9** | `DeliveryOrderWebController` (`/client/orders/delivery`) | | `ClientRestController`, `DeliveryOrderRestController` | | |
| 9.1 | `GET /client/orders/delivery` | `deliveryOrderService.findByClient(clientId, pageable)` | `ClientRestController` | `GET /api/clients/{id}/delivery-orders` | ✅ Conforme |
| 9.2 | `GET /client/orders/delivery/{id}/tracking` | `deliveryOrderService.getTracking(id)` | `DeliveryOrderRestController` | `GET /api/delivery-orders/{id}/tracking` | ✅ Conforme |
| **10** | `HistoryWebController` (`/admin/history`) | | `HistoryRestController` | | |
| 10.1| `GET /admin/history` | `historyService.findAll(pageable, debut, fin, type, acteur)` | `HistoryRestController` | `GET /api/history` | ✅ Conforme |
| **11** | `IncidentWebController` (`/livraison/incidents`) | | `IncidentRestController` | | |
| 11.1| `GET /livraison/incidents` | `incidentService.findAll(pageable, statut)` | `IncidentRestController` | `GET /api/incidents` | ✅ Conforme |
| 11.2| `GET /livraison/incidents/{id}` | `incidentService.findById(id)` | `IncidentRestController` | `GET /api/incidents/{id}` | ✅ Conforme |
| 11.3| `POST /livraison/incidents/{id}/take-in-charge` | `incidentService.takeInCharge(id)` | `IncidentRestController` | `PUT /api/incidents/{id}/take-in-charge` | ✅ Conforme |
| 11.4| `POST /livraison/incidents/{id}/resolve` | `incidentService.resolve(id, resolveRequest)` | `IncidentRestController` | `PUT /api/incidents/{id}/resolve` | ✅ Conforme |
| 11.5| `POST /livraison/incidents/{id}/close` | `incidentService.close(id)` | `IncidentRestController` | `PUT /api/incidents/{id}/close` | ✅ Conforme |
| 11.6| `GET /livraison/incidents/{id}/contact-client` | Formulaire HTML | N/A | N/A | N/A |
| 11.7| `POST /livraison/incidents/{id}/contact-client` | `notifyClientService.notify(commandeId, notifyRequest)` | `IncidentRestController` | `POST /api/incidents/{id}/notify-client` | ✅ Conforme |
| **12** | `LivreurAssignmentWebController` (`/livreur/assignments`) | | `DelivererRestController`, `AssignmentRestController` | | |
| 12.1| `GET /livreur/assignments` | `assignmentService.findMyAssignments(delivererId, statut)` | `DelivererRestController` | `GET /api/deliverers/{id}/assignments?statut=` | ⚠️ **Mise à jour paramètre statut** |
| 12.2| `POST /livreur/assignments/{id}/confirm` | `assignmentService.confirm(id)` | `AssignmentRestController` | `PUT /api/assignments/{id}/confirm` | ✅ Conforme |
| 12.3| `POST /livreur/assignments/{id}/refuse` | `assignmentService.refuse(id, commentaire)` | `AssignmentRestController` | `PUT /api/assignments/{id}/refuse` | ✅ Conforme |
| **13** | `LivreurAvailabilityWebController` (`/livreur/availability`) | | `DelivererRestController` | | |
| 13.1| `GET /livreur/availability` | `delivererService.findById(delivererId)` | `DelivererRestController` | `GET /api/deliverers/{id}` | ✅ Conforme |
| 13.2| `POST /livreur/availability` | `delivererService.updateStatus(delivererId, statut)` | `DelivererRestController` | `PUT /api/deliverers/{id}/status` | ✅ Conforme |
| **14** | `LivreurDeliveryWebController` (`/livreur/deliveries`) | | `DelivererRestController`, `DeliveryOrderRestController` | | |
| 14.1| `GET /livreur/deliveries/current` | Récupère la commande active du livreur, paquets et preuve | `DelivererRestController` | `GET /api/deliverers/{id}/current-delivery` | ⚠️ **À ajouter** |
| 14.2| `POST /livreur/deliveries/{id}/pickup` | `deliveryOrderService.pickup(id, delivererId)` | `DeliveryOrderRestController` | `POST /api/delivery-orders/{id}/pickup` | ✅ Conforme |
| 14.3| `POST /livreur/deliveries/{id}/start` | `deliveryOrderService.start(id, delivererId)` | `DeliveryOrderRestController` | `POST /api/delivery-orders/{id}/start` | ✅ Conforme |
| 14.4| `POST /livreur/deliveries/{id}/deliver` | `deliveryOrderService.deliver(id, delivererId)` | `DeliveryOrderRestController` | `POST /api/delivery-orders/{id}/deliver` | ✅ Conforme |
| **15** | `LivreurHistoryWebController` (`/livreur/history`) | | `StatisticsRestController`, `DelivererRestController` | | |
| 15.1| `GET /livreur/history` | `delivererService.getMyStats(delivererId)` et commandes livrées | `StatisticsRestController` | `GET /api/statistics/deliverers/{id}` | ✅ Conforme |
| **16** | `LivreurIncidentWebController` (`/livreur/incidents`) | | `IncidentRestController` | | |
| 16.1| `GET /livreur/incidents/new` | Formulaire HTML | N/A | N/A | N/A |
| 16.2| `POST /livreur/incidents/new` | `incidentService.report(commandeId, delivererId, request)` | `IncidentRestController` | `POST /api/delivery-orders/{id}/incidents` | ✅ Conforme |
| **17** | `LoginWebController` | Page login & 403 HTML | N/A (Vue HTML) | N/A | N/A |
| **18** | `PricingGridWebController` (`/admin/pricing-grids`) | | `PricingGridRestController` | | |
| 18.1| `GET /admin/pricing-grids` | `pricingGridService.findAll(pageable)` | `PricingGridRestController` | `GET /api/pricing-grids` | ✅ Conforme |
| 18.2| `POST /admin/pricing-grids` | `pricingGridService.create(request)` | `PricingGridRestController` | `POST /api/pricing-grids` | ✅ Conforme |
| 18.3| `GET /admin/pricing-grids/{id}/edit` | `pricingGridService.findById(id)` | `PricingGridRestController` | `GET /api/pricing-grids/{id}` | ✅ Conforme |
| 18.4| `POST /admin/pricing-grids/{id}` | `pricingGridService.update(id, request)` | `PricingGridRestController` | `PUT /api/pricing-grids/{id}` | ✅ Conforme |
| 18.5| `POST /admin/pricing-grids/{id}/activate` | `pricingGridService.activate(id)` | `PricingGridRestController` | `PUT /api/pricing-grids/{id}/activate` | ✅ Conforme |
| **19** | `ProductionOrderWebController` | | `ProductionOrderRestController`, `ClientRestController` | | |
| 19.1| `GET /client/orders/production` | `productionOrderService.findByClient(clientId, pageable)` | `ClientRestController` | `GET /api/clients/{id}/production-orders` | ✅ Conforme |
| 19.2| `GET /production/orders` | `productionOrderService.findAll(pageable, statut, search)` | `ProductionOrderRestController` | `GET /api/production-orders` | ✅ Conforme |
| 19.3| `GET /production/orders/delayed` | `productionOrderService.findDelayed(pageable)` | `ProductionOrderRestController` | `GET /api/production-orders/delayed` | ✅ Conforme |
| 19.4| `GET /production/orders/at-risk` | `productionOrderService.findAtRiskOrders(pageable)` | `ProductionOrderRestController` | `GET /api/production-orders/at-risk` | ✅ Conforme |
| 19.5| `GET /production/orders/{id}` | `productionOrderService.findById(id)` | `ProductionOrderRestController` | `GET /api/production-orders/{id}` | ✅ Conforme |
| 19.6| `POST /production/orders/{id}/edit` | `productionOrderService.update(id, request)` | `ProductionOrderRestController` | `PUT /api/production-orders/{id}` | ✅ Conforme |
| 19.7| `POST /production/orders/{id}/lines` | `productionOrderService.addLine(id, request)` | `ProductionOrderRestController` | `POST /api/production-orders/{id}/lines` | ✅ Conforme |
| 19.8| `POST /production/orders/{id}/lines/{ligneId}/edit` | `productionOrderService.updateLine(id, ligneId, request)` | `ProductionOrderRestController` | `PUT /api/production-orders/{id}/lines/{ligneId}` | ✅ Conforme |
| **20** | `ProductionWorkflowWebController` | | `ProductionWorkflowRestController`, `ProductionOrderRestController` | | |
| 20.1| `GET /production/workflow/{commandeId}` | `productionWorkflowService.getSteps(commandeId)` | `ProductionWorkflowRestController` | `GET /api/production-orders/{id}/production/steps` | ✅ Conforme |
| 20.2| `POST /production/workflow/{commandeId}/steps/{typeEtape}/assign` | `productionWorkflowService.assignOperatorToStep` | `ProductionWorkflowRestController` | `POST /api/production-orders/{id}/steps/{typeEtape}/assign-operator` | ✅ Conforme |
| 20.3| `POST /production/orders/{id}/cancel-textile` | `productionWorkflowService.cancelOrder(id)` | `ProductionWorkflowRestController` | `POST /api/production-orders/{id}/cancel` | ✅ Conforme |
| 20.4| `GET /production/orders/{id}/delivery-status` | `productionOrderService.getDeliveryStatus(id)` | `ProductionOrderRestController` | `GET /api/production-orders/{id}/delivery-order` | ✅ Conforme |
| 20.5| `POST /production/workflow/{commandeId}/start` | `productionWorkflowService.demarrerProduction(id)` | `ProductionWorkflowRestController` | `POST /api/production-orders/{id}/production/start` | ✅ Conforme |
| 20.6| `POST /production/workflow/{commandeId}/steps/{typeEtape}/block` | `productionWorkflowService.blockStep` | `ProductionWorkflowRestController` | `POST /api/production-orders/{id}/steps/{typeEtape}/block` | ✅ Conforme |
| 20.7| `POST /production/workflow/{commandeId}/steps/{typeEtape}/unblock` | `productionWorkflowService.unblockStep` | `ProductionWorkflowRestController` | `POST /api/production-orders/{id}/steps/{typeEtape}/unblock` | ✅ Conforme |
| 20.8| `GET /operateur/steps` | `productionWorkflowService.getMySteps(null)` | `ProductionWorkflowRestController` | `GET /api/production-orders/my-steps` | ✅ Conforme |
| 20.9| `GET /operateur/steps/{commandeId}/{typeEtape}` | `productionWorkflowService.getStepQuantities` | `ProductionWorkflowRestController` | `GET /api/production-orders/{id}/steps/{typeEtape}/quantities` | ✅ Conforme |
| 20.10| `POST /operateur/steps/{commandeId}/{typeEtape}/start` | `productionWorkflowService.startStep` | `ProductionWorkflowRestController` | `POST /api/production-orders/{id}/steps/{typeEtape}/start` | ✅ Conforme |
| 20.11| `POST /operateur/steps/{commandeId}/{typeEtape}/complete` | `productionWorkflowService.completeStep` | `ProductionWorkflowRestController` | `POST /api/production-orders/{id}/steps/{typeEtape}/complete` | ✅ Conforme |
| 20.12| `POST /operateur/steps/{commandeId}/{typeEtape}/quantities` | `productionWorkflowService.recordQuantity` | `ProductionWorkflowRestController` | `POST /api/production-orders/{id}/steps/{typeEtape}/quantities` | ✅ Conforme |
| 20.13| `GET /operateur/steps/{commandeId}/{typeEtape}/history` | `productionWorkflowService.getStepHistory` | `ProductionWorkflowRestController` | `GET /api/production-orders/{id}/steps/{typeEtape}/history` | ✅ Conforme |
| **21** | `ProofOfDeliveryWebController` (`/livreur/proof-of-delivery`) | | `ProofOfDeliveryRestController` | | |
| 21.1| `GET /livreur/proof-of-delivery/{deliveryOrderId}` | `proofOfDeliveryService.findByDeliveryOrderId` | `ProofOfDeliveryRestController` | `GET /api/delivery-orders/{id}/proof-of-delivery` | ✅ Conforme |
| 21.2| `POST /livreur/proof-of-delivery/{deliveryOrderId}` | `proofOfDeliveryService.recordProof` | `ProofOfDeliveryRestController` | `POST /api/delivery-orders/{id}/proof-of-delivery` | ✅ Conforme |
| **22** | `QualityControlWebController` (`/qualite`) | | `QualityControlRestController` | | |
| 22.1| `GET /qualite/queue` | `qualityControlService.findQueue(pageable)` | `QualityControlRestController` | `GET /api/production-orders/quality-control/queue` | ✅ Conforme |
| 22.2| `GET /qualite/{commandeId}` | `qualityControlService.findByCommandeId` ou `create` | `QualityControlRestController` | `GET /api/production-orders/{id}/quality-control`<br>`POST /api/production-orders/{id}/quality-control` | ✅ Conforme |
| 22.3| `POST /qualite/{commandeId}/validate` | `qualityControlService.validate(commandeId)` | `QualityControlRestController` | `PUT /api/production-orders/{id}/quality-control/validate` | ✅ Conforme |
| 22.4| `POST /qualite/{commandeId}/reject` | `qualityControlService.rejectWithReprise` | `QualityControlRestController` | `PUT /api/production-orders/{id}/quality-control/reject` | ✅ Conforme |
| **23** | `RegisterWebController` (`/register`) | | `AuthRestController` | | |
| 23.1| `POST /register` | `userService.registerClient(registerRequest)` | `AuthRestController` | `POST /api/auth/register` | ✅ Conforme |
| **24** | `ResponsableLivraisonOrderWebController` (`/livraison/orders`) | | `DeliveryOrderRestController`, `ProductionOrderRestController` | | |
| 24.1| `GET /livraison/orders` | `deliveryOrderService.findAll` & `findPendingShipments` | `DeliveryOrderRestController` & `ProductionOrderRestController` | `GET /api/delivery-orders`<br>`GET /api/production-orders/pending-shipments` | ⚠️ **Ajouter pending-shipments** |
| 24.2| `GET /livraison/orders/{id}` | `deliveryOrderService.findById` | `DeliveryOrderRestController` | `GET /api/delivery-orders/{id}` | ✅ Conforme |
| 24.3| `POST /livraison/orders/{id}/cancel` | `deliveryOrderService.cancel(id)` | `DeliveryOrderRestController` | `POST /api/delivery-orders/{id}/cancel` | ✅ Conforme |
| **25** | `ShippingBridgeWebController` (`/livraison/ship`) | | `ShippingBridgeRestController` | | |
| 25.1| `POST /livraison/ship/{commandeTextileId}` | `shippingBridgeService.expedier` | `ShippingBridgeRestController` | `POST /api/production-orders/{id}/ship` | ✅ Conforme |
| **26** | `StatisticsWebController` (`/admin/statistics`) | | `StatisticsRestController` | | |
| 26.1| `GET /admin/statistics` | Statistics prods, livraisons, revenus | `StatisticsRestController` | `GET /api/statistics/production`<br>`GET /api/statistics/deliveries`<br>`GET /api/statistics/revenue` | ✅ Conforme |
| **27** | `UserWebController` (`/admin/users`) | | `UserRestController` | | |
| 27.1| `GET /admin/users` | `userService.findAll(pageable, search, type, actif)` | `UserRestController` | `GET /api/users` | ✅ Conforme |
| 27.2| `POST /admin/users` | `userService.createUser(request)` | `UserRestController` | `POST /api/users` | ✅ Conforme |
| 27.3| `GET /admin/users/{id}` | `userService.findById(id)` | `UserRestController` | `GET /api/users/{id}` | ✅ Conforme |
| 27.4| `POST /admin/users/{id}` | `userService.updateUser(id, request)` | `UserRestController` | `PUT /api/users/{id}` | ✅ Conforme |
| 27.5| `POST /admin/users/{id}/deactivate` | `userService.deactivateUser(id)` | `UserRestController` | `PUT /api/users/{id}/deactivate` | ✅ Conforme |

---

## 2. Nouveaux Endpoints & Ajustements REST à Implémenter

1. **`DashboardRestController`** (Nouveau contrôleur REST : `com.TPE.GestionCommandeLivraison.controller.rest.DashboardRestController`):
   - `GET /api/dashboard/admin` -> Appelle `dashboardService.getDashboard()` et retourne `AdminDashboardResponse`.

2. **`ProductionOrderRestController`** (Nouveaux endpoints à ajouter):
   - `GET /api/production-orders/pending-shipments` -> Appelle `productionOrderService.findPendingShipments(pageable)` et retourne `Page<ProductionOrderResponse>`.
   - `GET /api/production-orders/commercial` -> Appelle `productionOrderService.findCreatedByCommercial(commercialId, pageable)` (avec `@RequestParam(required = false) Long commercialId`).

3. **`DelivererRestController`** (Nouveaux endpoints/ajustements à ajouter):
   - Mettre à jour `GET /api/deliverers/{id}/assignments` pour accepter un filtre optionnel `@RequestParam(required = false) StatutAffectation statut` et appeler `assignmentService.findMyAssignments(id, statut)`.
   - `GET /api/deliverers/{id}/current-delivery` -> Récupère la livraison active (commande + paquets + preuve de livraison) du livreur.
