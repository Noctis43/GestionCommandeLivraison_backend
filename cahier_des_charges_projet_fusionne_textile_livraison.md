# Cahier des charges — Plateforme intégrée de Production Textile & Livraison

**Projet fusionné : Projet 2 (Gestion de commandes textile) + Projet 5 (Système de gestion d'un service de livraison)**

Package racine proposé : `com.example.textilelivraison`

---

## Sommaire

1. [Contexte général](#1-contexte-général)
2. [Objectifs généraux](#2-objectifs-généraux)
3. [Vision d'ensemble : comment les deux modules s'articulent](#3-vision-densemble--comment-les-deux-modules-sarticulent)
4. [Modèle de domaine de référence (diagramme de classes)](#4-modèle-de-domaine-de-référence-diagramme-de-classes)
5. [Architecture technique obligatoire](#5-architecture-technique-obligatoire)
  - [5.1 Contrôleurs REST](#51-contrôleurs-rest-controllerrest)
  - [5.2 Contrôleurs Web / Thymeleaf](#52-contrôleurs-web--thymeleaf-controllerweb)
6. [Rôles et sécurité](#6-rôles-et-sécurité)
7. [Fonctionnalités détaillées](#7-fonctionnalités-détaillées)
8. [Règles métier et contraintes](#8-règles-métier-et-contraintes)
9. [DTO et validation](#9-dto-et-validation)
10. [Gestion centralisée des exceptions](#10-gestion-centralisée-des-exceptions)
11. [Pagination, tri, recherche, filtres](#11-pagination-tri-recherche-filtres)
12. [Transactions](#12-transactions)
13. [API REST — liste complète des endpoints](#13-api-rest--liste-complète-des-endpoints)
14. [Interface web Thymeleaf](#14-interface-web-thymeleaf)

---



## 1. Contexte général

Une entreprise textile fabrique des produits (vêtements) à la commande pour des clients particuliers et professionnels, puis assure elle-même la livraison des commandes terminées grâce à sa propre flotte de livreurs.

Le projet consiste à développer **une seule plateforme** couvrant :

- la gestion des commandes textiles et leur fabrication (découpe, couture, finition, contrôle qualité) ;
- la gestion de la livraison des commandes une fois fabriquées (attribution des livreurs, suivi, incidents, preuve de livraison, statistiques).

Les deux besoins exprimés initialement dans des cahiers des charges séparés (Projet 2 – textile, Projet 5 – livraison) sont donc fusionnés en un seul système cohérent, où la fabrication **alimente automatiquement** le processus de livraison.

## 2. Objectifs généraux

Le système devra permettre :

- de gérer les clients via une entité `Client` unique, commune aux commandes textiles et aux commandes de livraison ;
- de gérer un catalogue de produits unique, distinguant les produits « en stock » (`TypeProduit.EN_STOCK`, commandables immédiatement) des produits « sur mesure » (`TypeProduit.SUR_MESURE`, nécessitant fabrication) ;
- de router automatiquement chaque commande vers le bon circuit selon le type de produit commandé, sans intervention du client ;
- de créer et suivre des commandes textiles ;
- de planifier et contrôler la production (découpe, couture, finition) ;
- de bloquer les étapes lorsque les conditions nécessaires ne sont pas respectées ;
- de réaliser le contrôle qualité avant expédition ;
- de générer automatiquement une commande de livraison à partir d'une commande textile terminée ;
- de gérer les colis, les livreurs, les véhicules et les zones de livraison ;
- d'attribuer automatiquement les livraisons aux livreurs disponibles ;
- de calculer les prix de livraison ;
- de suivre les statuts de production **et** de livraison ;
- de gérer les incidents de livraison ;
- d'enregistrer la preuve de livraison ;
- de produire des statistiques de production et de livraison ;
- de calculer les délais et détecter les retards, à la production comme à la livraison.



## 3. Vision d'ensemble : comment les deux modules s'articulent

Le système est composé de deux modules métier reliés par des ponts explicites (déjà modélisés dans le diagramme de classes fourni) :

- **Module A — Production textile** : `CommandeTextile`, `LigneCommande`, `Produit`, `EtapeWorkflow` (`EtapeProduction`, `ControleQualite`, `LivraisonTextile`), `QuantiteEtape`, `HistoriqueEtape`, `UtilisateurTextile`.
- **Module B — Livraison** : `Client`, `Administrateur`, `Livreur`, `Vehicule`, `Zone`, `Adresse`, `Commande`, `Colis`, `Affectation`, `HistoriqueStatut`, `Incident`, `PreuveLivraison`, `GrilleTarifaire`.
- **Entité partagée** : `Client` (module B) est l'unique représentation du client final. Il n'existe plus de classe `ClientTextile` distincte : une `CommandeTextile` (module A) référence directement un `Client`, exactement comme une `Commande` de livraison. Cela élimine toute duplication d'identité entre les deux modules.
- **Ponts entre modules** :
  - `LivraisonTextile.expedier()` → génère une `Commande` de livraison (`genereCommandeLivraison`) ;
  - chaque `LigneCommande` terminée est emballée dans un ou plusieurs `Colis` (`emballeeDansColis`) ;
  - un `Produit` dont `estDisponibleImmediatement()` vaut `true` (`type = EN_STOCK`) génère directement un ou plusieurs `Colis` (`genereColisDirect`), sans passer par `CommandeTextile` ni par le circuit de production.

Le catalogue présenté au client est **unique** (`GET /api/products`) : il mélange produits `EN_STOCK` et `SUR_MESURE`. C'est le champ `Produit.type` — jamais un attribut porté par la commande — qui détermine, au moment de la création de la commande, lequel des deux cycles ci-dessous s'applique.

**Cycle de vie — produit** `SUR_MESURE` **(textile, circuit complet) :**

1. Un `Client` passe une `CommandeTextile` (statut `CREEE`) composée de `LigneCommande`.
2. La production démarre : 3 `EtapeProduction` sont exécutées dans l'ordre (`COUPE` → `COUTURE` → `FINITION`), chacune tracée par des `QuantiteEtape` et un `HistoriqueEtape`. La commande passe en `EN_PRODUCTION`.
3. Une fois la finition terminée, une `ControleQualite` est réalisée. La commande passe en `EN_CONTROLE_QUALITE`.
4. Si le résultat est `CONFORME`, la commande passe en `PRETE_LIVRAISON` ; sinon (`NON_CONFORME`), elle reste bloquée et ne peut pas être expédiée.
5. Une `LivraisonTextile` est créée puis expédiée (`expedier()`) : cela **génère automatiquement** une `Commande` de livraison (Module B), avec les `Colis` issus des `LigneCommande`.
6. Le module Livraison prend le relais : attribution automatique d'un `Livreur` via `Affectation`, suivi du statut (`HistoriqueStatut`), gestion d'éventuels `Incident`, puis `PreuveLivraison`.
7. La confirmation de réception (`confirmerReception()`) referme la boucle : la `CommandeTextile` passe au statut `LIVREE`, avec calcul du retard éventuel (`calculerRetard()`).

**Cycle de vie — produit** `EN_STOCK` **(normal, circuit direct) :**

1. Le client commande un `Produit` avec `type = EN_STOCK` et `quantiteStock > 0` (vérifié via `estDisponibleImmediatement()`).
2. Aucune `CommandeTextile`, aucune `EtapeProduction`, aucun `ControleQualite` n'est créé pour cette ligne.
3. Un ou plusieurs `Colis` sont générés directement depuis le `Produit` (`genereColisDirect`), et `quantiteStock` est décrémenté.
4. Une `Commande` de livraison (Module B) est créée directement avec le statut `CREEE`, comme n'importe quelle commande de livraison indépendante.
5. Le module Livraison prend le relais exactement comme à l'étape 6 du circuit `SUR_MESURE` : `Affectation`, `HistoriqueStatut`, `Incident`, `PreuveLivraison`, jusqu'à `LIVREE`. Il n'y a pas de boucle de confirmation vers un module A, puisqu'aucune `CommandeTextile` n'existe pour cette commande.

Si un même panier contient à la fois des produits `SUR_MESURE` et `EN_STOCK`, le système crée **deux commandes distinctes** (une `CommandeTextile` et une `Commande` de livraison directe), avec deux références de suivi — les deux entités n'étant pas conçues pour partager une identité commune en dehors du pont `expedier()` déjà prévu pour le circuit textile.

## 4. Modèle de domaine de référence (diagramme de classes)

> **Diagramme de classes de référence — version 3.** Par rapport à la version 2 (qui introduisait `TypeProduit`, `quantiteStock`, `estDisponibleImmediatement()` et la relation `Produit -- Colis`), cette version corrige trois redondances identifiées dans le modèle fusionné :
>
> 1. **Suppression de** `ClientTextile` : ses attributs (`type: TypeClient`, `raisonSociale`) sont fusionnés dans `Client`, qui devient l'unique entité client utilisée par les deux modules. La relation `CommandeTextile -- Client` remplace `CommandeTextile -- ClientTextile`, et le pont `estAussiClientLivraison` disparaît (il n'a plus lieu d'être, puisqu'il n'y a plus deux identités à relier).
> 2. **Suppression de la valeur** `ADMIN` **dans** `RoleUtilisateur` : ce rôle chevauchait la classe `Administrateur`, déjà un sous-type de `Utilisateur` à part entière. `RoleUtilisateur` ne couvre plus que le personnel de production/livraison (`UtilisateurTextile`).
> 3. **Suppression de** `StatistiqueRapport` : cette classe n'avait aucune relation modélisée avec le reste du domaine et faisait double emploi avec le DTO `StatisticsResponse` (section 9). Les statistiques restent exposées via `/api/statistics/`*, calculées par agrégation, sans entité persistée dédiée.
>
> Le reste du diagramme — classes, attributs, méthodes, relations — est inchangé. Cette version est l'unique source de vérité pour le projet.

```mermaid
classDiagram
    direction TB

    %% ===================== ENUMERATIONS =====================
    class Priorite {
        <<enumeration>>
        NORMALE
        URGENTE
        TRES_URGENTE
    }

    class StatutCommandeTextile {
        <<enumeration>>
        CREEE
        EN_PRODUCTION
        EN_CONTROLE_QUALITE
        PRETE_LIVRAISON
        LIVREE
        ANNULEE
    }

    class StatutEtape {
        <<enumeration>>
        NON_DEMARREE
        EN_COURS
        TERMINEE
        BLOQUEE
    }

    class TypeEtape {
        <<enumeration>>
        COUPE
        COUTURE
        FINITION
    }

    class ResultatControle {
        <<enumeration>>
        CONFORME
        NON_CONFORME
    }

    class TypeProduit {
        <<enumeration>>
        EN_STOCK
        SUR_MESURE
    }

    class TypeClient {
        <<enumeration>>
        PARTICULIER
        ENTREPRISE
    }

    class RoleUtilisateur {
        <<enumeration>>
        RESPONSABLE_PRODUCTION
        OPERATEUR
        CONTROLEUR_QUALITE
        RESPONSABLE_LIVRAISON
        COMMERCIAL
    }

    class StatutCommande {
        <<enumeration>>
        CREEE
        ASSIGNEE
        PRISE_EN_CHARGE
        EN_TRANSIT
        LIVREE
        ANNULEE
        ECHEC_LIVRAISON
        RETOURNEE
    }

    class StatutLivreur {
        <<enumeration>>
        DISPONIBLE
        EN_LIVRAISON
        INDISPONIBLE
        PAUSE
    }

    class PrioriteCommande {
        <<enumeration>>
        BASSE
        NORMALE
        HAUTE
        URGENTE
    }

    class TypeVehicule {
        <<enumeration>>
        VELO
        MOTO
        VOITURE
        CAMIONNETTE
        CAMION
    }

    class TypeIncident {
        <<enumeration>>
        CLIENT_ABSENT
        ADRESSE_INCORRECTE
        COLIS_ENDOMMAGE
        VEHICULE_EN_PANNE
        REFUS_CLIENT
    }

    class StatutIncident {
        <<enumeration>>
        OUVERT
        EN_COURS
        RESOLU
        FERME
    }

    class StatutAffectation {
        <<enumeration>>
        PROPOSEE
        CONFIRMEE
        REFUSEE
        ANNULEE
    }

    %% ===================== MODULE B : UTILISATEUR UNIFIE =====================
    class Utilisateur {
        <<abstract>>
        -Long id
        -String nom
        -String prenom
        -String email
        -String motDePasse
        -String telephone
        -LocalDateTime dateCreation
        -boolean actif
        +authentifier(String email, String motDePasse) boolean
        +modifierProfil() void
    }

    class Client {
        -TypeClient type
        -String raisonSociale
        -String adresseFacturation
        +passerCommande(Commande commande) Commande
        +consulterHistorique() List~Commande~
        +getCommandesTextile() List~CommandeTextile~
    }

    class Administrateur {
        -String niveauAcces
        +configurerTarifs(GrilleTarifaire grille) void
    }

    class Livreur {
        -String numeroPermis
        -StatutLivreur statut
        -double capaciteMaximale
        -double capaciteRestante
        -double noteMoyenne
        -int nombreLivraisonsEffectuees
        +estDisponible() boolean
        +capaciteDisponible() double
        +accepterAffectation(Affectation affectation) boolean
        +demarrerLivraison(Commande commande) void
        +terminerLivraison(Commande commande) void
        +signalerIncident(Commande commande, TypeIncident type) Incident
    }

    %% ===================== MODULE A : UTILISATEUR TEXTILE HERITE DE UTILISATEUR =====================
    class UtilisateurTextile {
        -RoleUtilisateur role
        +getEtapesResponsable() List~EtapeWorkflow~
    }

    class CommandeTextile {
        -String numero
        -LocalDate dateCommande
        -LocalDate dateLivraisonPrevue
        -LocalDate dateLivraisonReelle
        -Priorite priorite
        -StatutCommandeTextile statut
        -BigDecimal montantTotal
        +calculerMontantTotal() BigDecimal
        +calculerRetard() int
        +estEnRetard() boolean
        +peutEtreLivree() boolean
        +demarrerProduction() void
        +changerStatut(StatutCommandeTextile nouveauStatut) void
    }

    class LigneCommande {
        -int quantiteCommandee
        -String taille
        -String couleur
        -BigDecimal prixUnitaire
        -int quantiteProduite
        +calculerSousTotal() BigDecimal
        +quantiteRestante() int
    }

    class Produit {
        -String code
        -String nom
        -String description
        -String categorie
        -String matiere
        -BigDecimal prixUnitaireBase
        -TypeProduit type
        -int quantiteStock
        +estDisponibleImmediatement() boolean
    }

    class EtapeWorkflow {
        <<abstract>>
        -StatutEtape statut
        -LocalDate dateDebut
        -LocalDate dateFinPrevue
        -LocalDate dateFinReelle
        -String commentaire
        +demarrer() void
        +terminer() void
        +bloquer(raison String) void
        +estTerminee() boolean
        +estEnRetard() boolean
    }

    class EtapeProduction {
        -TypeEtape type
        -int ordre
        +etapePrecedenteTerminee() boolean
        +enregistrerQuantite(LigneCommande ligne, int quantite) void
    }

    class ControleQualite {
        -ResultatControle resultat
        -LocalDate dateControle
        +valider() void
        +rejeter(motif String) void
        +estConforme() boolean
    }

    class LivraisonTextile {
        -String adresseLivraison
        -String transporteur
        -String modeLivraison
        -LocalDate dateLivraisonEffective
        +expedier() void
        +confirmerReception() void
    }

    class QuantiteEtape {
        -int quantiteTraitee
        -LocalDateTime dateEnregistrement
        +verifierCoherence(int quantitePrecedente) boolean
    }

    class HistoriqueEtape {
        -StatutEtape ancienStatut
        -StatutEtape nouveauStatut
        -LocalDateTime dateChangement
        -String commentaire
    }

    %% ===================== MODULE B : ENTITES DE LIVRAISON =====================
    class Vehicule {
        -TypeVehicule type
        -String immatriculation
        -String marque
        -String modele
        -double capaciteChargeKg
        -double capaciteVolumeM3
        -boolean enService
    }

    class Zone {
        -String nom
        -List~String~ codesPostaux
        -String description
    }

    class Adresse {
        -String rue
        -String complement
        -String ville
        -String codePostal
        -String pays
        -double latitude
        -double longitude
    }

    class Commande {
        -String numero
        -LocalDateTime dateCreation
        -LocalDateTime datePrevue
        -double poidsTotal
        -double volumeTotal
        -PrioriteCommande priorite
        -double distanceKm
        -double prix
        -StatutCommande statut
        +calculerPrix() double
        +peutTransitionnerVers(StatutCommande nouveauStatut) boolean
        +changerStatut(StatutCommande nouveauStatut) void
        +estModifiable() boolean
    }

    class Colis {
        -String reference
        -String description
        -double poids
        -double volume
        -boolean fragile
    }

    class Affectation {
        -double score
        -LocalDateTime dateAffectation
        -LocalDateTime dateReponse
        -StatutAffectation statut
        -String commentaire
    }

    class HistoriqueStatut {
        -StatutCommande statutPrecedent
        -StatutCommande nouveauStatut
        -LocalDateTime dateChangement
        -String acteur
        -String commentaire
    }

    class Incident {
        -TypeIncident type
        -LocalDateTime date
        -String description
        -StatutIncident statut
        -String resolution
        -LocalDateTime dateResolution
    }

    class PreuveLivraison {
        -LocalDateTime dateHeure
        -String nomReceptionnaire
        -String codeConfirmation
        -String signatureUrl
        -String commentaire
        +estComplete() boolean
    }

    class GrilleTarifaire {
        -double prixBase
        -double prixParKm
        -double prixParKg
        -double prixParM3
        -double majorationPrioriteHaute
        -double majorationPrioriteUrgente
        -LocalDateTime dateEffective
        -boolean active
    }

    %% ===================== HERITAGES =====================
    Utilisateur <|-- Client
    Utilisateur <|-- Administrateur
    Utilisateur <|-- Livreur
    Utilisateur <|-- UtilisateurTextile

    EtapeWorkflow <|-- EtapeProduction
    EtapeWorkflow <|-- ControleQualite
    EtapeWorkflow <|-- LivraisonTextile

    %% ===================== RELATIONS - MODULE A =====================
    Client "1" -- "0..*" CommandeTextile : passe
    CommandeTextile "1" *-- "1..*" LigneCommande : contient
    LigneCommande "0..*" -- "1" Produit : concerne

    CommandeTextile "1" *-- "1..*" EtapeProduction : comporte
    CommandeTextile "1" *-- "0..1" ControleQualite : soumise a
    CommandeTextile "1" *-- "0..1" LivraisonTextile : fait objet de

    EtapeProduction "1" -- "0..*" QuantiteEtape : mesure
    LigneCommande "1" -- "0..*" QuantiteEtape : concerne

    EtapeWorkflow "0..*" -- "0..1" UtilisateurTextile : responsable
    HistoriqueEtape "0..*" -- "0..1" UtilisateurTextile : auteur
    EtapeWorkflow "1" *-- "0..*" HistoriqueEtape : historise

    %% ===================== RELATIONS - MODULE B =====================
    Client "1" -- "0..*" Adresse : possede
    Client "1" -- "0..*" Commande : passe
    Commande "1" *-- "1..*" Colis : contient
    Commande "0..*" --> "1" Adresse : adresseEnlevement
    Commande "0..*" --> "1" Adresse : adresseLivraison
    Commande "0..*" --> "1" Zone : appartientA

    Livreur "0..*" --> "1" Zone : opereDans
    Livreur "1" --> "1" Vehicule : conduit

    Commande "1" -- "0..*" Affectation : historiqueAttribution
    Livreur "1" -- "0..*" Affectation : recoit

    Commande "1" -- "0..*" HistoriqueStatut : historique
    Commande "1" -- "0..*" Incident : faitObjetDe
    Livreur "1" -- "0..*" Incident : declare
    Commande "1" *-- "0..1" PreuveLivraison : preuve

    Administrateur "1" -- "0..*" GrilleTarifaire : configure
    GrilleTarifaire "0..*" -- "0..1" Zone : appliqueA

    %% ===================== PONTS ENTRE MODULES =====================
    LivraisonTextile "1" --> "0..1" Commande : genereCommandeLivraison
    LigneCommande "1" --> "0..*" Colis : emballeeDansColis
    Produit "1" --> "0..*" Colis : genereColisDirect

    %% ===================== NOTES =====================
    note for Commande "Workflow : CREEE -> ASSIGNEE -> PRISE_EN_CHARGE -> EN_TRANSIT -> LIVREE"
    note for Client "Entite unique et partagee entre les deux modules : une meme instance de Client passe aussi bien des CommandeTextile (module A) que des Commande de livraison (module B). Aucune classe ClientTextile separee."
    note for UtilisateurTextile "Herite de Utilisateur : possede email/motDePasse pour s'authentifier"
    note for Produit "EN_STOCK : commandable directement (estDisponibleImmediatement), genere un Colis (genereColisDirect), sans passer par CommandeTextile.<br/>SUR_MESURE : necessite le circuit CommandeTextile -> production -> controle qualite -> LivraisonTextile."
```





## 5. Architecture technique obligatoire

Le projet doit respecter l'architecture en couches commune imposée pour tous les projets, appliquée ici au package racine `com.example.textilelivraison` :

```
com.projet.GestionCommande
│
├── config
├── controller
│   ├── rest
│   └── web
│
├── dto
│   ├── request
│   └── response
│
├── entity
├── repository
├── service
│   └── impl
│
├── exception
├── mapper
├── security
└── util
```

Règles associées :

- **Deux modes d'accès obligatoires**, s'appuyant sur la **même couche métier** (`service`) :
  - **A. API REST** : destinée à un client externe. Elle doit utiliser HTTP correctement, retourner les codes HTTP appropriés (ex. `POST /api/production-orders` → `201 Created` ; ressource inexistante → `404 Not Found`), valider les données entrantes/sortantes, et manipuler exclusivement des DTO.
  - **B. Application MVC Thymeleaf** : seconde interface, qui exploite le même backend métier selon le flux `Navigateur → @Controller → @Service → @Repository`.
- Les deux contrôleurs (`controller.rest` et `controller.web`) doivent donc réutiliser **exactement la même couche** `service`, sans dupliquer la logique métier.
- Le package `entity` contient les classes du diagramme de classes de référence (section 4), sans aucune adaptation qui en changerait la structure.



### 5.1 Contrôleurs REST (`controller.rest`)

Un contrôleur REST par ressource métier, exposant les endpoints de la section 13 et manipulant exclusivement des DTO :


| Contrôleur                         | Ressources exposées                                                                                                                        |
| ---------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------ |
| `AuthRestController`               | `/api/auth/**`                                                                                                                             |
| `UserRestController`               | `/api/users/**`                                                                                                                            |
| `ClientRestController`             | `/api/clients/**`                                                                                                                          |
| `ProductRestController`            | `/api/products/**`                                                                                                                         |
| `OrderRestController`              | `/api/orders` (routage `SUR_MESURE` / `EN_STOCK`)                                                                                          |
| `ProductionOrderRestController`    | `/api/production-orders`, `/api/production-orders/{id}`, `/api/production-orders/delayed`, `/api/production-orders/{id}/lines/**`          |
| `ProductionWorkflowRestController` | `/api/production-orders/{id}/production/**`                                                                                                |
| `QualityControlRestController`     | `/api/production-orders/{id}/quality-control/**`                                                                                           |
| `ShippingBridgeRestController`     | `/api/production-orders/{id}/ship`, `/api/production-orders/{id}/delivery-order`, `/api/production-orders/{id}/delivery/confirm-reception` |
| `DeliveryOrderRestController`      | `/api/delivery-orders/**` (hors affectations/incidents/preuve)                                                                             |
| `DelivererRestController`          | `/api/deliverers/**`                                                                                                                       |
| `VehicleRestController`            | `/api/vehicles/**`                                                                                                                         |
| `ZoneRestController`               | `/api/zones/**`                                                                                                                            |
| `AssignmentRestController`         | `/api/delivery-orders/{id}/assignments`, `/api/assignments/**`, `/api/deliverers/{id}/assignments`                                         |
| `IncidentRestController`           | `/api/delivery-orders/{id}/incidents`, `/api/incidents/**`                                                                                 |
| `ProofOfDeliveryRestController`    | `/api/delivery-orders/{id}/proof-of-delivery`                                                                                              |
| `PricingGridRestController`        | `/api/pricing-grids/**`                                                                                                                    |
| `StatisticsRestController`         | `/api/statistics/**`                                                                                                                       |




### 5.2 Contrôleurs Web / Thymeleaf (`controller.web`)

Un contrôleur Web par écran de la section 14, appelant **les mêmes classes** `service` que les contrôleurs REST correspondants (règle 1 des exigences techniques communes) :


| Contrôleur                        | Page(s) Thymeleaf                                                                                          |
| --------------------------------- | ---------------------------------------------------------------------------------------------------------- |
| `DashboardWebController`          | Tableau de bord global (production + livraison)                                                            |
| `CatalogWebController`            | Catalogue produits (client) : consultation unifiée, commande en un clic, routage `SUR_MESURE` / `EN_STOCK` |
| `ProductionOrderWebController`    | Commandes textiles : liste, création, détail, lignes                                                       |
| `ProductionWorkflowWebController` | Workflow de production (vue visuelle des étapes, saisie des quantités, blocage)                            |
| `QualityControlWebController`     | Contrôle qualité                                                                                           |
| `ShippingBridgeWebController`     | Expédition (déclenchement du pont vers la livraison)                                                       |
| `DeliveryOrderWebController`      | Commandes de livraison : liste, détail, suivi                                                              |
| `DelivererWebController`          | Livreurs, véhicules, zones                                                                                 |
| `AssignmentWebController`         | Affectation automatique (proposition de score, confirmation/refus)                                         |
| `IncidentWebController`           | Incidents                                                                                                  |
| `ProofOfDeliveryWebController`    | Preuves de livraison                                                                                       |
| `PricingGridWebController`        | Tarification (grilles par zone)                                                                            |
| `StatisticsWebController`         | Statistiques (production, livraison, chiffre d'affaires)                                                   |
| `HistoryWebController`            | Historique global (commandes, étapes, statuts)                                                             |
| `UserWebController`               | Gestion des utilisateurs et des rôles (réservée à l'administrateur)                                        |


> Chaque paire de contrôleurs (REST + Web) portant sur la même ressource appelle la **même interface** `service` (ex. `ProductionOrderRestController` et `ProductionOrderWebController` appellent tous deux `ProductionOrderService`), afin de ne jamais dupliquer la logique métier entre les deux modes d'accès.



## 6. Rôles et sécurité

Le système gère plusieurs rôles techniques Spring Security, communs à l'ensemble des projets :

- `ADMIN` : configuration (tarifs, zones, comptes) ;
- `MANAGER` : gestion métier (production ou livraison) ;
- `OPERATOR` : opérations quotidiennes (production, contrôle qualité) ;
- `USER` : consultation ou actions limitées (client) ;
- `LIVREUR` (rôle additionnel indispensable, car le diagramme définit `Livreur` comme un acteur à part entière avec des actions dédiées `accepterAffectation`, `demarrerLivraison`, `terminerLivraison`, `signalerIncident`).

Ces rôles techniques encadrent l'accès aux endpoints. Ils se combinent avec l'énumération métier `RoleUtilisateur` du diagramme (propre à `UtilisateurTextile`), qui affine les droits **à l'intérieur** du module production :


| Rôle Spring Security | Acteur(s) du diagramme                                           | `RoleUtilisateur` associé | Droits typiques                                                                                       |
| -------------------- | ---------------------------------------------------------------- | ------------------------- | ----------------------------------------------------------------------------------------------------- |
| `ADMIN`              | `Administrateur` (classe dédiée, ne porte pas `RoleUtilisateur`) | —                         | Configuration des `GrilleTarifaire`, consultation des statistiques agrégées, gestion des utilisateurs |
| `MANAGER`            | `UtilisateurTextile`                                             | `RESPONSABLE_PRODUCTION`  | Planification de la production, déblocage d'étapes, priorisation des commandes                        |
| `MANAGER`            | `UtilisateurTextile`                                             | `RESPONSABLE_LIVRAISON`   | Validation des affectations, gestion des zones, suivi des livreurs                                    |
| `OPERATOR`           | `UtilisateurTextile`                                             | `OPERATEUR`               | Démarrage/fin des étapes `EtapeProduction`, saisie des `QuantiteEtape`                                |
| `OPERATOR`           | `UtilisateurTextile`                                             | `CONTROLEUR_QUALITE`      | Validation/rejet du `ControleQualite`                                                                 |
| `USER`               | `UtilisateurTextile`                                             | `COMMERCIAL`              | Création de commandes textiles pour le compte des clients                                             |
| `USER`               | `Client`                                                         | —                         | Passage de commande (textile et/ou livraison), consultation de l'historique, suivi de livraison       |
| `LIVREUR`            | `Livreur`                                                        | —                         | Acceptation d'affectation, démarrage/fin de livraison, déclaration d'incident                         |


> `Administrateur` est un sous-type direct de `Utilisateur` (comme `Client` et `Livreur`), au même titre que `UtilisateurTextile` — il ne porte donc pas l'énumération `RoleUtilisateur`, qui reste propre au personnel de production/livraison (`UtilisateurTextile`). Il n'y a plus de valeur `ADMIN` dans `RoleUtilisateur` : l'administration globale est portée uniquement par la classe `Administrateur`, ce qui évite toute ambiguïté entre les deux notions.



## 7. Fonctionnalités détaillées



### 7.1 Gestion des clients et utilisateurs

- Créer/consulter/modifier un `Client` unique (`type` : `PARTICULIER` ou `ENTREPRISE`, raison sociale le cas échéant), avec ses `Adresse` associées. Ce même `Client` sert indifféremment à passer des `CommandeTextile` (module A) et des `Commande` de livraison (module B) : il n'existe qu'une seule table client, plus de duplication d'identité à gérer entre deux entités séparées.
- Authentification unifiée via `Utilisateur.authentifier()` (email + mot de passe), quel que soit le sous-type (`Client`, `Administrateur`, `Livreur`, `UtilisateurTextile`).



### 7.2 Gestion du catalogue produits

- Gérer les `Produit` (code, nom, description, catégorie, matière, prix unitaire de base, `type` : `EN_STOCK` ou `SUR_MESURE`, `quantiteStock`).
- Associer un `Produit` à chaque `LigneCommande` (circuit `SUR_MESURE`, section 7.3).
- Exposer un catalogue unique (`GET /api/products`), mélangeant les deux types, filtrable par `type` (section 11).
- `estDisponibleImmediatement()` renvoie `true` uniquement si `type = EN_STOCK` et `quantiteStock > 0` ; c'est cette méthode qui conditionne l'accès au circuit direct décrit en 7.6.1.



### 7.3 Gestion des commandes textiles

Une `CommandeTextile` comporte : numéro, client, date de commande, date de livraison prévue/réelle, priorité (`Priorite` : `NORMALE`, `URGENTE`, `TRES_URGENTE`), statut (`StatutCommandeTextile`), montant total, et une ou plusieurs `LigneCommande` (produit, quantité commandée, taille, couleur, prix unitaire, quantité produite).

- Créer une commande textile avec ses lignes.
- Calculer le montant total (`calculerMontantTotal()`).
- Calculer le retard (`calculerRetard()`) et savoir si la commande est en retard (`estEnRetard()`).
- Vérifier si une commande peut être livrée (`peutEtreLivree()`).
- Identifier les commandes susceptibles d'être livrées en retard, pour affichage prioritaire au tableau de bord.



### 7.4 Workflow de production

Chaque `CommandeTextile` comporte 1 à N `EtapeProduction` (type `COUPE`, `COUTURE`, `FINITION`, avec un `ordre`), héritant de `EtapeWorkflow` (statut `StatutEtape` : `NON_DEMARREE`, `EN_COURS`, `TERMINEE`, `BLOQUEE` ; dates de début/fin prévue/réelle ; commentaire).

- Démarrer la production (`demarrerProduction()`) : passage du statut de la commande à `EN_PRODUCTION` et création/activation de la première étape.
- Une étape ne peut démarrer que si l'étape précédente est terminée (`etapePrecedenteTerminee()`) — impossible de commencer la couture si la coupe n'est pas terminée.
- Enregistrer les quantités traitées à chaque étape (`enregistrerQuantite()`), matérialisées par des `QuantiteEtape` (quantité traitée, date d'enregistrement), avec vérification de cohérence (`verifierCoherence()`) par rapport à l'étape précédente ou à la quantité commandée.
- Bloquer une étape avec une raison (`bloquer(raison)`) si une incohérence ou un problème est détecté.
- Historiser chaque changement de statut d'étape via `HistoriqueEtape` (ancien statut, nouveau statut, date, commentaire, auteur = `UtilisateurTextile` responsable).
- Chaque `EtapeWorkflow` (et chaque `HistoriqueEtape`) est rattachée à un `UtilisateurTextile` responsable, consultable via `getEtapesResponsable()`.



### 7.5 Contrôle qualité

- Une fois `FINITION` terminée, créer une `ControleQualite` (résultat `CONFORME`/`NON_CONFORME`, date de contrôle), qui fait passer la commande en `EN_CONTROLE_QUALITE`.
- Valider (`valider()`) → résultat `CONFORME` → la commande passe en `PRETE_LIVRAISON`.
- Rejeter (`rejeter(motif)`) → résultat `NON_CONFORME` → la commande reste bloquée, ne peut pas être expédiée.
- Vérifier la conformité via `estConforme()`.



### 7.6 Pont production → livraison (expédition)

- Une fois la commande `PRETE_LIVRAISON`, créer une `LivraisonTextile` (adresse de livraison, transporteur, mode de livraison).
- Expédier (`expedier()`) : cette action déclenche automatiquement :
  - l'emballage de chaque `LigneCommande` dans un ou plusieurs `Colis` (`emballeeDansColis`) ;
  - la génération d'une `Commande` de livraison correspondante (`genereCommandeLivraison`), avec poids/volume calculés à partir des colis, adresse de livraison reprise du `Client` (déjà rattaché à la `CommandeTextile` d'origine), et statut initial `CREEE`.
- Confirmer la réception (`confirmerReception()`) une fois la livraison effectuée côté module Livraison : renseigne `dateLivraisonEffective`, fait passer la `CommandeTextile` en `LIVREE` et calcule `dateLivraisonReelle`.



### 7.6.1 Commande directe (produits en stock)

Circuit alternatif au pont 7.6, pour les lignes de commande dont le `Produit` a `estDisponibleImmediatement() = true`.

- Au clic « Commander » sur un `Produit` `EN_STOCK`, le service d'orchestration vérifie `estDisponibleImmediatement()` avant toute autre étape.
- Si disponible : génération directe d'un ou plusieurs `Colis` depuis le `Produit` (`genereColisDirect`), décrémentation de `quantiteStock`, puis création d'une `Commande` de livraison (statut `CREEE`) — **sans** créer de `CommandeTextile`, `EtapeProduction` ni `ControleQualite`.
- Si `quantiteStock` insuffisant : rejet de la commande (`BusinessException`, voir section 10), pas de création de `Commande`.
- Une commande créée par ce circuit rejoint ensuite le workflow standard du module Livraison (section 7.9 et suivantes) au même titre qu'une commande générée par le pont 7.6.
- Ce circuit ne produit aucune `CommandeTextile` : il n'y a donc pas de boucle de confirmation de réception vers le module A pour ces commandes.



### 7.7 Gestion des livraisons (commandes et colis)

Une `Commande` de livraison comporte : numéro, date de création, date prévue, poids total, volume total, priorité (`PrioriteCommande` : `BASSE`, `NORMALE`, `HAUTE`, `URGENTE`), distance, prix, statut (`StatutCommande`), et un ou plusieurs `Colis` (référence, description, poids, volume, fragile).

- Créer une commande de livraison (manuellement ou automatiquement via le pont 7.6).
- Calculer le prix (`calculerPrix()`), à partir de la `GrilleTarifaire` applicable.
- Gérer les colis rattachés (ajout, consultation).



### 7.8 Gestion des livreurs et véhicules

Un `Livreur` comporte : identité, téléphone, `Vehicule` (type `VELO`, `MOTO`, `VOITURE`, `CAMIONNETTE`, `CAMION`, immatriculation, marque, modèle, capacités), `Zone` d'activité, statut (`StatutLivreur` : `DISPONIBLE`, `EN_LIVRAISON`, `INDISPONIBLE`, `PAUSE`), capacité maximale/restante, note moyenne, nombre de livraisons effectuées.

- Vérifier la disponibilité (`estDisponible()`) et la capacité disponible (`capaciteDisponible()`).
- Accepter une affectation (`accepterAffectation()`), démarrer une livraison (`demarrerLivraison()`), la terminer (`terminerLivraison()`).
- Signaler un incident (`signalerIncident()`).
- Gérer les `Zone` (nom, codes postaux, description) et les `Vehicule` (mise en/hors service).



### 7.9 Attribution automatique des livraisons

- Rechercher les livreurs compatibles selon : disponibilité, distance, zone, capacité du véhicule, nombre de livraisons déjà affectées, priorité de la commande.
- Calculer un score par livreur candidat et créer une `Affectation` (score, date d'affectation, date de réponse, statut `StatutAffectation` : `PROPOSEE`, `CONFIRMEE`, `REFUSEE`, `ANNULEE`, commentaire).
- Sélectionner le livreur ayant le meilleur score ; conserver l'historique des affectations proposées/refusées par commande (`historiqueAttribution`) et par livreur (`recoit`).



### 7.10 Suivi des statuts et historique

- Workflow de la `Commande` de livraison : `CREEE` → `ASSIGNEE` → `PRISE_EN_CHARGE` → `EN_TRANSIT` → `LIVREE`, avec états alternatifs `ANNULEE`, `ECHEC_LIVRAISON`, `RETOURNEE`.
- Contrôler les transitions autorisées (`peutTransitionnerVers()`) et empêcher les transitions incohérentes (`changerStatut()`) : par exemple, une commande `LIVREE` ne peut plus revenir à `EN_TRANSIT`.
- Historiser chaque changement via `HistoriqueStatut` (statut précédent, nouveau statut, date, acteur, commentaire).
- Vérifier si une commande est encore modifiable (`estModifiable()`).



### 7.11 Gestion des incidents

Le livreur peut signaler un incident (`TypeIncident` : `CLIENT_ABSENT`, `ADRESSE_INCORRECTE`, `COLIS_ENDOMMAGE`, `VEHICULE_EN_PANNE`, `REFUS_CLIENT`).

- Un `Incident` est enregistré avec : type, date, description, statut (`StatutIncident` : `OUVERT`, `EN_COURS`, `RESOLU`, `FERME`), résolution, date de résolution, commande concernée, livreur déclarant.
- Un incident doit pouvoir être suivi jusqu'à sa résolution.



### 7.12 Preuve de livraison

- Pour qu'une `Commande` soit clôturée comme `LIVREE`, une `PreuveLivraison` doit être enregistrée (date et heure, nom du réceptionnaire, code de confirmation, URL de signature, commentaire).
- Vérifier que la preuve est complète (`estComplete()`) avant d'autoriser la clôture de la commande.



### 7.13 Tarification

- Gérer des `GrilleTarifaire` (prix de base, prix par km, prix par kg, prix par m³, majoration priorité haute/urgente, date effective, active), configurables par l'`Administrateur` (`configurerTarifs()`).
- Une grille peut être appliquée à une `Zone` spécifique (`appliqueA`).
- Le calcul du prix d'une commande de livraison (`calculerPrix()`) s'appuie sur la grille tarifaire active applicable à la zone concernée, la distance, le poids, le volume et la priorité.



### 7.14 Statistiques

Les statistiques ne sont **pas persistées** dans une entité dédiée : elles sont calculées à la volée par agrégation sur les entités existantes du diagramme, puis renvoyées via des DTO de réponse (`StatisticsResponse`, section 9). Il n'existe donc pas de table « rapport » à maintenir.

- L'`Administrateur` (et tout rôle autorisé) consulte ces statistiques via `GET /api/statistics/*` (période, nombre de livraisons, taux de réussite, délai moyen, chiffre d'affaires).
- Les statistiques de livraison doivent pouvoir être filtrées par jour, semaine, mois, livreur, zone ; elles incluent également le taux d'échec, le nombre de livraisons par livreur, le revenu moyen et la distance totale parcourue — calculées par agrégation sur `Commande`, `Affectation`, `HistoriqueStatut` et `Incident`.
- Les statistiques de production (délai moyen de fabrication, taux de conformité au contrôle qualité, quantités produites par étape, nombre de commandes en retard) sont calculées par agrégation sur `CommandeTextile`, `EtapeProduction`, `QuantiteEtape` et `ControleQualite`.



## 8. Règles métier et contraintes

**Catalogue et routage des commandes :**

- Le type d'un `Produit` (`EN_STOCK` / `SUR_MESURE`) détermine seul le circuit suivi par la commande ; cette information ne doit jamais être dupliquée ou redécidée au niveau de `Commande` ou `CommandeTextile`.
- Un produit `SUR_MESURE` ne peut jamais être commandé via le circuit direct (7.6.1), même si un stock lui est renseigné par erreur.
- Un produit `EN_STOCK` ne peut être commandé que si `estDisponibleImmediatement()` est vrai ; dans le cas contraire, la commande est rejetée avant toute création d'entité.
- Un panier mixte (produits `EN_STOCK` et `SUR_MESURE`) génère deux commandes distinctes, chacune suivant son propre cycle de vie et son propre statut ; le système ne doit pas tenter de les fusionner en une seule entité.

**Production textile :**

- Impossible de démarrer une étape (`COUTURE`, `FINITION`) si l'étape précédente n'est pas `TERMINEE`.
- Impossible de déclarer, à une étape, une quantité traitée supérieure à celle validée à l'étape précédente (`verifierCoherence()`), ni supérieure à la quantité commandée sur la `LigneCommande`.
- Impossible de produire plus que la quantité commandée.
- Une commande dont le contrôle qualité est `NON_CONFORME` ne peut pas être validée pour livraison, ni expédiée.
- Une commande déjà `LIVREE` ne peut plus être modifiée, ni repasser à un statut antérieur.
- Le système doit calculer la durée prévue, la durée réelle, le retard, et identifier les commandes susceptibles d'être livrées en retard.
- Les commandes de priorité `URGENTE` / `TRES_URGENTE` doivent pouvoir être mises en avant dans le tableau de bord de production.

**Livraison :**

- Le système doit empêcher toute transition de statut incohérente sur une `Commande` de livraison (ex. `LIVREE` → `EN_TRANSIT` interdit).
- L'attribution automatique doit s'appuyer sur un score combinant disponibilité, distance, zone, capacité véhicule, charge actuelle du livreur et priorité de la commande.
- Une commande ne peut être clôturée comme `LIVREE` que si la `PreuveLivraison` est complète (informations obligatoires présentes).
- Les tarifs (`GrilleTarifaire`) doivent être configurables uniquement par l'administrateur, et versionnés (date effective, active/inactive).
- Les statistiques doivent rester filtrables par période et par dimension (livreur, zone).

**Pont production ↔ livraison (règles spécifiques au projet fusionné) :**

- Une `CommandeTextile` ne peut être expédiée (`expedier()`) que si son statut est `PRETE_LIVRAISON` (donc contrôle qualité `CONFORME`).
- La `Commande` de livraison générée automatiquement doit avoir un poids et un volume total cohérents avec la somme des `Colis` issus des `LigneCommande` de la commande textile d'origine.
- La confirmation de réception côté livraison (`PreuveLivraison` complète + `Commande.statut = LIVREE`) est la condition qui permet à `LivraisonTextile.confirmerReception()` de faire passer la `CommandeTextile` à `LIVREE`.
- Un même client final est représenté par une seule instance de `Client`, utilisée à la fois pour ses `CommandeTextile` et ses `Commande` de livraison ; aucune entité `ClientTextile` distincte n'existe, donc aucune duplication d'identité n'est possible par construction.



## 9. DTO et validation

Il est interdit d'exposer directement les entités JPA (`entity`) dans l'API REST. Chaque ressource métier expose des DTO dédiés dans `dto.request` / `dto.response`, par exemple :

- `CreateProductRequest`, `UpdateProductRequest`, `ProductResponse` (inclut `type`, `quantiteStock`, `estDisponibleImmediatement`)
- `CreateOrderRequest` (liste de `{produitId, quantite, taille?, couleur?}`), `CreateOrderResponse` (répartit les lignes créées entre `commandesTextiles` et `commandesLivraison` selon le routage)
- `CreateProductionOrderRequest`, `UpdateProductionOrderRequest`, `ProductionOrderResponse`
- `AddOrderLineRequest`, `OrderLineResponse`
- `RecordStepQuantityRequest`, `ProductionStepResponse`
- `QualityControlDecisionRequest`, `QualityControlResponse`
- `CreateDeliveryOrderRequest`, `DeliveryOrderResponse`
- `AssignDeliveryRequest`, `AssignmentResponse`
- `ReportIncidentRequest`, `ResolveIncidentRequest`, `IncidentResponse`
- `ProofOfDeliveryRequest`, `ProofOfDeliveryResponse`
- `PricingGridRequest`, `PricingGridResponse`
- `StatisticsResponse`

Avec validation Bean Validation, selon les besoins : `@NotNull`, `@NotBlank`, `@Positive`, `@Size`, `@Email`.

## 10. Gestion centralisée des exceptions

Le projet doit fournir un système de gestion des erreurs métier commun aux deux modules, par exemple :

- `ResourceNotFoundException` (commande, client, livreur, produit introuvable → `404 Not Found`)
- `BusinessException` (règle métier violée, ex. étape précédente non terminée, ou `quantiteStock` insuffisant pour un produit `EN_STOCK` → `409 Conflict` ou `422 Unprocessable Entity`)
- `InvalidOperationException` (transition de statut incohérente → `409 Conflict`)
- `ConflictException` (ex. livreur déjà affecté, capacité dépassée → `409 Conflict`)

Un `@RestControllerAdvice` centralise la transformation de ces exceptions en réponses HTTP structurées pour l'API REST. L'interface Thymeleaf doit également afficher des messages d'erreur compréhensibles à l'utilisateur (ex. bannière d'erreur sur les pages de production et de livraison).

## 11. Pagination, tri, recherche, filtres

Toutes les listes importantes (commandes textiles, commandes de livraison, livreurs, incidents, produits) doivent proposer pagination, tri, recherche et filtres, par exemple :

```
GET /api/products?page=0&size=10&sort=nom,asc&type=EN_STOCK
GET /api/production-orders?page=0&size=10&sort=dateCommande,desc&statut=EN_PRODUCTION
GET /api/delivery-orders?page=0&size=10&sort=dateCreation,desc&statut=EN_TRANSIT&zone=NORD
GET /api/deliverers?page=0&size=10&sort=noteMoyenne,desc&statut=DISPONIBLE
```



## 12. Transactions

Les opérations métier critiques doivent être exécutées dans une transaction unique, notamment :

- le passage d'une étape de production à l'étape suivante (vérification + enregistrement de quantité + changement de statut + historisation) ;
- l'expédition d'une commande textile (création des colis + génération de la commande de livraison + changement de statut de la commande textile) ;
- l'attribution automatique d'un livreur (recherche des candidats + calcul du score + création de l'affectation + changement de statut du livreur et de la commande) ;
- la commande directe d'un produit `EN_STOCK` (vérification de `estDisponibleImmediatement()` + génération des colis + décrémentation de `quantiteStock` + création de la commande de livraison).



## 13. API REST — liste complète des endpoints



### Authentification & utilisateurs

```
POST /api/auth/login
POST /api/auth/register
GET  /api/users
GET  /api/users/{id}
PUT  /api/users/{id}
PUT  /api/users/{id}/deactivate
```



### Clients

```
POST /api/clients
GET  /api/clients
GET  /api/clients/{id}
PUT  /api/clients/{id}
GET  /api/clients/{id}/production-orders
GET  /api/clients/{id}/delivery-orders
POST /api/clients/{id}/addresses
GET  /api/clients/{id}/addresses
```



### Catalogue produits

```
POST   /api/products
GET    /api/products
GET    /api/products/{id}
PUT    /api/products/{id}
DELETE /api/products/{id}
```



### Commande unifiée (catalogue → routage automatique)

```
POST /api/orders
```

Reçoit une liste `{produitId, quantite, taille?, couleur?}`. Sépare les lignes selon `Produit.type` : celles en `SUR_MESURE` alimentent une `CommandeTextile` (créée ou complétée), celles en `EN_STOCK` génèrent directement une `Commande` de livraison (circuit 7.6.1). Répond avec la liste des commandes créées de chaque type (`CreateOrderResponse`). Le client n'appelle jamais directement `/api/production-orders` ou `/api/delivery-orders` pour un premier achat.

### Commandes textiles (production)

```
POST /api/production-orders
GET  /api/production-orders
GET  /api/production-orders/{id}
PUT  /api/production-orders/{id}
GET  /api/production-orders/delayed
POST /api/production-orders/{id}/lines
GET  /api/production-orders/{id}/lines
PUT  /api/production-orders/{id}/lines/{ligneId}
```



### Workflow de production

```
POST /api/production-orders/{id}/production/start
GET  /api/production-orders/{id}/production/steps
POST /api/production-orders/{id}/production/steps/{typeEtape}/start
POST /api/production-orders/{id}/production/steps/{typeEtape}/complete
POST /api/production-orders/{id}/production/steps/{typeEtape}/block
POST /api/production-orders/{id}/production/steps/{typeEtape}/quantities
GET  /api/production-orders/{id}/production/steps/{typeEtape}/quantities
GET  /api/production-orders/{id}/production/steps/{typeEtape}/history
```



### Contrôle qualité

```
POST /api/production-orders/{id}/quality-control
PUT  /api/production-orders/{id}/quality-control/validate
PUT  /api/production-orders/{id}/quality-control/reject
GET  /api/production-orders/{id}/quality-control
```



### Pont production → livraison

```
POST /api/production-orders/{id}/ship
GET  /api/production-orders/{id}/delivery-order
PUT  /api/production-orders/{id}/delivery/confirm-reception
```



### Commandes de livraison

```
POST /api/delivery-orders
GET  /api/delivery-orders
GET  /api/delivery-orders/{id}
POST /api/delivery-orders/{id}/assign
POST /api/delivery-orders/{id}/pickup
POST /api/delivery-orders/{id}/start
POST /api/delivery-orders/{id}/deliver
POST /api/delivery-orders/{id}/cancel
GET  /api/delivery-orders/{id}/tracking
GET  /api/delivery-orders/{id}/packages
POST /api/delivery-orders/{id}/packages
```



### Livreurs, véhicules, zones

```
POST /api/deliverers
GET  /api/deliverers
GET  /api/deliverers/available
GET  /api/deliverers/{id}
PUT  /api/deliverers/{id}
PUT  /api/deliverers/{id}/status
POST /api/vehicles
GET  /api/vehicles
PUT  /api/vehicles/{id}
POST /api/zones
GET  /api/zones
PUT  /api/zones/{id}
```



### Affectations

```
POST /api/delivery-orders/{id}/assignments
PUT  /api/assignments/{id}/confirm
PUT  /api/assignments/{id}/refuse
GET  /api/deliverers/{id}/assignments
```



### Incidents

```
POST /api/delivery-orders/{id}/incidents
GET  /api/incidents
GET  /api/incidents/{id}
PUT  /api/incidents/{id}/resolve
```



### Preuve de livraison

```
POST /api/delivery-orders/{id}/proof-of-delivery
GET  /api/delivery-orders/{id}/proof-of-delivery
```



### Tarification

```
POST /api/pricing-grids
GET  /api/pricing-grids
GET  /api/pricing-grids/{id}
PUT  /api/pricing-grids/{id}
PUT  /api/pricing-grids/{id}/activate
```



### Statistiques

```
GET /api/statistics/production
GET /api/statistics/deliveries
GET /api/statistics/revenue
GET /api/statistics/deliverers/{id}
```



## 14. Interface web Thymeleaf

L'interface MVC doit exploiter le même backend métier que l'API REST (`Navigateur → @Controller → @Service → @Repository`) et proposer :

- tableau de bord global (indicateurs production + livraison) ;
- catalogue produits (client) : consultation unifiée (textile + normal), commande en un clic avec routage automatique selon `Produit.type` ;
- commandes textiles (liste, création, détail, lignes de commande) ;
- workflow de production (vue visuelle des étapes, blocage/déblocage, saisie des quantités) ;
- commandes en retard (production) ;
- contrôle qualité ;
- expédition (déclenchement du pont vers la livraison) ;
- commandes de livraison (liste, détail, affectation, suivi) ;
- livreurs (gestion, disponibilité, véhicules, zones) ;
- affectation automatique (proposition de score, confirmation/refus) ;
- suivi des livraisons (tracking) ;
- incidents ;
- preuves de livraison ;
- tarification (grilles configurables par zone) ;
- statistiques (production, livraison, chiffre d'affaires) ;
- historique global (commandes, étapes, statuts) ;
- gestion des utilisateurs et des rôles (réservée à l'administrateur).

