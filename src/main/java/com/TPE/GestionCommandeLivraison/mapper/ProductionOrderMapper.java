package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.HistoriqueEtapeResponse;
import com.TPE.GestionCommandeLivraison.dto.response.OrderLineResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionStepResponse;
import com.TPE.GestionCommandeLivraison.dto.response.QuantiteEtapeResponse;
import com.TPE.GestionCommandeLivraison.entity.CommandeTextile;
import com.TPE.GestionCommandeLivraison.entity.EtapeProduction;
import com.TPE.GestionCommandeLivraison.entity.HistoriqueEtape;
import com.TPE.GestionCommandeLivraison.entity.LigneCommande;
import com.TPE.GestionCommandeLivraison.entity.Produit;
import com.TPE.GestionCommandeLivraison.entity.QuantiteEtape;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class ProductionOrderMapper {

    public ProductionOrderResponse toResponse(CommandeTextile entity) {
        if (entity == null) {
            return null;
        }

        List<OrderLineResponse> lignes = (entity.getLignesCommande() != null)
                ? entity.getLignesCommande().stream().map(this::toLineResponse).toList()
                : List.of();

        LocalDate aujourdhui = LocalDate.now();
        long retardJours = 0;
        if (entity.getStatut() == StatutCommandeTextile.LIVREE) {
            if (entity.getDateLivraisonReelle() != null && entity.getDateLivraisonPrevue() != null && entity.getDateLivraisonReelle().isAfter(entity.getDateLivraisonPrevue())) {
                retardJours = ChronoUnit.DAYS.between(entity.getDateLivraisonPrevue(), entity.getDateLivraisonReelle());
            }
        } else if (entity.getStatut() != StatutCommandeTextile.ANNULEE) {
            if (entity.getDateLivraisonPrevue() != null && aujourdhui.isAfter(entity.getDateLivraisonPrevue())) {
                retardJours = ChronoUnit.DAYS.between(entity.getDateLivraisonPrevue(), aujourdhui);
            }
        }

        long dureePrevueJours = calculerDureePrevueJours(entity);
        LocalDate datePrevisionnelle = (entity.getDateCommande() != null)
                ? entity.getDateCommande().plusDays(dureePrevueJours)
                : aujourdhui.plusDays(dureePrevueJours);

        boolean aRisque = (retardJours == 0)
                && (entity.getStatut() != StatutCommandeTextile.LIVREE && entity.getStatut() != StatutCommandeTextile.ANNULEE)
                && (entity.getDateLivraisonPrevue() != null && datePrevisionnelle.isAfter(entity.getDateLivraisonPrevue()));

        long dureeReelleJours = 0;
        if (entity.getDateLivraisonReelle() != null && entity.getDateCommande() != null) {
            dureeReelleJours = ChronoUnit.DAYS.between(entity.getDateCommande(), entity.getDateLivraisonReelle());
        } else if (entity.getDateCommande() != null) {
            dureeReelleJours = ChronoUnit.DAYS.between(entity.getDateCommande(), aujourdhui);
        }

        String clientNomComplet = null;
        String clientRaisonSociale = null;
        if (entity.getClient() != null) {
            clientRaisonSociale = entity.getClient().getRaisonSociale();
            clientNomComplet = entity.getClient().getPrenom() + " " + entity.getClient().getNom();
        }

        return ProductionOrderResponse.builder()
                .id(entity.getId())
                .numero(entity.getNumero())
                .statut(entity.getStatut())
                .priorite(entity.getPriorite())
                .dateCommande(entity.getDateCommande())
                .dateLivraisonPrevue(entity.getDateLivraisonPrevue())
                .dateLivraisonReelle(entity.getDateLivraisonReelle())
                .montantTotal(entity.getMontantTotal())
                .clientId(entity.getClient() != null ? entity.getClient().getId() : null)
                .clientRaisonSociale(clientRaisonSociale)
                .clientNomComplet(clientNomComplet)
                .retardJours(retardJours)
                .datePrevisionnelleLivraison(datePrevisionnelle)
                .aRisque(aRisque)
                .dureePrevueJours(dureePrevueJours)
                .dureeReelleJours(dureeReelleJours)
                .lignes(lignes)
                .build();
    }

    private long calculerDureePrevueJours(CommandeTextile entity) {
        if (entity == null || entity.getLignesCommande() == null || entity.getLignesCommande().isEmpty()) {
            return 14;
        }

        double totalMinutes = 0.0;
        for (LigneCommande lc : entity.getLignesCommande()) {
            Produit p = lc.getProduit();
            int mCoupe = p != null ? p.getMinutesCoupeParPiece() : 5;
            int mCouture = p != null ? p.getMinutesCoutureParPiece() : 15;
            int mFinition = p != null ? p.getMinutesFinitionParPiece() : 10;
            totalMinutes += lc.getQuantiteCommandee() * (mCoupe + mCouture + mFinition);
        }

        long joursProduction = (long) Math.ceil(totalMinutes / 480.0);
        return Math.max(1, joursProduction + 2);
    }

    public OrderLineResponse toLineResponse(LigneCommande lc) {
        if (lc == null) {
            return null;
        }

        return OrderLineResponse.builder()
                .id(lc.getId())
                .produitId(lc.getProduit() != null ? lc.getProduit().getId() : null)
                .produitNom(lc.getProduit() != null ? lc.getProduit().getNom() : null)
                .quantiteCommandee(lc.getQuantiteCommandee())
                .taille(lc.getTaille())
                .couleur(lc.getCouleur())
                .prixUnitaire(lc.getPrixUnitaire())
                .quantiteProduite(lc.getQuantiteProduite())
                .build();
    }

    public ProductionStepResponse toStepResponse(EtapeProduction etape) {
        if (etape == null) {
            return null;
        }

        String responsableNom = null;
        if (etape.getResponsable() != null) {
            responsableNom = etape.getResponsable().getPrenom() + " " + etape.getResponsable().getNom();
        }

        Long commandeId = etape.getCommandeTextile() != null ? etape.getCommandeTextile().getId() : null;

        return ProductionStepResponse.builder()
                .commandeId(commandeId)
                .type(etape.getType())
                .ordre(etape.getOrdre())
                .statut(etape.getStatut())
                .dateDebut(etape.getDateDebut())
                .dateFinPrevue(etape.getDateFinPrevue())
                .dateFinReelle(etape.getDateFinReelle())
                .responsableNom(responsableNom)
                .build();
    }

    public QuantiteEtapeResponse toQuantiteResponse(QuantiteEtape qe) {
        if (qe == null) {
            return null;
        }

        Long ligneCommandeId = qe.getLigneCommande() != null ? qe.getLigneCommande().getId() : null;
        String produitNom = (qe.getLigneCommande() != null && qe.getLigneCommande().getProduit() != null)
                ? qe.getLigneCommande().getProduit().getNom()
                : null;

        return QuantiteEtapeResponse.builder()
                .id(qe.getId())
                .quantiteTraitee(qe.getQuantiteTraitee())
                .dateEnregistrement(qe.getDateEnregistrement())
                .ligneCommandeId(ligneCommandeId)
                .produitNom(produitNom)
                .build();
    }

    public HistoriqueEtapeResponse toHistoriqueResponse(HistoriqueEtape h) {
        if (h == null) {
            return null;
        }

        String auteurNom = null;
        if (h.getAuteur() != null) {
            auteurNom = h.getAuteur().getPrenom() + " " + h.getAuteur().getNom();
        }

        return HistoriqueEtapeResponse.builder()
                .ancienStatut(h.getAncienStatut())
                .nouveauStatut(h.getNouveauStatut())
                .dateChangement(h.getDateChangement())
                .commentaire(h.getCommentaire())
                .auteurNom(auteurNom)
                .build();
    }
}
