package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.QualityControlQueueItemResponse;
import com.TPE.GestionCommandeLivraison.dto.response.QualityControlResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import com.TPE.GestionCommandeLivraison.service.ProductionOrderService;
import com.TPE.GestionCommandeLivraison.service.QualityControlService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/qualite")
@RequiredArgsConstructor
public class QualityControlWebController {

    private final QualityControlService qualityControlService;
    private final ProductionOrderService productionOrderService;

    @GetMapping("/queue")
    public String qualityControlQueue(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Page<QualityControlQueueItemResponse> queuePage = qualityControlService.findQueue(PageRequest.of(page, size));
        model.addAttribute("queuePage", queuePage);
        return "controle-qualite/quality-control-queue";
    }

    @GetMapping("/{commandeId}")
    public String qualityControlForm(@PathVariable Long commandeId, Model model) {
        ProductionOrderResponse order = productionOrderService.findById(commandeId);

        QualityControlResponse qualityControl;
        try {
            qualityControl = qualityControlService.findByCommandeId(commandeId);
        } catch (Exception e) {
            qualityControl = qualityControlService.create(commandeId);
        }

        if (qualityControl != null && qualityControl.getResultat() != null && order.getStatut() == StatutCommandeTextile.EN_CONTROLE_QUALITE) {
            qualityControl = qualityControlService.create(commandeId);
        }

        model.addAttribute("order", order);
        model.addAttribute("qualityControl", qualityControl);
        return "controle-qualite/quality-control-form";
    }

    @PostMapping("/{commandeId}/validate")
    public String validateQuality(
            @PathVariable Long commandeId,
            RedirectAttributes redirectAttributes) {
        try {
            qualityControlService.validate(commandeId);
            redirectAttributes.addFlashAttribute("successMessage", "La commande #" + commandeId + " a été validée conforme et est prête pour la livraison.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/qualite/queue";
    }

    @PostMapping("/{commandeId}/reject")
    public String rejectQuality(
            @PathVariable Long commandeId,
            @RequestParam(required = false) String motifRejet,
            @RequestParam(required = false) TypeEtape etapeReprise,
            RedirectAttributes redirectAttributes) {
        try {
            TypeEtape target = (etapeReprise != null) ? etapeReprise : TypeEtape.COUTURE;
            qualityControlService.rejectWithReprise(commandeId, motifRejet, target);
            redirectAttributes.addFlashAttribute("successMessage", "La commande #" + commandeId + " a été rejetée non conforme. Reprise initiée à l'étape " + target + ".");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/qualite/queue";
    }
}
