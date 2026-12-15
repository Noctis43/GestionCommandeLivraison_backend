package com.TPE.GestionCommandeLivraison.controller.web;

import com.TPE.GestionCommandeLivraison.dto.request.ProofOfDeliveryRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProofOfDeliveryResponse;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import com.TPE.GestionCommandeLivraison.service.ProofOfDeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/livreur/proof-of-delivery")
@RequiredArgsConstructor
public class ProofOfDeliveryWebController {

    private final ProofOfDeliveryService proofOfDeliveryService;
    private final DeliveryOrderService deliveryOrderService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/{deliveryOrderId}")
    public String proofForm(@PathVariable Long deliveryOrderId, Model model) {
        DeliveryOrderResponse order = deliveryOrderService.findById(deliveryOrderId);

        ProofOfDeliveryResponse existingProof = null;
        try {
            existingProof = proofOfDeliveryService.findByDeliveryOrderId(deliveryOrderId);
        } catch (Exception ignored) {
        }

        ProofOfDeliveryRequest proofRequest = ProofOfDeliveryRequest.builder()
                .dateHeure(existingProof != null ? existingProof.getDateHeure() : LocalDateTime.now())
                .nomReceptionnaire(existingProof != null ? existingProof.getNomReceptionnaire() : "")
                .codeConfirmation(existingProof != null ? existingProof.getCodeConfirmation() : "")
                .signatureUrl(existingProof != null ? existingProof.getSignatureUrl() : "")
                .commentaire(existingProof != null ? existingProof.getCommentaire() : "")
                .build();

        model.addAttribute("order", order);
        model.addAttribute("existingProof", existingProof);
        model.addAttribute("proofRequest", proofRequest);
        return "livreur/proof-of-delivery-form";
    }

    @PostMapping("/{deliveryOrderId}")
    public String recordProof(
            @PathVariable Long deliveryOrderId,
            @ModelAttribute ProofOfDeliveryRequest proofRequest,
            RedirectAttributes redirectAttributes) {
        try {
            Long delivererId = currentUserProvider.getCurrentDelivererId();
            proofOfDeliveryService.recordProof(deliveryOrderId, delivererId, proofRequest);
            redirectAttributes.addFlashAttribute("successMessage", "Preuve de livraison enregistrée avec succès. Vous pouvez maintenant valider la livraison.");
            return "redirect:/livreur/deliveries/current";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/livreur/proof-of-delivery/" + deliveryOrderId;
        }
    }
}
