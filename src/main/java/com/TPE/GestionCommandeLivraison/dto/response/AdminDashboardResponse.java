package com.TPE.GestionCommandeLivraison.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminDashboardResponse {

    private long nombreUtilisateursActifs;
    private long nombreClients;
    private long nombreLivreurs;
    private long nombreCommandesDuMois;
    private BigDecimal chiffreAffairesDuMois;
    private double tauxSatisfactionGlobal;

    private ProductionStatisticsResponse productionStats;
    private DeliveryStatisticsResponse deliveryStats;

    private long grillesActivesCount;
    private long produitsEnStockCount;
}
