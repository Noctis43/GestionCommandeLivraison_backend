package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.RecordStepQuantityRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderStatusResponse;
import com.TPE.GestionCommandeLivraison.dto.response.HistoriqueEtapeResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionStepResponse;
import com.TPE.GestionCommandeLivraison.dto.response.QuantiteEtapeResponse;
import com.TPE.GestionCommandeLivraison.enumeration.RoleUtilisateur;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import com.TPE.GestionCommandeLivraison.repository.UtilisateurTextileRepository;
import com.TPE.GestionCommandeLivraison.service.ProductionOrderService;
import com.TPE.GestionCommandeLivraison.service.ProductionWorkflowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProductionWorkflowWebController {

    private final ProductionWorkflowService productionWorkflowService;
    private final ProductionOrderService productionOrderService;
    private final UtilisateurTextileRepository utilisateurTextileRepository;

    @GetMapping("/production/workflow/{commandeId}")
    public String workflowView(@PathVariable Long commandeId, Model model) {
        ProductionOrderResponse order = productionOrderService.findById(commandeId);
        List<ProductionStepResponse> steps = productionWorkflowService.getSteps(commandeId);

        model.addAttribute("order", order);
        model.addAttribute("steps", steps);
        model.addAttribute("operateurs", utilisateurTextileRepository.findByRole(RoleUtilisateur.OPERATEUR));
        return "responsable-production/production-workflow";
    }

    @PostMapping("/production/workflow/{commandeId}/steps/{typeEtape}/assign")
    public String assignOperator(
            @PathVariable Long commandeId,
            @PathVariable TypeEtape typeEtape,
            @RequestParam Long operatorId,
            RedirectAttributes redirectAttributes) {
        try {
            productionWorkflowService.assignOperatorToStep(commandeId, typeEtape, operatorId);
            redirectAttributes.addFlashAttribute("successMessage", "Opérateur assigné avec succès à l'étape " + typeEtape + ".");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/production/workflow/" + commandeId;
    }

    @PostMapping("/production/orders/{id}/cancel-textile")
    public String cancelTextileOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productionWorkflowService.cancelOrder(id);
            redirectAttributes.addFlashAttribute("successMessage", "Commande textile annulée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/production/orders/" + id;
    }

    @GetMapping("/production/orders/{id}/delivery-status")
    public String deliveryStatusView(@PathVariable Long id, Model model) {
        ProductionOrderResponse order = productionOrderService.findById(id);
        DeliveryOrderStatusResponse deliveryStatus = productionOrderService.getDeliveryStatus(id);

        model.addAttribute("order", order);
        model.addAttribute("deliveryStatus", deliveryStatus);
        return "responsable-production/delivery-order-status";
    }

    @PostMapping("/production/workflow/{commandeId}/start")
    public String startProduction(@PathVariable Long commandeId, RedirectAttributes redirectAttributes) {
        try {
            productionWorkflowService.demarrerProduction(commandeId);
            redirectAttributes.addFlashAttribute("successMessage", "La production de la commande a été démarrée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/production/workflow/" + commandeId;
    }

    @PostMapping("/production/workflow/{commandeId}/steps/{typeEtape}/block")
    public String blockStep(
            @PathVariable Long commandeId,
            @PathVariable TypeEtape typeEtape,
            @RequestParam(required = false) String raison,
            RedirectAttributes redirectAttributes) {
        try {
            productionWorkflowService.blockStep(commandeId, typeEtape, raison);
            redirectAttributes.addFlashAttribute("successMessage", "L'étape " + typeEtape + " a été bloquée.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/production/workflow/" + commandeId;
    }

    @PostMapping("/production/workflow/{commandeId}/steps/{typeEtape}/unblock")
    public String unblockStep(
            @PathVariable Long commandeId,
            @PathVariable TypeEtape typeEtape,
            RedirectAttributes redirectAttributes) {
        try {
            productionWorkflowService.unblockStep(commandeId, typeEtape);
            redirectAttributes.addFlashAttribute("successMessage", "L'étape " + typeEtape + " a été débloquée.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/production/workflow/" + commandeId;
    }

    @GetMapping("/operateur/steps")
    public String mySteps(Model model) {
        List<ProductionStepResponse> steps = productionWorkflowService.getMySteps(null);
        model.addAttribute("steps", steps);
        return "operateur/my-steps";
    }

    @GetMapping("/operateur/steps/{commandeId}/{typeEtape}")
    public String stepExecution(
            @PathVariable Long commandeId,
            @PathVariable TypeEtape typeEtape,
            Model model) {
        ProductionOrderResponse order = productionOrderService.findById(commandeId);
        List<ProductionStepResponse> steps = productionWorkflowService.getSteps(commandeId);
        ProductionStepResponse currentStep = steps.stream()
                .filter(s -> s.getType() == typeEtape)
                .findFirst()
                .orElse(null);

        List<QuantiteEtapeResponse> quantities = productionWorkflowService.getStepQuantities(commandeId, typeEtape);

        model.addAttribute("order", order);
        model.addAttribute("step", currentStep);
        model.addAttribute("typeEtape", typeEtape);
        model.addAttribute("quantities", quantities);
        model.addAttribute("recordQuantityRequest", new RecordStepQuantityRequest());
        return "operateur/step-execution";
    }

    @PostMapping("/operateur/steps/{commandeId}/{typeEtape}/start")
    public String startStepOperateur(
            @PathVariable Long commandeId,
            @PathVariable TypeEtape typeEtape,
            RedirectAttributes redirectAttributes) {
        try {
            productionWorkflowService.startStep(commandeId, typeEtape);
            redirectAttributes.addFlashAttribute("successMessage", "L'étape " + typeEtape + " a été démarrée.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/operateur/steps/" + commandeId + "/" + typeEtape;
    }

    @PostMapping("/operateur/steps/{commandeId}/{typeEtape}/complete")
    public String completeStepOperateur(
            @PathVariable Long commandeId,
            @PathVariable TypeEtape typeEtape,
            RedirectAttributes redirectAttributes) {
        try {
            productionWorkflowService.completeStep(commandeId, typeEtape);
            redirectAttributes.addFlashAttribute("successMessage", "L'étape " + typeEtape + " a été marquée comme terminée.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/operateur/steps/" + commandeId + "/" + typeEtape;
    }

    @PostMapping("/operateur/steps/{commandeId}/{typeEtape}/quantities")
    public String recordQuantityOperateur(
            @PathVariable Long commandeId,
            @PathVariable TypeEtape typeEtape,
            @ModelAttribute("recordQuantityRequest") RecordStepQuantityRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            productionWorkflowService.recordQuantity(commandeId, typeEtape, request);
            redirectAttributes.addFlashAttribute("successMessage", "Quantité enregistrée avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/operateur/steps/" + commandeId + "/" + typeEtape;
    }

    @GetMapping("/operateur/steps/{commandeId}/{typeEtape}/history")
    public String stepHistoryOperateur(
            @PathVariable Long commandeId,
            @PathVariable TypeEtape typeEtape,
            Model model) {
        ProductionOrderResponse order = productionOrderService.findById(commandeId);
        List<HistoriqueEtapeResponse> history = productionWorkflowService.getStepHistory(commandeId, typeEtape);

        model.addAttribute("order", order);
        model.addAttribute("typeEtape", typeEtape);
        model.addAttribute("history", history);
        return "operateur/step-history";
    }
}
