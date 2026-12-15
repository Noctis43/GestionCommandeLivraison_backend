package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.response.DeliveryStatisticsResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DelivererStatisticsResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionStatisticsResponse;
import com.TPE.GestionCommandeLivraison.dto.response.RevenueStatisticsResponse;

import java.time.LocalDate;

public interface StatisticsService {

    ProductionStatisticsResponse getProductionStatistics(LocalDate debut, LocalDate fin);

    DeliveryStatisticsResponse getDeliveryStatistics(LocalDate debut, LocalDate fin, Long livreurId, Long zoneId);

    RevenueStatisticsResponse getRevenueStatistics(LocalDate debut, LocalDate fin);

    DelivererStatisticsResponse getDelivererStatistics(Long delivererId);
}
