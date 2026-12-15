package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.response.AssignmentResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.PackageResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProofOfDeliveryResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutAffectation;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.AssignmentService;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import com.TPE.GestionCommandeLivraison.service.ProofOfDeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/livreur/deliveries")
@RequiredArgsConstructor
public class LivreurDeliveryWebController {

    private final DeliveryOrderService deliveryOrderService;
    private final AssignmentService assignmentService;
    private final ProofOfDeliveryService proofOfDeliveryService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/current")
    public String currentDelivery(Model model) {
        Long currentDelivererId = currentUserProvider.getCurrentDelivererId();
        List<AssignmentResponse> assignments = assignmentService.findMyAssignments(currentDelivererId, StatutAffectation.CONFIRMEE);

        DeliveryOrderResponse currentOrder = null;
        ProofOfDeliveryResponse proof = null;
        List<PackageResponse> packages = List.of();

        for (AssignmentResponse assign : assignments) {
            DeliveryOrderResponse order = deliveryOrderService.findById(assign.getCommandeId());
            if (order != null && order.getStatut() != StatutCommande.LIVREE && order.getStatut() != StatutCommande.ANNULEE && order.getStatut() != StatutCommande.ECHEC_LIVRAISON) {
                currentOrder = order;
                break;
            }
        }

        if (currentOrder != null) {
            packages = deliveryOrderService.getPackages(currentOrder.getId());
            try {
                proof = proofOfDeliveryService.findByDeliveryOrderId(currentOrder.getId());
            } catch (Exception ignored) {
            }
        }

        model.addAttribute("order", currentOrder);
        model.addAttribute("packages", packages);
        model.addAttribute("proof", proof);
        return "livreur/my-delivery";
    }

    @PostMapping("/{id}/pickup")
    public String pickupDelivery(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Long delivererId = currentUserProvider.getCurrentDelivererId();
            deliveryOrderService.pickup(id, delivererId);
            redirectAttributes.addFlashAttribute("successMessage", "Commande prise en charge.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livreur/deliveries/current";
    }

    @PostMapping("/{id}/start")
    public String startDelivery(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Long delivererId = currentUserProvider.getCurrentDelivererId();
            deliveryOrderService.start(id, delivererId);
            redirectAttributes.addFlashAttribute("successMessage", "Livraison démarrée, statut passé en transit.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livreur/deliveries/current";
    }

    @PostMapping("/{id}/deliver")
    public String deliverOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Long delivererId = currentUserProvider.getCurrentDelivererId();
            deliveryOrderService.deliver(id, delivererId);
            redirectAttributes.addFlashAttribute("successMessage", "Livraison clôturée avec succès !");
            return "redirect:/livreur/history";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/livreur/deliveries/current";
        }
    }
}
