package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.response.AssignmentResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutAffectation;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/livreur/assignments")
@RequiredArgsConstructor
public class LivreurAssignmentWebController {

    private final AssignmentService assignmentService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    public String myAssignments(
            @RequestParam(required = false) StatutAffectation statut,
            Model model) {
        Long currentDelivererId = currentUserProvider.getCurrentDelivererId();
        List<AssignmentResponse> assignments = assignmentService.findMyAssignments(currentDelivererId, statut);

        model.addAttribute("assignments", assignments);
        model.addAttribute("statutFiltre", statut);
        model.addAttribute("statuts", StatutAffectation.values());
        return "livreur/my-assignments";
    }

    @PostMapping("/{id}/confirm")
    public String confirmAssignment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            assignmentService.confirm(id);
            redirectAttributes.addFlashAttribute("successMessage", "Affectation confirmée ! Vous pouvez maintenant gérer cette livraison.");
            return "redirect:/livreur/deliveries/current";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/livreur/assignments";
        }
    }

    @PostMapping("/{id}/refuse")
    public String refuseAssignment(
            @PathVariable Long id,
            @RequestParam(defaultValue = "Refusé par le livreur") String commentaire,
            RedirectAttributes redirectAttributes) {
        try {
            assignmentService.refuse(id, commentaire);
            redirectAttributes.addFlashAttribute("successMessage", "Affectation refusée.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livreur/assignments";
    }
}
