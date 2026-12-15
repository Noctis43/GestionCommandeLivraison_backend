package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.AddOrderLineRequest;
import com.TPE.GestionCommandeLivraison.dto.request.OrderLineItemRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateOrderLineRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateProductionOrderRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderStatusResponse;
import com.TPE.GestionCommandeLivraison.dto.response.OrderLineResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.entity.Client;
import com.TPE.GestionCommandeLivraison.entity.CommandeTextile;
import com.TPE.GestionCommandeLivraison.entity.LigneCommande;
import com.TPE.GestionCommandeLivraison.entity.Produit;
import com.TPE.GestionCommandeLivraison.enumeration.Priorite;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import com.TPE.GestionCommandeLivraison.exception.InvalidOperationException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.ProductionOrderMapper;
import com.TPE.GestionCommandeLivraison.repository.ClientRepository;
import com.TPE.GestionCommandeLivraison.repository.CommandeTextileRepository;
import com.TPE.GestionCommandeLivraison.repository.LigneCommandeRepository;
import com.TPE.GestionCommandeLivraison.repository.ProductRepository;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.ProductionOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductionOrderServiceImpl implements ProductionOrderService {

    private final CommandeTextileRepository commandeTextileRepository;
    private final ClientRepository clientRepository;
    private final ProductRepository productRepository;
    private final LigneCommandeRepository ligneCommandeRepository;
    private final ProductionOrderMapper productionOrderMapper;
    private final CurrentUserProvider currentUserProvider;

    @Override
    public ProductionOrderResponse createOrder(Long clientId, List<OrderLineItemRequest> lignesSurMesure) {
        currentUserProvider.checkClientOwnership(clientId);

        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouvé avec l'id : " + clientId));

        CommandeTextile commande = buildCommandeTextile(client, lignesSurMesure, Priorite.NORMALE);
        CommandeTextile saved = commandeTextileRepository.save(commande);
        return productionOrderMapper.toResponse(saved);
    }

    @Override
    public ProductionOrderResponse createOrderForClient(Long clientId, List<OrderLineItemRequest> lignes, Priorite priorite) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client non trouvé avec l'id : " + clientId));

        CommandeTextile commande = buildCommandeTextile(client, lignes, priorite);
        CommandeTextile saved = commandeTextileRepository.save(commande);
        return productionOrderMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductionOrderResponse> findByClient(Long clientId, Pageable pageable) {
        currentUserProvider.checkClientOwnership(clientId);
        return commandeTextileRepository.findByClientId(clientId, pageable)
                .map(productionOrderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductionOrderResponse> findCreatedByCommercial(Long commercialId, Pageable pageable) {
        return commandeTextileRepository.findAll(pageable)
                .map(productionOrderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductionOrderResponse findById(Long id) {
        CommandeTextile commande = commandeTextileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + id));

        return productionOrderMapper.toResponse(commande);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductionOrderResponse> findAll(Pageable pageable, StatutCommandeTextile statut, String search) {
        return commandeTextileRepository.findAllFiltered(statut, search, pageable)
                .map(productionOrderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductionOrderResponse> findPendingShipments(Pageable pageable) {
        return commandeTextileRepository.findPendingShipments(pageable)
                .map(productionOrderMapper::toResponse);
    }

    @Override
    public ProductionOrderResponse update(Long id, UpdateProductionOrderRequest request) {
        CommandeTextile commande = commandeTextileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + id));

        if (commande.getStatut() == StatutCommandeTextile.LIVREE) {
            throw new InvalidOperationException("Impossible de modifier une commande au statut LIVREE.");
        }

        if (request.getDateLivraisonPrevue() != null) {
            commande.setDateLivraisonPrevue(request.getDateLivraisonPrevue());
        }
        if (request.getPriorite() != null) {
            commande.setPriorite(request.getPriorite());
        }

        CommandeTextile saved = commandeTextileRepository.save(commande);
        return productionOrderMapper.toResponse(saved);
    }

    @Override
    public OrderLineResponse addLine(Long orderId, AddOrderLineRequest request) {
        CommandeTextile commande = commandeTextileRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + orderId));

        if (commande.getStatut() == StatutCommandeTextile.LIVREE) {
            throw new InvalidOperationException("Impossible d'ajouter une ligne à une commande au statut LIVREE.");
        }

        Produit produit = productRepository.findById(request.getProduitId())
                .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé avec l'id : " + request.getProduitId()));

        LigneCommande lc = LigneCommande.builder()
                .quantiteCommandee(request.getQuantiteCommandee())
                .taille(request.getTaille())
                .couleur(request.getCouleur())
                .prixUnitaire(request.getPrixUnitaire())
                .quantiteProduite(0)
                .commandeTextile(commande)
                .produit(produit)
                .build();

        commande.getLignesCommande().add(lc);
        recalculerMontantTotal(commande);

        CommandeTextile savedCommande = commandeTextileRepository.save(commande);
        LigneCommande savedLc = savedCommande.getLignesCommande().get(savedCommande.getLignesCommande().size() - 1);

        return productionOrderMapper.toLineResponse(savedLc);
    }

    @Override
    public OrderLineResponse updateLine(Long orderId, Long ligneId, UpdateOrderLineRequest request) {
        CommandeTextile commande = commandeTextileRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + orderId));

        if (commande.getStatut() == StatutCommandeTextile.LIVREE) {
            throw new InvalidOperationException("Impossible de modifier une ligne de commande au statut LIVREE.");
        }

        LigneCommande ligne = ligneCommandeRepository.findById(ligneId)
                .orElseThrow(() -> new ResourceNotFoundException("Ligne de commande non trouvée avec l'id : " + ligneId));

        if (!ligne.getCommandeTextile().getId().equals(orderId)) {
            throw new InvalidOperationException("La ligne n'appartient pas à la commande spécifiée.");
        }

        ligne.setQuantiteCommandee(request.getQuantiteCommandee());
        ligne.setTaille(request.getTaille());
        ligne.setCouleur(request.getCouleur());
        ligne.setPrixUnitaire(request.getPrixUnitaire());

        recalculerMontantTotal(commande);
        commandeTextileRepository.save(commande);

        return productionOrderMapper.toLineResponse(ligne);
    }

    @Override
    public void delete(Long id) {
        CommandeTextile commande = commandeTextileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + id));

        if (commande.getStatut() != StatutCommandeTextile.CREEE) {
            throw new InvalidOperationException("Seule une commande au statut CREEE peut être supprimée (statut actuel : " + commande.getStatut() + ").");
        }

        commandeTextileRepository.delete(commande);
    }

    @Override
    public void deleteLine(Long orderId, Long ligneId) {
        CommandeTextile commande = commandeTextileRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + orderId));

        if (commande.getStatut() != StatutCommandeTextile.CREEE) {
            throw new InvalidOperationException("Une ligne ne peut être supprimée que tant que la commande est au statut CREEE (statut actuel : " + commande.getStatut() + ").");
        }

        if (commande.getLignesCommande().size() <= 1) {
            throw new InvalidOperationException("Une commande doit conserver au moins une ligne. Supprimez la commande à la place.");
        }

        boolean removed = commande.getLignesCommande().removeIf(ligne -> ligneId.equals(ligne.getId()));
        if (!removed) {
            throw new ResourceNotFoundException("Ligne de commande non trouvée dans la commande " + orderId + " : " + ligneId);
        }

        recalculerMontantTotal(commande);
        commandeTextileRepository.save(commande);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductionOrderResponse> findDelayed(Pageable pageable) {
        List<StatutCommandeTextile> statutsTerminaux = List.of(StatutCommandeTextile.LIVREE, StatutCommandeTextile.ANNULEE);
        return commandeTextileRepository.findDelayed(LocalDate.now(), statutsTerminaux, pageable)
                .map(productionOrderMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductionOrderResponse> findAtRiskOrders(Pageable pageable) {
        Page<CommandeTextile> allOrders = commandeTextileRepository.findAll(pageable);
        List<ProductionOrderResponse> atRisk = allOrders.getContent().stream()
                .map(productionOrderMapper::toResponse)
                .filter(ProductionOrderResponse::isARisque)
                .toList();

        return new PageImpl<>(atRisk, pageable, atRisk.size());
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryOrderStatusResponse getDeliveryStatus(Long commandeTextileId) {
        CommandeTextile commande = commandeTextileRepository.findById(commandeTextileId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + commandeTextileId));

        if (commande.getLivraisonTextile() == null) {
            return DeliveryOrderStatusResponse.builder()
                    .statut("NON_EXPEDIEE")
                    .dateExpedition(null)
                    .build();
        }

        String statut = commande.getLivraisonTextile().getStatut() != null
                ? commande.getLivraisonTextile().getStatut().name()
                : "EXPEDIEE";

        return DeliveryOrderStatusResponse.builder()
                .statut(statut)
                .dateExpedition(commande.getLivraisonTextile().getDateLivraisonEffective())
                .build();
    }

    private void recalculerMontantTotal(CommandeTextile commande) {
        BigDecimal total = BigDecimal.ZERO;
        if (commande.getLignesCommande() != null) {
            for (LigneCommande lc : commande.getLignesCommande()) {
                if (lc.getPrixUnitaire() != null) {
                    BigDecimal linePrice = lc.getPrixUnitaire().multiply(BigDecimal.valueOf(lc.getQuantiteCommandee()));
                    total = total.add(linePrice);
                }
            }
        }
        commande.setMontantTotal(total);
    }

    private CommandeTextile buildCommandeTextile(Client client, List<OrderLineItemRequest> itemRequests, Priorite priorite) {
        String numero = "CT-" + System.currentTimeMillis();
        BigDecimal montantTotal = BigDecimal.ZERO;
        List<LigneCommande> lignes = new ArrayList<>();

        CommandeTextile commande = CommandeTextile.builder()
                .numero(numero)
                .dateCommande(LocalDate.now())
                .dateLivraisonPrevue(LocalDate.now().plusDays(14))
                .priorite(priorite != null ? priorite : Priorite.NORMALE)
                .statut(StatutCommandeTextile.CREEE)
                .montantTotal(BigDecimal.ZERO)
                .client(client)
                .build();

        for (OrderLineItemRequest item : itemRequests) {
            Produit produit = productRepository.findById(item.getProduitId())
                    .orElseThrow(() -> new ResourceNotFoundException("Produit non trouvé avec l'id : " + item.getProduitId()));

            BigDecimal linePrice = produit.getPrixUnitaireBase().multiply(BigDecimal.valueOf(item.getQuantite()));
            montantTotal = montantTotal.add(linePrice);

            LigneCommande lc = LigneCommande.builder()
                    .quantiteCommandee(item.getQuantite())
                    .taille(item.getTaille())
                    .couleur(item.getCouleur())
                    .prixUnitaire(produit.getPrixUnitaireBase())
                    .quantiteProduite(0)
                    .commandeTextile(commande)
                    .produit(produit)
                    .build();

            lignes.add(lc);
        }

        commande.setMontantTotal(montantTotal);
        commande.getLignesCommande().addAll(lignes);

        return commande;
    }
}
