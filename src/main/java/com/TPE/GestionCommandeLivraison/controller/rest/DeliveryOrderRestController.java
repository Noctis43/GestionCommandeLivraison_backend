package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.AddPackageRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.PackageResponse;
import com.TPE.GestionCommandeLivraison.dto.response.TrackingResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/delivery-orders")
@RequiredArgsConstructor
public class DeliveryOrderRestController {

    private final DeliveryOrderService deliveryOrderService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public Page<DeliveryOrderResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) StatutCommande statut,
            @RequestParam(required = false) Long zoneId) {
        return deliveryOrderService.findAll(PageRequest.of(page, size), statut, zoneId);
    }

    @GetMapping("/{id}")
    @PreAuthorize(ApiRoles.DELIVERY_ORDER_READ)
    public DeliveryOrderResponse findById(@PathVariable Long id, Authentication authentication) {
        DeliveryOrderResponse order = deliveryOrderService.findById(id);
        checkClientAccess(order, authentication);
        return order;
    }

    @GetMapping("/{id}/tracking")
    @PreAuthorize(ApiRoles.DELIVERY_ORDER_READ)
    public TrackingResponse getTracking(@PathVariable Long id, Authentication authentication) {
        checkClientAccess(deliveryOrderService.findById(id), authentication);
        return deliveryOrderService.getTracking(id);
    }

    @GetMapping("/{id}/packages")
    @PreAuthorize(ApiRoles.DELIVERY_ORDER_READ)
    public List<PackageResponse> findPackages(@PathVariable Long id, Authentication authentication) {
        checkClientAccess(deliveryOrderService.findById(id), authentication);
        return deliveryOrderService.getPackages(id);
    }

    @PostMapping("/{id}/packages")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    @ResponseStatus(HttpStatus.CREATED)
    public PackageResponse addPackage(@PathVariable Long id, @Valid @RequestBody AddPackageRequest request) {
        return deliveryOrderService.addPackage(id, request);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id) {
        deliveryOrderService.cancel(id);
    }

    @PostMapping("/{id}/pickup")
    @PreAuthorize(ApiRoles.DELIVERER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pickup(@PathVariable Long id) {
        deliveryOrderService.pickup(id, currentUserProvider.getCurrentDelivererId());
    }

    @PostMapping("/{id}/start")
    @PreAuthorize(ApiRoles.DELIVERER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void start(@PathVariable Long id) {
        deliveryOrderService.start(id, currentUserProvider.getCurrentDelivererId());
    }

    @PostMapping("/{id}/deliver")
    @PreAuthorize(ApiRoles.DELIVERER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deliver(@PathVariable Long id) {
        deliveryOrderService.deliver(id, currentUserProvider.getCurrentDelivererId());
    }

    private void checkClientAccess(DeliveryOrderResponse order, Authentication authentication) {
        boolean isClient = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_CLIENT".equals(authority.getAuthority()));
        if (isClient) {
            currentUserProvider.checkClientOwnership(order.getClientId());
        }
    }
}
