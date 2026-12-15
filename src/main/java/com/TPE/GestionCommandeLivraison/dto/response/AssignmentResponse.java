package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.StatutAffectation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentResponse {

    private Long id;
    private Long commandeId;
    private String commandeNumero;
    private Long delivererId;
    private String delivererNom;
    private Double score;
    private StatutAffectation statut;
    private LocalDateTime dateAffectation;
    private LocalDateTime dateReponse;
    private String commentaire;
}
