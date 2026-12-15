package com.TPE.GestionCommandeLivraison.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignmentCandidateResponse {

    private Long delivererId;
    private String nom;
    private double score;
    private double distanceKm;
    private double capaciteDisponible;
    private String vehiculeImmatriculation;
    private String zoneNom;
}
