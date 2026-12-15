package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.response.AssignmentCandidateResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DelivererResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.service.AssignmentService;
import com.TPE.GestionCommandeLivraison.service.DelivererService;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/livraison/orders/{id}")
@RequiredArgsConstructor
public class AssignmentWebController {

    private final DeliveryOrderService deliveryOrderService;
    private final AssignmentService assignmentService;
    private final DelivererService delivererService;

    @GetMapping("/assignment")
    public String assignmentPage(@PathVariable Long id, Model model) {
        DeliveryOrderResponse order = deliveryOrderService.findById(id);
        List<AssignmentCandidateResponse> candidates = assignmentService.findCandidates(id);
        List<DelivererResponse> availableDeliverers = delivererService.findAvailable();

        model.addAttribute("order", order);
        model.addAttribute("candidates", candidates);
        model.addAttribute("availableDeliverers", availableDeliverers);
        return "responsable-livraison/assignments";
    }

    @PostMapping("/assign-auto")
    public String assignAuto(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            assignmentService.proposeAutomatic(id);
            redirectAttributes.addFlashAttribute("successMessage", "Attribution automatique proposée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livraison/orders/" + id + "/assignment";
    }

    @PostMapping("/assign-manual")
    public String assignManual(
            @PathVariable Long id,
            @RequestParam Long delivererId,
            RedirectAttributes redirectAttributes) {
        try {
            assignmentService.assignManually(id, delivererId);
            redirectAttributes.addFlashAttribute("successMessage", "Attribution manuelle effectuée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/livraison/orders/" + id;
    }
}
