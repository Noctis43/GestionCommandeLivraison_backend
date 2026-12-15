# Projet `GestionCommandeLivraison` — État Final et Documentation d'Implémentation

> **État final du projet : Totalement conforme et fonctionnel (Lots 0 à 12 validés).**
> L'ensemble des faiblesses, simulations, données en dur et codes morts identifiés lors de l'analyse initiale ont été intégralement refactorisés et corrigés avec des règles déterministes strictes.

---

## 1. Couverture des Cahiers des Charges (Projet 2 Textile + Projet 5 Livraison)

Toutes les exigences sont désormais **100% fonctionnelles (✅)** :

### 1.1 Projet 5 – Service de Livraison (✅ Conforme)
- **Création de commandes** : Adresses d'enlèvement (entrepôt entreprise par défaut), zones géographiques déterminées automatiquement par code postal, distance réelle Haversine (km), poids et volume calculés par produit, priorités sélectionnables (`BASSE`, `NORMALE`, `HAUTE`, `URGENTE`) et dates prévues dynamiques.
- **Livreurs & Véhicules** : Statut `EN_LIVRAISON` mis à jour automatiquement lors du départ en transit, retour à `DISPONIBLE` après livraison. Contrôle strict de `vehicule.enService`, de la capacité en poids ET en volume.
- **Attribution & Scoring** : Score déterministe sur 100 points dans `DelivererScoreCalculator` (zone +25, Haversine +25, charge +20, priorité +15, qualité/note +15).
- **Machine à états unique** : Implémentée dans `StatutCommande` et centralisée par `SuiviStatutCommandeService`. Transitions illégales bloquées avec exceptions explicites. Statuts `ECHEC_LIVRAISON` et `RETOURNEE` fully fonctionnels.
- **Tarification unique** : `ServiceTarification` appliquant les grilles tarifaires par zone ou globales, coefficients de zone, majorations de priorité et ventilation du prix (`prixTransport` + `prixProduits`). Restitution automatique du stock en cas d'annulation.
- **Preuve de livraison** : Code de confirmation à 6 chiffres généré à la création et vérifié lors de l'enregistrement de la preuve.
- **Statistiques réelles** : Toutes les données simulées en dur (`45.0`, `96.5`, etc.) ont été supprimées et remplacées par des calculs réels sur la base de données avec filtres par période (`jour`/`semaine`/`mois`), livreur et zone.

### 1.2 Projet 2 – Production Textile (✅ Conforme)
- **Workflow strict** : Démarrage, blocage/déblocage d'étapes, contrôles de passage d'étape (`startStep`, `completeStep`) et cumul des quantités par ligne.
- **Délais & Commandes à risque** : Durées prévues calculées à partir des temps standards produits (`minutesCoupeParPiece`, `minutesCoutureParPiece`, `minutesFinitionParPiece`) et de la capacité quotidienne. Détection des commandes à risque (`datePrevisionnelle > dateLivraisonPrevue`) et calcul du retard en jours.
- **Reprise Qualité & Annulation** : Boucle de reprise automatique après décision `NON_CONFORME` (réouverture de Couture ou Finition, incrément du compteur `nombreReprises`). Annulation autorisée tant que la coupe n'est pas dépassée.
- **Affectation des opérateurs** : Chaque étape est attribuée à un opérateur via `assignOperatorToStep`. L'écran opérateur ne liste que ses étapes attribuées.

---

## 2. Nouveaux Endpoints et Clés de Configuration

### Endpoints REST ajoutés
- `GET /api/production-orders/at-risk` : Récupère les commandes à risque de retard.
- `POST /api/production-orders/{id}/cancel` : Annule une commande textile.
- `POST /api/production-orders/{id}/steps/{typeEtape}/assign-operator` : Assigne un opérateur à une étape.
- `PUT /api/incidents/{id}/take-in-charge` : Prise en charge d'un incident.
- `PUT /api/incidents/{id}/close` : Clôture d'un incident.

### Clés de configuration (`application.properties`)
```properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/gestion_commande_livraison}
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:}

entreprise.entrepot.rue=${ENTREPOT_RUE:10 Rue de l'Entrepôt}
entreprise.entrepot.ville=${ENTREPOT_VILLE:Paris}
entreprise.entrepot.codePostal=${ENTREPOT_CP:75001}
entreprise.entrepot.pays=${ENTREPOT_PAYS:France}
entreprise.entrepot.latitude=${ENTREPOT_LAT:48.8566}
entreprise.entrepot.longitude=${ENTREPOT_LON:2.3522}

livraison.attribution.max-affectations-actives=3
livraison.incidents.max-tentatives=3
production.reprises.max=3
```

---

## 3. Qualité, Robustesse et Tests

- **Verrouillage optimiste** : Annotation `@Version` ajoutée sur `Commande` et `Livreur` avec gestion globale de `OptimisticLockingFailureException` (HTTP 409).
- **Tests unitaires et d'intégration** :
  - `SuiviStatutCommandeServiceTest`
  - `CalculateurDistanceUtilTest`
  - `ServiceTarificationTest`
  - `DelivererScoreCalculatorTest`
  - `ProofOfDeliveryServiceTest`
  - `ProductionWorkflowServiceTest`
  - `EndToEndIntegrationTest`
- **Exécution Maven** : `./mvnw clean compile` et `./mvnw test` fonctionnels sans erreur.
