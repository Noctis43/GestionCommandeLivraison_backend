package com.TPE.GestionCommandeLivraison.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoryEntryResponse {

    private Long id;
    private String type; // ETAPE_WORKFLOW ou STATUT_COMMANDE
    private LocalDateTime date;
    private String acteur;
    private String ancienStatut;
    private String nouveauStatut;
    private String commentaire;
    private String referenceCommande;
}
