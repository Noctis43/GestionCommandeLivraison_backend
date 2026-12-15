package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.response.DelivererResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.DelivererService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/livreur/availability")
@RequiredArgsConstructor
public class LivreurAvailabilityWebController {

    private final DelivererService delivererService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    public String showAvailability(Model model) {
        Long delivererId = currentUserProvider.getCurrentDelivererId();
        DelivererResponse deliverer = delivererService.findById(delivererId);

        model.addAttribute("deliverer", deliverer);
        model.addAttribute("statuts", StatutLivreur.values());
        return "livreur/my-availability";
    }

    @PostMapping
    public String updateAvailability(
            @RequestParam StatutLivreur statut,
            RedirectAttributes redirectAttributes) {
        try {
            Long delivererId = currentUserProvider.getCurrentDelivererId();
            delivererService.updateStatus(delivererId, statut);
            redirectAttributes.addFlashAttribute("successMessage", "Statut de disponibilité mis à jour avec succès : " + statut);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livreur/availability";
    }
}
