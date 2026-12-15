package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.ShipRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.service.ShippingBridgeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/production-orders")
@RequiredArgsConstructor
public class ShippingBridgeRestController {

    private final ShippingBridgeService shippingBridgeService;

    @PostMapping("/{id}/ship")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryOrderResponse ship(@PathVariable Long id, @Valid @RequestBody ShipRequest request) {
        return shippingBridgeService.expedier(id, request);
    }

    @GetMapping("/{id}/delivery-order")
    @PreAuthorize(ApiRoles.DELIVERY_OR_PRODUCTION_MANAGER)
    public DeliveryOrderResponse findDeliveryOrder(@PathVariable Long id) {
        return shippingBridgeService.getDeliveryOrderForProductionOrder(id);
    }
}
