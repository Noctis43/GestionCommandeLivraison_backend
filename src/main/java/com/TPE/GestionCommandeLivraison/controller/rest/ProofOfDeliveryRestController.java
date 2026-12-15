package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.ProofOfDeliveryRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ProofOfDeliveryResponse;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.ProofOfDeliveryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/delivery-orders/{id}/proof-of-delivery")
@RequiredArgsConstructor
public class ProofOfDeliveryRestController {

    private final ProofOfDeliveryService proofOfDeliveryService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @PreAuthorize(ApiRoles.DELIVERER_OR_DELIVERY_MANAGER)
    public ProofOfDeliveryResponse findByDeliveryOrder(@PathVariable Long id) {
        return proofOfDeliveryService.findByDeliveryOrderId(id);
    }

    @PostMapping
    @PreAuthorize(ApiRoles.DELIVERER)
    @ResponseStatus(HttpStatus.CREATED)
    public ProofOfDeliveryResponse record(@PathVariable Long id, @Valid @RequestBody ProofOfDeliveryRequest request) {
        return proofOfDeliveryService.recordProof(id, currentUserProvider.getCurrentDelivererId(), request);
    }
}
