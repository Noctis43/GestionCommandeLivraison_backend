package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.response.*;
import com.TPE.GestionCommandeLivraison.enumeration.StatutIncident;
import com.TPE.GestionCommandeLivraison.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardWebController {

    private final DashboardService dashboardService;
    private final StatisticsService statisticsService;
    private final ProductionOrderService productionOrderService;
    private final DeliveryOrderService deliveryOrderService;
    private final IncidentService incidentService;
    private final DelivererService delivererService;

    @RequestMapping(value = "/admin/dashboard", method = {RequestMethod.GET, RequestMethod.POST})
    public String getAdminDashboard(Model model) {
        AdminDashboardResponse dashboard = dashboardService.getDashboard();
        model.addAttribute("dashboard", dashboard);
        return "admin/dashboard";
    }

    @RequestMapping(value = "/production/dashboard", method = {RequestMethod.GET, RequestMethod.POST})
    public String getProductionDashboard(Model model) {
        ProductionStatisticsResponse stats = statisticsService.getProductionStatistics(LocalDate.now().minusDays(30), LocalDate.now());
        Page<ProductionOrderResponse> delayedOrders = productionOrderService.findDelayed(PageRequest.of(0, 5));

        model.addAttribute("stats", stats);
        model.addAttribute("delayedOrders", delayedOrders.getContent());
        return "responsable-production/dashboard";
    }

    @RequestMapping(value = "/livraison/dashboard", method = {RequestMethod.GET, RequestMethod.POST})
    public String getLivraisonDashboard(Model model) {
        Page<DeliveryOrderResponse> recentOrders = deliveryOrderService.findAll(PageRequest.of(0, 5), null, null);
        Page<IncidentResponse> recentIncidents = incidentService.findAll(PageRequest.of(0, 5), StatutIncident.OUVERT);
        List<DelivererResponse> availableDeliverers = delivererService.findAvailable();

        model.addAttribute("recentOrders", recentOrders.getContent());
        model.addAttribute("recentIncidents", recentIncidents.getContent());
        model.addAttribute("availableDeliverersCount", availableDeliverers.size());
        return "responsable-livraison/dashboard";
    }
}
