package com.TPE.GestionCommandeLivraison.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryStatisticsResponse {

    private LocalDate periodeDebut;
    private LocalDate periodeFin;
    private long totalLivraisons;
    private long livraisonsReussies;
    private long livraisonsEchouees;
    private double tauxReussite;
    private double distanceTotaleKm;
    private double delaiMoyenLivraisonMinutes;
}
