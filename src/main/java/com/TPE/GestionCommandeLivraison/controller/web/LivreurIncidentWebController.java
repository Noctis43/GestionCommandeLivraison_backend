package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.ReportIncidentRequest;
import com.TPE.GestionCommandeLivraison.dto.response.AssignmentResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutAffectation;
import com.TPE.GestionCommandeLivraison.enumeration.TypeIncident;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.AssignmentService;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import com.TPE.GestionCommandeLivraison.service.IncidentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/livreur/incidents")
@RequiredArgsConstructor
public class LivreurIncidentWebController {

    private final IncidentService incidentService;
    private final DeliveryOrderService deliveryOrderService;
    private final AssignmentService assignmentService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/new")
    public String newIncidentForm(
            @RequestParam(required = false) Long commandeId,
            Model model) {
        Long currentDelivererId = currentUserProvider.getCurrentDelivererId();

        List<AssignmentResponse> assignments = assignmentService.findMyAssignments(currentDelivererId, StatutAffectation.CONFIRMEE);
        List<DeliveryOrderResponse> activeOrders = new ArrayList<>();

        for (AssignmentResponse assign : assignments) {
            DeliveryOrderResponse order = deliveryOrderService.findById(assign.getCommandeId());
            if (order != null) {
                activeOrders.add(order);
            }
        }

        model.addAttribute("activeOrders", activeOrders);
        model.addAttribute("selectedCommandeId", commandeId);
        model.addAttribute("reportRequest", new ReportIncidentRequest());
        model.addAttribute("typesIncident", TypeIncident.values());
        return "livreur/report-incident";
    }

    @PostMapping("/new")
    public String reportIncident(
            @RequestParam Long commandeId,
            @ModelAttribute ReportIncidentRequest reportRequest,
            RedirectAttributes redirectAttributes) {
        try {
            Long delivererId = currentUserProvider.getCurrentDelivererId();
            incidentService.report(commandeId, delivererId, reportRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Incident signalé avec succès.");
            return "redirect:/livreur/deliveries/current";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/livreur/incidents/new?commandeId=" + commandeId;
        }
    }
}
