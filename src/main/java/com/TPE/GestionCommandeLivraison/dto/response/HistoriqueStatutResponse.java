package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoriqueStatutResponse {

    private StatutCommande statutPrecedent;
    private StatutCommande nouveauStatut;
    private LocalDateTime dateChangement;
    private String acteur;
    private String commentaire;
}
