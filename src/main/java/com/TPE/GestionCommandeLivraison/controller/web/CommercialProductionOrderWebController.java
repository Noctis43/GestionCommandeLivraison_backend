package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.CreateProductionOrderForClientRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ProductResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.UserResponse;
import com.TPE.GestionCommandeLivraison.enumeration.Priorite;
import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
import com.TPE.GestionCommandeLivraison.service.ProductService;
import com.TPE.GestionCommandeLivraison.service.ProductionOrderService;
import com.TPE.GestionCommandeLivraison.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/commercial/production-orders")
@RequiredArgsConstructor
public class CommercialProductionOrderWebController {

    private final ProductionOrderService productionOrderService;
    private final UserService userService;
    private final ProductService productService;

    @GetMapping
    public String listProductionOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Page<ProductionOrderResponse> ordersPage = productionOrderService.findCreatedByCommercial(null, PageRequest.of(page, size));
        model.addAttribute("ordersPage", ordersPage);
        return "commercial/production-orders-list";
    }

    @GetMapping("/new")
    public String showCreateForm(@RequestParam(required = false) Long clientId, Model model) {
        CreateProductionOrderForClientRequest orderRequest = new CreateProductionOrderForClientRequest();
        if (clientId != null) {
            orderRequest.setClientId(clientId);
        }
        orderRequest.setPriorite(Priorite.NORMALE);

        List<UserResponse> clients = userService.searchClients(null, PageRequest.of(0, 100)).getContent();
        List<ProductResponse> surMesureProducts = productService.findAll(PageRequest.of(0, 100), null, TypeProduit.SUR_MESURE).getContent();

        model.addAttribute("orderRequest", orderRequest);
        model.addAttribute("clients", clients);
        model.addAttribute("products", surMesureProducts);
        model.addAttribute("priorites", Priorite.values());
        model.addAttribute("selectedClientId", clientId);
        return "commercial/production-order-create";
    }

    @PostMapping
    public String createProductionOrder(
            @Valid @ModelAttribute("orderRequest") CreateProductionOrderForClientRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("clients", userService.searchClients(null, PageRequest.of(0, 100)).getContent());
            model.addAttribute("products", productService.findAll(PageRequest.of(0, 100), null, TypeProduit.SUR_MESURE).getContent());
            model.addAttribute("priorites", Priorite.values());
            return "commercial/production-order-create";
        }

        try {
            productionOrderService.createOrderForClient(request.getClientId(), request.getLignes(), request.getPriorite());
            redirectAttributes.addFlashAttribute("successMessage", "Commande textile créée avec succès pour le client.");
            return "redirect:/commercial/production-orders";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("clients", userService.searchClients(null, PageRequest.of(0, 100)).getContent());
            model.addAttribute("products", productService.findAll(PageRequest.of(0, 100), null, TypeProduit.SUR_MESURE).getContent());
            model.addAttribute("priorites", Priorite.values());
            return "commercial/production-order-create";
        }
    }
}
