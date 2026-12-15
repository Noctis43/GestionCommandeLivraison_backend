package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.ColisRequest;
import com.TPE.GestionCommandeLivraison.dto.request.ShipRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.entity.Commande;
import com.TPE.GestionCommandeLivraison.entity.CommandeTextile;
import com.TPE.GestionCommandeLivraison.entity.LigneCommande;
import com.TPE.GestionCommandeLivraison.entity.LivraisonTextile;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import com.TPE.GestionCommandeLivraison.enumeration.StatutEtape;
import com.TPE.GestionCommandeLivraison.exception.InvalidOperationException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.DeliveryOrderMapper;
import com.TPE.GestionCommandeLivraison.repository.CommandeRepository;
import com.TPE.GestionCommandeLivraison.repository.CommandeTextileRepository;
import com.TPE.GestionCommandeLivraison.repository.LivraisonTextileRepository;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import com.TPE.GestionCommandeLivraison.service.ShippingBridgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ShippingBridgeServiceImpl implements ShippingBridgeService {

    private final CommandeTextileRepository commandeTextileRepository;
    private final LivraisonTextileRepository livraisonTextileRepository;
    private final CommandeRepository commandeRepository;
    private final DeliveryOrderService deliveryOrderService;
    private final DeliveryOrderMapper deliveryOrderMapper;

    @Override
    public DeliveryOrderResponse expedier(Long commandeTextileId, ShipRequest request) {
        CommandeTextile commandeTextile = commandeTextileRepository.findById(commandeTextileId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + commandeTextileId));

        if (commandeTextile.getStatut() != StatutCommandeTextile.PRETE_LIVRAISON) {
            throw new InvalidOperationException("La commande textile doit être au statut PRETE_LIVRAISON pour être expédiée. Statut actuel : " + commandeTextile.getStatut());
        }

        if (commandeTextile.getLivraisonTextile() != null && commandeTextile.getLivraisonTextile().getCommandeLivraisonGeneree() != null) {
            throw new InvalidOperationException("Cette commande textile a déjà été expédiée et une commande de livraison a déjà été générée.");
        }

        LivraisonTextile livraisonTextile = livraisonTextileRepository.findByCommandeTextileId(commandeTextileId)
                .orElseGet(() -> LivraisonTextile.builder()
                        .commandeTextile(commandeTextile)
                        .build());

        livraisonTextile.setAdresseLivraison(request.getAdresseLivraison());
        livraisonTextile.setTransporteur(request.getTransporteur());
        livraisonTextile.setModeLivraison(request.getModeLivraison());
        livraisonTextile.setStatut(StatutEtape.EN_COURS);
        livraisonTextile.setDateDebut(LocalDate.now());

        List<ColisRequest> colisRequests = new ArrayList<>();
        if (commandeTextile.getLignesCommande() != null && !commandeTextile.getLignesCommande().isEmpty()) {
            for (LigneCommande ligne : commandeTextile.getLignesCommande()) {
                double poids = 0.5 * ligne.getQuantiteCommandee();
                double volume = 0.01 * ligne.getQuantiteCommandee();
                String nomProduit = (ligne.getProduit() != null) ? ligne.getProduit().getNom() : "Article Textile";

                ColisRequest cReq = ColisRequest.builder()
                        .reference("COL-" + ligne.getId() + "-" + System.currentTimeMillis())
                        .description("Colis contenant " + ligne.getQuantiteCommandee() + "x " + nomProduit)
                        .poids(poids)
                        .volume(volume)
                        .fragile(false)
                        .ligneCommandeId(ligne.getId())
                        .build();

                colisRequests.add(cReq);
            }
        } else {
            colisRequests.add(ColisRequest.builder()
                    .reference("COL-TXT-" + System.currentTimeMillis())
                    .description("Colis textile unique")
                    .poids(1.0)
                    .volume(0.02)
                    .fragile(false)
                    .build());
        }

        DeliveryOrderResponse response = deliveryOrderService.createFromProductionOrder(
                commandeTextile.getClient().getId(),
                null,
                colisRequests
        );

        Commande commandeGeneree = commandeRepository.findById(response.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Commande de livraison générée non trouvée : " + response.getId()));

        livraisonTextile.setCommandeLivraisonGeneree(commandeGeneree);
        LivraisonTextile savedLiv = livraisonTextileRepository.save(livraisonTextile);

        commandeTextile.setLivraisonTextile(savedLiv);
        commandeTextileRepository.save(commandeTextile);

        return deliveryOrderMapper.toResponse(commandeGeneree);
    }

    @Override
    @Transactional(readOnly = true)
    public DeliveryOrderResponse getDeliveryOrderForProductionOrder(Long commandeTextileId) {
        LivraisonTextile livraisonTextile = livraisonTextileRepository.findByCommandeTextileId(commandeTextileId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucune expédition enregistrée pour la commande textile : " + commandeTextileId));

        if (livraisonTextile.getCommandeLivraisonGeneree() == null) {
            throw new ResourceNotFoundException("Aucune commande de livraison générée pour la commande textile : " + commandeTextileId);
        }

        return deliveryOrderMapper.toResponse(livraisonTextile.getCommandeLivraisonGeneree());
    }

    @Override
    public void confirmerReception(Long commandeTextileId) {
        CommandeTextile commandeTextile = commandeTextileRepository.findById(commandeTextileId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + commandeTextileId));

        LivraisonTextile livraisonTextile = livraisonTextileRepository.findByCommandeTextileId(commandeTextileId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucune livraison trouvée pour la commande textile : " + commandeTextileId));

        Commande cmd = livraisonTextile.getCommandeLivraisonGeneree();
        if (cmd == null) {
            throw new InvalidOperationException("Aucune commande de livraison générée associée à cette expédition.");
        }

        if (cmd.getStatut() != StatutCommande.LIVREE) {
            throw new InvalidOperationException("La commande de livraison doit être au statut LIVREE pour confirmer la réception textile. Statut actuel : " + cmd.getStatut());
        }

        if (cmd.getPreuveLivraison() == null || !cmd.getPreuveLivraison().estComplete()) {
            throw new InvalidOperationException("La preuve de livraison doit être complète avant de confirmer la réception textile.");
        }

        commandeTextile.setStatut(StatutCommandeTextile.LIVREE);
        commandeTextile.setDateLivraisonReelle(LocalDate.now());

        livraisonTextile.setStatut(StatutEtape.TERMINEE);
        livraisonTextile.setDateFinReelle(LocalDate.now());
        livraisonTextile.setDateLivraisonEffective(LocalDateTime.now());

        livraisonTextileRepository.save(livraisonTextile);
        commandeTextileRepository.save(commandeTextile);
    }
}
