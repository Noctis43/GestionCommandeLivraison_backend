package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.PricingGridRequest;
import com.TPE.GestionCommandeLivraison.dto.response.PricingGridResponse;
import com.TPE.GestionCommandeLivraison.repository.ZoneRepository;
import com.TPE.GestionCommandeLivraison.service.PricingGridService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/admin/pricing-grids")
@RequiredArgsConstructor
public class PricingGridWebController {

    private final PricingGridService pricingGridService;
    private final ZoneRepository zoneRepository;

    @GetMapping
    public String listGrids(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Page<PricingGridResponse> gridsPage = pricingGridService.findAll(PageRequest.of(page, size));
        model.addAttribute("gridsPage", gridsPage);
        return "admin/pricing-grids-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        PricingGridRequest request = PricingGridRequest.builder()
                .dateEffective(LocalDateTime.now())
                .active(false)
                .build();

        model.addAttribute("pricingGridRequest", request);
        model.addAttribute("zones", zoneRepository.findAll());
        return "admin/pricing-grid-form";
    }

    @PostMapping
    public String createGrid(
            @Valid @ModelAttribute("pricingGridRequest") PricingGridRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("zones", zoneRepository.findAll());
            return "admin/pricing-grid-form";
        }

        try {
            pricingGridService.create(request);
            redirectAttributes.addFlashAttribute("successMessage", "Grille tarifaire créée avec succès.");
            return "redirect:/admin/pricing-grids";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("zones", zoneRepository.findAll());
            return "admin/pricing-grid-form";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        PricingGridResponse grid = pricingGridService.findById(id);

        PricingGridRequest request = PricingGridRequest.builder()
                .prixBase(grid.getPrixBase())
                .prixParKm(grid.getPrixParKm())
                .prixParKg(grid.getPrixParKg())
                .prixParM3(grid.getPrixParM3())
                .majorationPrioriteBasse(grid.getMajorationPrioriteBasse())
                .majorationPrioriteNormale(grid.getMajorationPrioriteNormale())
                .majorationPrioriteHaute(grid.getMajorationPrioriteHaute())
                .majorationPrioriteUrgente(grid.getMajorationPrioriteUrgente())
                .dateEffective(grid.getDateEffective())
                .zoneId(grid.getZoneId())
                .active(grid.isActive())
                .build();

        model.addAttribute("gridId", id);
        model.addAttribute("pricingGridRequest", request);
        model.addAttribute("zones", zoneRepository.findAll());
        return "admin/pricing-grid-form";
    }

    @PostMapping("/{id}")
    public String updateGrid(
            @PathVariable Long id,
            @Valid @ModelAttribute("pricingGridRequest") PricingGridRequest request,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("gridId", id);
            model.addAttribute("zones", zoneRepository.findAll());
            return "admin/pricing-grid-form";
        }

        try {
            pricingGridService.update(id, request);
            redirectAttributes.addFlashAttribute("successMessage", "Grille tarifaire mise à jour avec succès.");
            return "redirect:/admin/pricing-grids";
        } catch (Exception e) {
            model.addAttribute("gridId", id);
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("zones", zoneRepository.findAll());
            return "admin/pricing-grid-form";
        }
    }

    @PostMapping("/{id}/activate")
    public String activateGrid(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        pricingGridService.activate(id);
        redirectAttributes.addFlashAttribute("successMessage", "Grille tarifaire activée avec succès.");
        return "redirect:/admin/pricing-grids";
    }
}
