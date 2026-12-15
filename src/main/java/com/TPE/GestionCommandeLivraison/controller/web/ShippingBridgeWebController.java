package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.ShipRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.service.ProductionOrderService;
import com.TPE.GestionCommandeLivraison.service.ShippingBridgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/livraison/ship")
@RequiredArgsConstructor
public class ShippingBridgeWebController {

    private final ShippingBridgeService shippingBridgeService;
    private final ProductionOrderService productionOrderService;

    @GetMapping("/{commandeTextileId}")
    public String showShipForm(@PathVariable Long commandeTextileId, Model model) {
        ProductionOrderResponse productionOrder = productionOrderService.findById(commandeTextileId);
        ShipRequest shipRequest = ShipRequest.builder()
                .adresseLivraison("Adresse de livraison client")
                .transporteur("Transport Express")
                .modeLivraison("STANDARD")
                .build();

        model.addAttribute("productionOrder", productionOrder);
        model.addAttribute("shipRequest", shipRequest);
        return "responsable-livraison/ship-order";
    }

    @PostMapping("/{commandeTextileId}")
    public String expedierOrder(
            @PathVariable Long commandeTextileId,
            @ModelAttribute ShipRequest shipRequest,
            RedirectAttributes redirectAttributes) {
        try {
            DeliveryOrderResponse response = shippingBridgeService.expedier(commandeTextileId, shipRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Expédition réussie ! Commande de livraison " + response.getNumero() + " créée.");
            return "redirect:/livraison/orders/" + response.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/livraison/ship/" + commandeTextileId;
        }
    }
}
