package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.CreateProductRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateProductRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ProductResponse;
import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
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

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class CatalogWebController {

    private final ProductService productService;

    @GetMapping
    public String listProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) TypeProduit type,
            Model model) {

        Page<ProductResponse> productsPage = productService.findAll(PageRequest.of(page, size), search, type);
        model.addAttribute("productsPage", productsPage);
        model.addAttribute("search", search);
        model.addAttribute("type", type);
        model.addAttribute("typesProduit", TypeProduit.values());
        return "admin/products-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("createProductRequest", new CreateProductRequest());
        model.addAttribute("typesProduit", TypeProduit.values());
        return "admin/product-form";
    }

    @PostMapping
    public String createProduct(
            @Valid @ModelAttribute("createProductRequest") CreateProductRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("typesProduit", TypeProduit.values());
            return "admin/product-form";
        }

        try {
            productService.create(request);
            redirectAttributes.addFlashAttribute("successMessage", "Produit créé avec succès.");
            return "redirect:/admin/products";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("typesProduit", TypeProduit.values());
            return "admin/product-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        ProductResponse product = productService.findById(id);

        UpdateProductRequest request = UpdateProductRequest.builder()
                .nom(product.getNom())
                .description(product.getDescription())
                .categorie(product.getCategorie())
                .matiere(product.getMatiere())
                .prixUnitaireBase(product.getPrixUnitaireBase())
                .type(product.getType())
                .quantiteStock(product.getQuantiteStock())
                .poidsUnitaireKg(product.getPoidsUnitaireKg())
                .volumeUnitaireM3(product.getVolumeUnitaireM3())
                .build();

        model.addAttribute("productId", id);
        model.addAttribute("productCode", product.getCode());
        model.addAttribute("updateProductRequest", request);
        model.addAttribute("typesProduit", TypeProduit.values());
        return "admin/product-form";
    }

    @PostMapping("/{id}")
    public String updateProduct(
            @PathVariable Long id,
            @Valid @ModelAttribute("updateProductRequest") UpdateProductRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            ProductResponse product = productService.findById(id);
            model.addAttribute("productId", id);
            model.addAttribute("productCode", product.getCode());
            model.addAttribute("typesProduit", TypeProduit.values());
            return "admin/product-form";
        }

        try {
            productService.update(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Produit mis à jour avec succès.");
            return "redirect:/admin/products";
        } catch (Exception e) {
            ProductResponse product = productService.findById(id);
            model.addAttribute("productId", id);
            model.addAttribute("productCode", product.getCode());
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("typesProduit", TypeProduit.values());
            return "admin/product-form";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Produit supprimé avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/products";
    }
}
