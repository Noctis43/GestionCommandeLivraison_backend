package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.CreateOrderRequest;
import com.TPE.GestionCommandeLivraison.dto.response.CreateOrderResponse;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.OrderRoutingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderRestController {

    private final OrderRoutingService orderRoutingService;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping
    @PreAuthorize(ApiRoles.CLIENT)
    @ResponseStatus(HttpStatus.CREATED)
    public CreateOrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderRoutingService.createOrder(currentUserProvider.getCurrentClientId(), request);
    }
}
