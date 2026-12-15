package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.AddPackageRequest;
import com.TPE.GestionCommandeLivraison.dto.request.ColisRequest;
import com.TPE.GestionCommandeLivraison.dto.request.OrderLineItemRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.HistoriqueStatutResponse;
import com.TPE.GestionCommandeLivraison.dto.response.PackageResponse;
import com.TPE.GestionCommandeLivraison.dto.response.TrackingResponse;
import com.TPE.GestionCommandeLivraison.entity.*;
import com.TPE.GestionCommandeLivraison.enumeration.PrioriteCommande;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import com.TPE.GestionCommandeLivraison.exception.BusinessException;
import com.TPE.GestionCommandeLivraison.exception.InvalidOperationException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.DeliveryOrderMapper;
import com.TPE.GestionCommandeLivraison.mapper.PackageMapper;
import com.TPE.GestionCommandeLivraison.repository.*;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import com.TPE.GestionCommandeLivraison.service.ServiceTarification;
import com.TPE.GestionCommandeLivraison.service.ShippingBridgeService;
import com.TPE.GestionCommandeLivraison.service.SuiviStatutCommandeService;
import com.TPE.GestionCommandeLivraison.util.CalculateurDistanceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class DeliveryOrderServiceImpl implements DeliveryOrderService {

    private final CommandeRepository commandeRepository;
    private final ClientRepository clientRepository;
    private final AdresseRepository adresseRepository;
    private final ProductRepository productRepository;
    private final LivreurRepository livreurRepository;
    private final ZoneRepository zoneRepository;
    private final ColisRepository colisRepository;
    private final DeliveryOrderMapper deliveryOrderMapper;
    private final PackageMapper packageMapper;
    private final CurrentUserProvider currentUserProvider;
    private final ServiceTarification serviceTarification;
    private final SuiviStatutCommandeService suiviStatutCommandeService;
    private final CalculateurDistanceUtil calculateurDistanceUtil;
    private final ObjectProvider<ShippingBridgeService> shippingBridgeServiceProvider;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Value("${entreprise.entrepot.rue:10 Rue de l'Entrepôt}")
    private String entrepotRue;

    @Value("${entreprise.entrepot.ville:Paris}")
    private String entrepotVille;

    @Value("${entreprise.entrepot.codePostal:75001}")
    private String entrepotCodePostal;

    @Value("${entreprise.entrepot.pays:France}")
    private String entrepotPays;

    @Value("${entreprise.entrepot.latitude:48.8566}")
    private double entrepotLatitude;

    @Value("${entreprise.entrepot.longitude:2.3522}")
    private double entrepotLongitude;

    @Override
    public DeliveryOrderResponse createDirectOrder(Long clientId, List<OrderLineItemRequest> lignesEnStock, Long adresseLivraisonId) {
        return createDirectOrderWithPriority(clientId, lignesEnStock, adresseLivraisonId, PrioriteCommande.NORMALE);
    }

    public DeliveryOrderResponse createDirectOrderWithPriority(Long clientId, List<OrderLineItemRequest> lignesEnStock, Long adresseLivraisonId, PrioriteCommande priorite) {
        currentUserProvider.checkClientOwnership(clientId);

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouvé avec l'id : " + clientId));

        Adresse adresseLivraison = adresseRepository.findById(adresseLivraisonId)
                .orElseThrow(() -> new ResourceNotFoundException("Adresse de livraison non trouvée avec l'id : " + adresseLivraisonId));

        if (adresseLivraison.getClient() != null && !adresseLivraison.getClient().getId().equals(clientId)) {
            throw new BusinessException("L'adresse de livraison sélectionnée n'appartient pas à ce client.");
        }

        for (OrderLineItemRequest item : lignesEnStock) {
            Produit p = productRepository.findById(item.getProduitId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé avec l'id : " + item.getProduitId()));

            if (!p.estDisponibleImmediatement() || p.getQuantiteStock() < item.getQuantite()) {
                throw new BusinessException("Le produit " + p.getNom() + " n'est pas disponible immédiatement en quantité suffisante (Stock disponible : " + p.getQuantiteStock() + ").");
            }
        }

        Adresse adresseEnlevement = obtenirOuCreerAdresseEntrepot();
        Zone zone = zoneRepository.findFirstByCodesPostauxContaining(adresseLivraison.getCodePostal()).orElse(null);

        PrioriteCommande prio = priorite != null ? priorite : PrioriteCommande.NORMALE;
        LocalDateTime dateCreation = LocalDateTime.now();
        LocalDateTime datePrevue = calculerDatePrevue(prio, dateCreation);
        double distanceKm = calculateurDistanceUtil.calculerDistanceEnKilometres(adresseEnlevement, adresseLivraison);

        String numero = "CMD-" + System.currentTimeMillis();
        String codeConfirmation = genererCodeConfirmation();
        String refSignature = genererReferenceSignature();
        double poidsTotal = 0.0;
        double volumeTotal = 0.0;
        double prixProduits = 0.0;

        Commande commande = Commande.builder()
                .numero(numero)
                .dateCreation(dateCreation)
                .datePrevue(datePrevue)
                .poidsTotal(0.0)
                .volumeTotal(0.0)
                .priorite(prio)
                .distanceKm(distanceKm)
                .prix(0.0)
                .prixTransport(0.0)
                .prixProduits(0.0)
                .codeConfirmationLivraison(codeConfirmation)
                .referenceSignature(refSignature)
                .statut(StatutCommande.CREEE)
                .client(client)
                .adresseEnlevement(adresseEnlevement)
                .adresseLivraison(adresseLivraison)
                .zone(zone)
                .build();

        List<Colis> colisList = new ArrayList<>();

        for (OrderLineItemRequest item : lignesEnStock) {
            Produit p = productRepository.findById(item.getProduitId()).get();

            p.setQuantiteStock(p.getQuantiteStock() - item.getQuantite());
            productRepository.save(p);

            double poidsUnitaire = p.getPoidsUnitaireKg() != null ? p.getPoidsUnitaireKg() : 0.5;
            double volumeUnitaire = p.getVolumeUnitaireM3() != null ? p.getVolumeUnitaireM3() : 0.01;

            double poidsColis = poidsUnitaire * item.getQuantite();
            double volumeColis = volumeUnitaire * item.getQuantite();
            double prixColis = p.getPrixUnitaireBase().doubleValue() * item.getQuantite();

            poidsTotal += poidsColis;
            volumeTotal += volumeColis;
            prixProduits += prixColis;

            Colis colis = Colis.builder()
                    .reference("COL-" + p.getCode() + "-" + System.currentTimeMillis())
                    .description("Colis de " + item.getQuantite() + "x " + p.getNom())
                    .poids(poidsColis)
                    .volume(volumeColis)
                    .fragile(false)
                    .commande(commande)
                    .produit(p)
                    .build();

            colisList.add(colis);
        }

        commande.setPoidsTotal(poidsTotal);
        commande.setVolumeTotal(volumeTotal);
        commande.getColis().addAll(colisList);

        double prixTransport = serviceTarification.calculerPrixTransport(commande);
        commande.setPrixTransport(prixTransport);
        commande.setPrixProduits(prixProduits);
        commande.setPrix(Math.round((prixTransport + prixProduits) * 100.0) / 100.0);

        HistoriqueStatut initialHist = HistoriqueStatut.builder()
                .statutPrecedent(null)
                .nouveauStatut(StatutCommande.CREEE)
                .dateChangement(LocalDateTime.now())
                .acteur(client.getPrenom() + " " + client.getNom())
                .commentaire("Création directe. Code confirmation: " + codeConfirmation + ", Ref Signature: " + refSignature)
                .commande(commande)
                .build();

        commande.getHistoriqueStatuts().add(initialHist);

        Commande saved = commandeRepository.save(commande);
        return deliveryOrderMapper.toResponse(saved);
    }

    @Override
    public DeliveryOrderResponse createFromProductionOrder(Long clientId, Long adresseId, List<ColisRequest> colisRequests) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouvé avec l'id : " + clientId));

        Adresse adresseLivraison = null;
        if (adresseId != null) {
            adresseLivraison = adresseRepository.findById(adresseId).orElse(null);
        }
        if (adresseLivraison == null && client.getAdresses() != null && !client.getAdresses().isEmpty()) {
            adresseLivraison = client.getAdresses().getFirst();
        }
        if (adresseLivraison == null) {
            throw new BusinessException("Impossible d'expédier : aucune adresse de livraison valide associée au client " + client.getNom());
        }

        Adresse adresseEnlevement = obtenirOuCreerAdresseEntrepot();
        Zone zone = zoneRepository.findFirstByCodesPostauxContaining(adresseLivraison.getCodePostal()).orElse(null);

        PrioriteCommande prio = PrioriteCommande.NORMALE;
        LocalDateTime dateCreation = LocalDateTime.now();
        LocalDateTime datePrevue = calculerDatePrevue(prio, dateCreation);
        double distanceKm = calculateurDistanceUtil.calculerDistanceEnKilometres(adresseEnlevement, adresseLivraison);

        String numero = "CMD-LIV-" + System.currentTimeMillis();
        String codeConfirmation = genererCodeConfirmation();
        String refSignature = genererReferenceSignature();

        Commande commande = Commande.builder()
                .numero(numero)
                .dateCreation(dateCreation)
                .datePrevue(datePrevue)
                .poidsTotal(0.0)
                .volumeTotal(0.0)
                .priorite(prio)
                .distanceKm(distanceKm)
                .prix(0.0)
                .prixTransport(0.0)
                .prixProduits(0.0)
                .codeConfirmationLivraison(codeConfirmation)
                .referenceSignature(refSignature)
                .statut(StatutCommande.CREEE)
                .client(client)
                .adresseEnlevement(adresseEnlevement)
                .adresseLivraison(adresseLivraison)
                .zone(zone)
                .build();

        double poidsTotal = 0.0;
        double volumeTotal = 0.0;
        List<Colis> colisList = new ArrayList<>();

        if (colisRequests != null) {
            for (ColisRequest cReq : colisRequests) {
                poidsTotal += cReq.getPoids();
                volumeTotal += cReq.getVolume();

                Colis colis = Colis.builder()
                        .reference(cReq.getReference() != null ? cReq.getReference() : "COL-" + System.currentTimeMillis())
                        .description(cReq.getDescription())
                        .poids(cReq.getPoids())
                        .volume(cReq.getVolume())
                        .fragile(cReq.isFragile())
                        .commande(commande)
                        .build();

                colisList.add(colis);
            }
        }

        commande.setPoidsTotal(poidsTotal);
        commande.setVolumeTotal(volumeTotal);
        commande.getColis().addAll(colisList);

        double prixTransport = serviceTarification.calculerPrixTransport(commande);
        commande.setPrixTransport(prixTransport);
        commande.setPrixProduits(0.0);
        commande.setPrix(prixTransport);

        HistoriqueStatut initialHist = HistoriqueStatut.builder()
                .statutPrecedent(null)
                .nouveauStatut(StatutCommande.CREEE)
                .dateChangement(LocalDateTime.now())
                .acteur("Module Expédition")
                .commentaire("Création suite à l'expédition. Code confirmation: " + codeConfirmation + ", Ref Signature: " + refSignature)
                .commande(commande)
                .build();

        commande.getHistoriqueStatuts().add(initialHist);

        Commande saved = commandeRepository.save(commande);
        return deliveryOrderMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DeliveryOrderResponse> findByClient(Long clientId, Pageable pageable) {
        currentUserProvider.checkClientOwnership(clientId);
        return commandeRepository.findByClientId(clientId, pageable)
                .map(deliveryOrderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DeliveryOrderResponse> findAll(Pageable pageable, StatutCommande statut, Long zoneId) {
        if (statut != null && zoneId != null) {
            return commandeRepository.findByStatutAndZoneId(statut, zoneId, pageable).map(deliveryOrderMapper::toResponse);
        } else if (statut != null) {
            return commandeRepository.findByStatut(statut, pageable).map(deliveryOrderMapper::toResponse);
        } else if (zoneId != null) {
            return commandeRepository.findByZoneId(zoneId, pageable).map(deliveryOrderMapper::toResponse);
        }
        return commandeRepository.findAll(pageable).map(deliveryOrderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryOrderResponse findById(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande de livraison non trouvée avec l'id : " + id));
        return deliveryOrderMapper.toResponse(commande);
    }

    @Override
    public void cancel(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + id));

        if (commande.getColis() != null) {
            for (Colis c : commande.getColis()) {
                if (c.getProduit() != null) {
                    Produit p = c.getProduit();
                    double pUnitaire = p.getPoidsUnitaireKg() != null && p.getPoidsUnitaireKg() > 0 ? p.getPoidsUnitaireKg() : 0.5;
                    int qteRestituee = (int) Math.round(c.getPoids() / pUnitaire);
                    if (qteRestituee > 0) {
                        p.setQuantiteStock(p.getQuantiteStock() + qteRestituee);
                        productRepository.save(p);
                        log.info("Restitution de stock pour le produit {} : +{}", p.getNom(), qteRestituee);
                    }
                }
            }
        }

        String acteur = currentUserProvider.getCurrentUserEmail();
        suiviStatutCommandeService.changerStatut(
                commande,
                StatutCommande.ANNULEE,
                acteur,
                "Annulation de la commande par le Responsable Livraison"
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PackageResponse> getPackages(Long id) {
        List<Colis> colisList = colisRepository.findByCommandeId(id);
        return colisList.stream().map(packageMapper::toResponse).toList();
    }

    @Override
    public PackageResponse addPackage(Long id, AddPackageRequest request) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + id));

        if (commande.getStatut().estFinal()) {
            throw new InvalidOperationException("Impossible d'ajouter un colis à une commande " + commande.getStatut());
        }

        Colis colis = Colis.builder()
                .reference(request.getReference())
                .description(request.getDescription())
                .poids(request.getPoids())
                .volume(request.getVolume())
                .fragile(request.isFragile())
                .commande(commande)
                .build();

        Colis savedColis = colisRepository.save(colis);
        commande.getColis().add(savedColis);
        commande.setPoidsTotal(commande.getPoidsTotal() + request.getPoids());
        commande.setVolumeTotal(commande.getVolumeTotal() + request.getVolume());

        double prixTransport = serviceTarification.calculerPrixTransport(commande);
        commande.setPrixTransport(prixTransport);
        commande.setPrix(Math.round((prixTransport + commande.getPrixProduits()) * 100.0) / 100.0);

        commandeRepository.save(commande);
        return packageMapper.toResponse(savedColis);
    }

    @Override
    @Transactional(readOnly = true)
    public TrackingResponse getTracking(Long id) {
        Commande commande = commandeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + id));

        List<HistoriqueStatutResponse> histList = (commande.getHistoriqueStatuts() != null)
                ? commande.getHistoriqueStatuts().stream()
                .map(hs -> HistoriqueStatutResponse.builder()
                        .statutPrecedent(hs.getStatutPrecedent())
                        .nouveauStatut(hs.getNouveauStatut())
                        .dateChangement(hs.getDateChangement())
                        .acteur(hs.getActeur())
                        .commentaire(hs.getCommentaire())
                        .build())
                .toList()
                : List.of();

        return TrackingResponse.builder()
                .commandeId(commande.getId())
                .numeroCommande(commande.getNumero())
                .statutActuel(commande.getStatut())
                .historique(histList)
                .build();
    }

    @Override
    public void pickup(Long deliveryOrderId, Long delivererId) {
        currentUserProvider.checkDelivererOwnership(delivererId);

        Commande commande = commandeRepository.findById(deliveryOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + deliveryOrderId));

        Livreur livreur = livreurRepository.findById(delivererId)
                .orElseThrow(() -> new ResourceNotFoundException("Livreur non trouvé : " + delivererId));

        suiviStatutCommandeService.changerStatut(
                commande,
                StatutCommande.PRISE_EN_CHARGE,
                livreur.getPrenom() + " " + livreur.getNom(),
                "Prise en charge de la commande par le livreur"
        );
    }

    @Override
    public void start(Long deliveryOrderId, Long delivererId) {
        currentUserProvider.checkDelivererOwnership(delivererId);

        Commande commande = commandeRepository.findById(deliveryOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + deliveryOrderId));

        Livreur livreur = livreurRepository.findById(delivererId)
                .orElseThrow(() -> new ResourceNotFoundException("Livreur non trouvé : " + delivererId));

        suiviStatutCommandeService.changerStatut(
                commande,
                StatutCommande.EN_TRANSIT,
                livreur.getPrenom() + " " + livreur.getNom(),
                "Départ en livraison (Transit)"
        );
    }

    @Override
    public void deliver(Long deliveryOrderId, Long delivererId) {
        currentUserProvider.checkDelivererOwnership(delivererId);

        Commande commande = commandeRepository.findById(deliveryOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + deliveryOrderId));

        PreuveLivraison preuve = commande.getPreuveLivraison();
        if (preuve == null || !preuve.estComplete()) {
            throw new BusinessException("Impossible de marquer la commande comme LIVREE sans une preuve de livraison complète.");
        }

        Livreur livreur = livreurRepository.findById(delivererId)
                .orElseThrow(() -> new ResourceNotFoundException("Livreur non trouvé : " + delivererId));

        livreur.setNombreLivraisonsEffectuees(livreur.getNombreLivraisonsEffectuees() + 1);
        livreur.setCapaciteRestante(Math.min(livreur.getCapaciteMaximale(), livreur.getCapaciteRestante() + commande.getPoidsTotal()));
        livreurRepository.save(livreur);

        suiviStatutCommandeService.changerStatut(
                commande,
                StatutCommande.LIVREE,
                livreur.getPrenom() + " " + livreur.getNom(),
                "Commande livrée avec succès au destinataire"
        );

        if (commande.getLivraisonTextileSource() != null && commande.getLivraisonTextileSource().getCommandeTextile() != null) {
            ShippingBridgeService bridge = shippingBridgeServiceProvider.getIfAvailable();
            if (bridge != null) {
                bridge.confirmerReception(commande.getLivraisonTextileSource().getCommandeTextile().getId());
            }
        }
    }

    private String genererCodeConfirmation() {
        return String.format("%06d", RANDOM.nextInt(1000000));
    }

    private String genererReferenceSignature() {
        return "SIG-" + String.format("%05d", RANDOM.nextInt(100000));
    }

    private Adresse obtenirOuCreerAdresseEntrepot() {
        return adresseRepository.findAll().stream()
                .filter(a -> entrepotCodePostal.equals(a.getCodePostal()) && entrepotRue.equals(a.getRue()))
                .findFirst()
                .orElseGet(() -> {
                    Adresse a = Adresse.builder()
                            .rue(entrepotRue)
                            .ville(entrepotVille)
                            .codePostal(entrepotCodePostal)
                            .pays(entrepotPays)
                            .latitude(entrepotLatitude)
                            .longitude(entrepotLongitude)
                            .client(null)
                            .build();
                    return adresseRepository.save(a);
                });
    }

    private LocalDateTime calculerDatePrevue(PrioriteCommande priorite, LocalDateTime dateReference) {
        if (priorite == null) {
            return dateReference.plusDays(3);
        }
        return switch (priorite) {
            case URGENTE -> dateReference.plusHours(4);
            case HAUTE -> dateReference.plusDays(1);
            case NORMALE -> dateReference.plusDays(3);
            case BASSE -> dateReference.plusDays(5);
        };
    }
}
