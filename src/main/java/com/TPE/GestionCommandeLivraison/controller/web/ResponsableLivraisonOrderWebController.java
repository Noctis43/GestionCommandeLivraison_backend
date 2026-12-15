package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.PackageResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProofOfDeliveryResponse;
import com.TPE.GestionCommandeLivraison.dto.response.TrackingResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ZoneResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import com.TPE.GestionCommandeLivraison.service.ProductionOrderService;
import com.TPE.GestionCommandeLivraison.service.ProofOfDeliveryService;
import com.TPE.GestionCommandeLivraison.service.ZoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/livraison/orders")
@RequiredArgsConstructor
public class ResponsableLivraisonOrderWebController {

    private final DeliveryOrderService deliveryOrderService;
    private final ProofOfDeliveryService proofOfDeliveryService;
    private final ZoneService zoneService;
    private final ProductionOrderService productionOrderService;

    @GetMapping
    public String listOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) StatutCommande statut,
            @RequestParam(required = false) Long zoneId,
            Model model) {

        Page<DeliveryOrderResponse> ordersPage = deliveryOrderService.findAll(PageRequest.of(page, size), statut, zoneId);
        List<ZoneResponse> zones = zoneService.findAllList();

        List<ProductionOrderResponse> pendingTextiles = productionOrderService
                .findPendingShipments(PageRequest.of(0, 50))
                .getContent();

        model.addAttribute("ordersPage", ordersPage);
        model.addAttribute("pendingTextiles", pendingTextiles);
        model.addAttribute("statut", statut);
        model.addAttribute("zoneId", zoneId);
        model.addAttribute("zones", zones);
        model.addAttribute("statuts", StatutCommande.values());
        return "responsable-livraison/delivery-orders-list";
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        DeliveryOrderResponse order = deliveryOrderService.findById(id);
        TrackingResponse tracking = deliveryOrderService.getTracking(id);
        List<PackageResponse> packages = deliveryOrderService.getPackages(id);

        ProofOfDeliveryResponse proof = null;
        try {
            proof = proofOfDeliveryService.findByDeliveryOrderId(id);
        } catch (Exception ignored) {
        }

        model.addAttribute("order", order);
        model.addAttribute("tracking", tracking);
        model.addAttribute("packages", packages);
        model.addAttribute("proof", proof);
        return "responsable-livraison/delivery-order-detail";
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            deliveryOrderService.cancel(id);
            redirectAttributes.addFlashAttribute("successMessage", "Commande annulée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livraison/orders/" + id;
    }
}
