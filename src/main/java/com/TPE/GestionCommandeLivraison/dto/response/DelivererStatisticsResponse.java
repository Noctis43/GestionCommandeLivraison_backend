package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DelivererStatisticsResponse {

    private Long livreurId;
    private String livreurNomComplet;
    private StatutLivreur statut;
    private double noteMoyenne;
    private int nombreLivraisonsTotal;
    private double tauxReussite;
    private double distanceParcourueKm;
}
