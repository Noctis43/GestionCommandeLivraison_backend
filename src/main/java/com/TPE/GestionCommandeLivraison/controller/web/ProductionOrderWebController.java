package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.AddOrderLineRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateOrderLineRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateProductionOrderRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.enumeration.Priorite;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.ProductService;
import com.TPE.GestionCommandeLivraison.service.ProductionOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ProductionOrderWebController {

    private final ProductionOrderService productionOrderService;
    private final ProductService productService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/client/orders/production")
    public String myProductionOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Long currentClientId = currentUserProvider.getCurrentClientId();
        Page<ProductionOrderResponse> ordersPage = productionOrderService.findByClient(currentClientId, PageRequest.of(page, size));

        model.addAttribute("ordersPage", ordersPage);
        return "client/my-production-orders";
    }

    @GetMapping("/production/orders")
    public String listOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) StatutCommandeTextile statut,
            @RequestParam(required = false) String search,
            Model model) {

        Page<ProductionOrderResponse> ordersPage = productionOrderService.findAll(PageRequest.of(page, size), statut, search);

        model.addAttribute("ordersPage", ordersPage);
        model.addAttribute("statuts", StatutCommandeTextile.values());
        model.addAttribute("selectedStatut", statut);
        model.addAttribute("search", search);
        return "responsable-production/production-orders-list";
    }

    @GetMapping("/production/orders/delayed")
    public String delayedOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Page<ProductionOrderResponse> ordersPage = productionOrderService.findDelayed(PageRequest.of(page, size));

        model.addAttribute("ordersPage", ordersPage);
        return "responsable-production/production-orders-delayed";
    }

    @GetMapping("/production/orders/at-risk")
    public String atRiskOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Page<ProductionOrderResponse> ordersPage = productionOrderService.findAtRiskOrders(PageRequest.of(page, size));

        model.addAttribute("ordersPage", ordersPage);
        return "responsable-production/production-orders-delayed";
    }

    @GetMapping("/production/orders/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        ProductionOrderResponse order = productionOrderService.findById(id);

        model.addAttribute("order", order);
        model.addAttribute("products", productService.findAll(PageRequest.of(0, 100), null, null).getContent());
        model.addAttribute("addLineRequest", new AddOrderLineRequest());
        return "responsable-production/production-order-detail";
    }

    @GetMapping("/production/orders/{id}/edit")
    public String editOrderForm(@PathVariable Long id, Model model) {
        ProductionOrderResponse order = productionOrderService.findById(id);

        UpdateProductionOrderRequest updateRequest = UpdateProductionOrderRequest.builder()
                .dateLivraisonPrevue(order.getDateLivraisonPrevue())
                .priorite(order.getPriorite())
                .build();

        model.addAttribute("order", order);
        model.addAttribute("updateRequest", updateRequest);
        model.addAttribute("priorites", Priorite.values());
        return "responsable-production/production-order-form";
    }

    @PostMapping("/production/orders/{id}/edit")
    public String updateOrder(
            @PathVariable Long id,
            @ModelAttribute("updateRequest") UpdateProductionOrderRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            productionOrderService.update(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Commande mise à jour avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/production/orders/" + id;
    }

    @PostMapping("/production/orders/{id}/lines")
    public String addLine(
            @PathVariable Long id,
            @ModelAttribute("addLineRequest") AddOrderLineRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            productionOrderService.addLine(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Ligne de commande ajoutée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/production/orders/" + id;
    }

    @PostMapping("/production/orders/{id}/lines/{ligneId}/edit")
    public String updateLine(
            @PathVariable Long id,
            @PathVariable Long ligneId,
            @ModelAttribute UpdateOrderLineRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            productionOrderService.updateLine(id, ligneId, request);
            redirectAttributes.addFlashAttribute("successMessage", "Ligne de commande mise à jour avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/production/orders/" + id;
    }
}
