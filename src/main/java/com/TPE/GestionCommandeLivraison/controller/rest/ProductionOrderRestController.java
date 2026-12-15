package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.AddOrderLineRequest;
import com.TPE.GestionCommandeLivraison.dto.request.CreateProductionOrderForClientRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateOrderLineRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateProductionOrderRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderStatusResponse;
import com.TPE.GestionCommandeLivraison.dto.response.OrderLineResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import com.TPE.GestionCommandeLivraison.service.ProductionOrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/production-orders")
@RequiredArgsConstructor
public class ProductionOrderRestController {

    private final ProductionOrderService productionOrderService;

    @GetMapping
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    public Page<ProductionOrderResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) StatutCommandeTextile statut,
            @RequestParam(required = false) String search) {
        return productionOrderService.findAll(PageRequest.of(page, size), statut, search);
    }

    @GetMapping("/delayed")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    public Page<ProductionOrderResponse> findDelayed(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return productionOrderService.findDelayed(PageRequest.of(page, size));
    }

    @GetMapping("/at-risk")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    public Page<ProductionOrderResponse> findAtRisk(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return productionOrderService.findAtRiskOrders(PageRequest.of(page, size));
    }

    @GetMapping("/pending-shipments")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public Page<ProductionOrderResponse> findPendingShipments(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return productionOrderService.findPendingShipments(PageRequest.of(page, size));
    }

    @GetMapping("/commercial")
    @PreAuthorize(ApiRoles.COMMERCIAL_OR_ADMIN)
    public Page<ProductionOrderResponse> findCreatedByCommercial(
            @RequestParam(required = false) Long commercialId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return productionOrderService.findCreatedByCommercial(commercialId, PageRequest.of(page, size));
    }

    @PostMapping
    @PreAuthorize(ApiRoles.COMMERCIAL)
    @ResponseStatus(HttpStatus.CREATED)
    public ProductionOrderResponse createForClient(@Valid @RequestBody CreateProductionOrderForClientRequest request) {
        return productionOrderService.createOrderForClient(request.getClientId(), request.getLignes(), request.getPriorite());
    }

    @GetMapping("/{id}")
    @PreAuthorize(ApiRoles.PRODUCTION_ORDER_READ)
    public ProductionOrderResponse findById(@PathVariable Long id) {
        return productionOrderService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    public ProductionOrderResponse update(@PathVariable Long id, @Valid @RequestBody UpdateProductionOrderRequest request) {
        return productionOrderService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productionOrderService.delete(id);
    }

    @PostMapping("/{id}/lines")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    @ResponseStatus(HttpStatus.CREATED)
    public OrderLineResponse addLine(@PathVariable Long id, @Valid @RequestBody AddOrderLineRequest request) {
        return productionOrderService.addLine(id, request);
    }

    @PutMapping("/{id}/lines/{ligneId}")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    public OrderLineResponse updateLine(
            @PathVariable Long id,
            @PathVariable Long ligneId,
            @Valid @RequestBody UpdateOrderLineRequest request) {
        return productionOrderService.updateLine(id, ligneId, request);
    }

    @DeleteMapping("/{id}/lines/{ligneId}")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteLine(@PathVariable Long id, @PathVariable Long ligneId) {
        productionOrderService.deleteLine(id, ligneId);
    }

    @GetMapping("/{id}/delivery-status")
    @PreAuthorize(ApiRoles.DELIVERY_OR_PRODUCTION_MANAGER)
    public DeliveryOrderStatusResponse getDeliveryStatus(@PathVariable Long id) {
        return productionOrderService.getDeliveryStatus(id);
    }
}
