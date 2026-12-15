package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.response.DelivererStatisticsResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryStatisticsResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionStatisticsResponse;
import com.TPE.GestionCommandeLivraison.dto.response.RevenueStatisticsResponse;
import com.TPE.GestionCommandeLivraison.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsRestController {

    private static final int DEFAULT_PERIOD_DAYS = 30;

    private final StatisticsService statisticsService;

    @GetMapping("/production")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    public ProductionStatisticsResponse getProductionStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return statisticsService.getProductionStatistics(startOf(debut), endOf(fin));
    }

    @GetMapping("/deliveries")
    @PreAuthorize(ApiRoles.ADMIN)
    public DeliveryStatisticsResponse getDeliveryStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @RequestParam(required = false) Long livreurId,
            @RequestParam(required = false) Long zoneId) {
        return statisticsService.getDeliveryStatistics(startOf(debut), endOf(fin), livreurId, zoneId);
    }

    @GetMapping("/revenue")
    @PreAuthorize(ApiRoles.ADMIN)
    public RevenueStatisticsResponse getRevenueStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return statisticsService.getRevenueStatistics(startOf(debut), endOf(fin));
    }

    @GetMapping("/deliverers/{id}")
    @PreAuthorize(ApiRoles.ADMIN)
    public DelivererStatisticsResponse getDelivererStatistics(@PathVariable Long id) {
        return statisticsService.getDelivererStatistics(id);
    }

    private static LocalDate startOf(LocalDate debut) {
        return debut != null ? debut : LocalDate.now().minusDays(DEFAULT_PERIOD_DAYS);
    }

    private static LocalDate endOf(LocalDate fin) {
        return fin != null ? fin : LocalDate.now();
    }
}
