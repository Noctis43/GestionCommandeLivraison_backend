package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.StatutEtape;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoriqueEtapeResponse {

    private StatutEtape ancienStatut;
    private StatutEtape nouveauStatut;
    private LocalDateTime dateChangement;
    private String commentaire;
    private String auteurNom;
}
