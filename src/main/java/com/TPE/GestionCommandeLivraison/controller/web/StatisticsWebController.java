package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.response.DeliveryStatisticsResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionStatisticsResponse;
import com.TPE.GestionCommandeLivraison.dto.response.RevenueStatisticsResponse;
import com.TPE.GestionCommandeLivraison.repository.LivreurRepository;
import com.TPE.GestionCommandeLivraison.repository.ZoneRepository;
import com.TPE.GestionCommandeLivraison.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin/statistics")
@RequiredArgsConstructor
public class StatisticsWebController {

    private final StatisticsService statisticsService;
    private final LivreurRepository livreurRepository;
    private final ZoneRepository zoneRepository;

    @GetMapping
    public String showStatistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @RequestParam(required = false) Long livreurId,
            @RequestParam(required = false) Long zoneId,
            Model model) {

        LocalDate start = (debut != null) ? debut : LocalDate.now().minusDays(30);
        LocalDate end = (fin != null) ? fin : LocalDate.now();

        ProductionStatisticsResponse prodStats = statisticsService.getProductionStatistics(start, end);
        DeliveryStatisticsResponse delivStats = statisticsService.getDeliveryStatistics(start, end, livreurId, zoneId);
        RevenueStatisticsResponse revStats = statisticsService.getRevenueStatistics(start, end);

        model.addAttribute("prodStats", prodStats);
        model.addAttribute("delivStats", delivStats);
        model.addAttribute("revStats", revStats);
        model.addAttribute("debut", start);
        model.addAttribute("fin", end);
        model.addAttribute("selectedLivreurId", livreurId);
        model.addAttribute("selectedZoneId", zoneId);
        model.addAttribute("livreurs", livreurRepository.findAll());
        model.addAttribute("zones", zoneRepository.findAll());

        return "admin/statistics";
    }
}
