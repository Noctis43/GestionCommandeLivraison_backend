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
public class ProductionStatisticsResponse {

    private LocalDate periodeDebut;
    private LocalDate periodeFin;
    private long totalCommandes;
    private long totalProduitsProduits;
    private double delaiMoyenProductionJours;
    private double tauxConformite;
    private long commandesEnRetard;
}
