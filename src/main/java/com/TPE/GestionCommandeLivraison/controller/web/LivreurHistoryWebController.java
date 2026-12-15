package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.response.AssignmentResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DelivererResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.AssignmentService;
import com.TPE.GestionCommandeLivraison.service.DelivererService;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/livreur/history")
@RequiredArgsConstructor
public class LivreurHistoryWebController {

    private final DelivererService delivererService;
    private final AssignmentService assignmentService;
    private final DeliveryOrderService deliveryOrderService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    public String history(Model model) {
        Long delivererId = currentUserProvider.getCurrentDelivererId();
        DelivererResponse stats = delivererService.getMyStats(delivererId);

        List<AssignmentResponse> assignments = assignmentService.findByDeliverer(delivererId);
        List<DeliveryOrderResponse> deliveredOrders = new ArrayList<>();

        for (AssignmentResponse assign : assignments) {
            DeliveryOrderResponse order = deliveryOrderService.findById(assign.getCommandeId());
            if (order != null && order.getStatut() == StatutCommande.LIVREE) {
                deliveredOrders.add(order);
            }
        }

        model.addAttribute("stats", stats);
        model.addAttribute("deliveredOrders", deliveredOrders);
        return "livreur/my-history";
    }
}
