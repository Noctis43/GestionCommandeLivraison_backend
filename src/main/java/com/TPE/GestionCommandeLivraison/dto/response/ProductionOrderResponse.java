package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.Priorite;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductionOrderResponse {

    private Long id;
    private String numero;
    private StatutCommandeTextile statut;
    private Priorite priorite;
    private LocalDate dateCommande;
    private LocalDate dateLivraisonPrevue;
    private LocalDate dateLivraisonReelle;
    private BigDecimal montantTotal;
    private Long clientId;
    private String clientRaisonSociale;
    private String clientNomComplet;

    private long retardJours;
    private LocalDate datePrevisionnelleLivraison;
    private boolean aRisque;
    private long dureePrevueJours;
    private long dureeReelleJours;

    @Builder.Default
    private List<OrderLineResponse> lignes = new ArrayList<>();
}
