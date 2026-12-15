package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.CreateOrderRequest;
import com.TPE.GestionCommandeLivraison.dto.response.AddressResponse;
import com.TPE.GestionCommandeLivraison.dto.response.CreateOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductResponse;
import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.AdresseService;
import com.TPE.GestionCommandeLivraison.service.OrderRoutingService;
import com.TPE.GestionCommandeLivraison.service.ProductService;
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
@RequestMapping("/client")
@RequiredArgsConstructor
public class ClientCatalogWebController {

    private final ProductService productService;
    private final AdresseService adresseService;
    private final OrderRoutingService orderRoutingService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/catalog")
    public String showCatalog(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) TypeProduit type,
            Model model) {

        Page<ProductResponse> productsPage = productService.findAll(PageRequest.of(page, size), search, type);

        model.addAttribute("productsPage", productsPage);
        model.addAttribute("search", search);
        model.addAttribute("type", type);
        model.addAttribute("typesProduit", TypeProduit.values());
        return "client/catalog";
    }

    @GetMapping("/catalog/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        ProductResponse product = productService.findById(id);
        model.addAttribute("product", product);
        return "client/product-detail";
    }

    @GetMapping("/order/new")
    public String newOrderForm(Model model) {
        Long currentClientId = currentUserProvider.getCurrentClientId();
        List<AddressResponse> addresses = adresseService.findByClient(currentClientId);
        List<ProductResponse> products = productService.findAll(PageRequest.of(0, 100), null, null).getContent();

        model.addAttribute("orderRequest", new CreateOrderRequest());
        model.addAttribute("addresses", addresses);
        model.addAttribute("products", products);
        return "client/order-create";
    }

    @PostMapping("/order")
    public String submitOrder(
            @Valid @ModelAttribute("orderRequest") CreateOrderRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long currentClientId = currentUserProvider.getCurrentClientId();

        if (bindingResult.hasErrors()) {
            model.addAttribute("addresses", adresseService.findByClient(currentClientId));
            model.addAttribute("products", productService.findAll(PageRequest.of(0, 100), null, null).getContent());
            return "client/order-create";
        }

        try {
            CreateOrderResponse response = orderRoutingService.createOrder(currentClientId, request);
            redirectAttributes.addFlashAttribute("orderResult", response);
            redirectAttributes.addFlashAttribute("successMessage", "Votre commande a été enregistrée avec succès !");
            return "redirect:/client/order/confirmation";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("addresses", adresseService.findByClient(currentClientId));
            model.addAttribute("products", productService.findAll(PageRequest.of(0, 100), null, null).getContent());
            return "client/order-create";
        }
    }

    @GetMapping("/order/confirmation")
    public String orderConfirmation() {
        return "client/order-confirmation";
    }
}
