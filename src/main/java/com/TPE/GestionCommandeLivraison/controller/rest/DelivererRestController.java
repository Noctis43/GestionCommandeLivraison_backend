package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.CreateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateDelivererRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateDelivererStatusRequest;
import com.TPE.GestionCommandeLivraison.dto.response.AssignmentResponse;
import com.TPE.GestionCommandeLivraison.dto.response.CurrentDeliveryResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DelivererResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.PackageResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProofOfDeliveryResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutAffectation;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.AssignmentService;
import com.TPE.GestionCommandeLivraison.service.DelivererService;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import com.TPE.GestionCommandeLivraison.service.ProofOfDeliveryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/deliverers")
@RequiredArgsConstructor
public class DelivererRestController {

    private static final Set<StatutCommande> CLOSED_STATUSES =
            Set.of(StatutCommande.LIVREE, StatutCommande.ANNULEE, StatutCommande.ECHEC_LIVRAISON);

    private final DelivererService delivererService;
    private final AssignmentService assignmentService;
    private final DeliveryOrderService deliveryOrderService;
    private final ProofOfDeliveryService proofOfDeliveryService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public Page<DelivererResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) StatutLivreur statut) {
        return delivererService.findAll(PageRequest.of(page, size), statut);
    }

    @GetMapping("/available")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public List<DelivererResponse> findAvailable() {
        return delivererService.findAvailable();
    }

    @PostMapping
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    @ResponseStatus(HttpStatus.CREATED)
    public DelivererResponse create(@Valid @RequestBody CreateUserRequest request) {
        return delivererService.create(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize(ApiRoles.DELIVERER_OR_DELIVERY_MANAGER)
    public DelivererResponse findById(@PathVariable Long id) {
        currentUserProvider.checkDelivererOwnership(id);
        return delivererService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public DelivererResponse update(@PathVariable Long id, @RequestBody UpdateDelivererRequest request) {
        return delivererService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        delivererService.delete(id);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize(ApiRoles.DELIVERER_OR_DELIVERY_MANAGER)
    public DelivererResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateDelivererStatusRequest request) {
        return delivererService.updateStatus(id, request.getStatut());
    }

    @GetMapping("/{id}/stats")
    @PreAuthorize(ApiRoles.DELIVERER_OR_DELIVERY_MANAGER)
    public DelivererResponse getStats(@PathVariable Long id) {
        return delivererService.getMyStats(id);
    }

    @GetMapping("/{id}/assignments")
    @PreAuthorize(ApiRoles.DELIVERER_OR_DELIVERY_MANAGER)
    public List<AssignmentResponse> findAssignments(
            @PathVariable Long id,
            @RequestParam(required = false) StatutAffectation statut) {
        return assignmentService.findMyAssignments(id, statut);
    }

    @GetMapping("/{id}/current-delivery")
    @PreAuthorize(ApiRoles.DELIVERER_OR_DELIVERY_MANAGER)
    public CurrentDeliveryResponse findCurrentDelivery(@PathVariable Long id) {
        DeliveryOrderResponse currentOrder = assignmentService.findMyAssignments(id, StatutAffectation.CONFIRMEE).stream()
                .map(assignment -> deliveryOrderService.findById(assignment.getCommandeId()))
                .filter(order -> !CLOSED_STATUSES.contains(order.getStatut()))
                .findFirst()
                .orElse(null);

        if (currentOrder == null) {
            return CurrentDeliveryResponse.builder()
                    .packages(List.of())
                    .build();
        }

        List<PackageResponse> packages = deliveryOrderService.getPackages(currentOrder.getId());

        return CurrentDeliveryResponse.builder()
                .order(currentOrder)
                .packages(packages)
                .proof(findProof(currentOrder.getId()))
                .build();
    }

    @GetMapping("/{id}/delivered-orders")
    @PreAuthorize(ApiRoles.DELIVERER_OR_DELIVERY_MANAGER)
    public List<DeliveryOrderResponse> findDeliveredOrders(@PathVariable Long id) {
        return assignmentService.findByDeliverer(id).stream()
                .map(assignment -> deliveryOrderService.findById(assignment.getCommandeId()))
                .filter(order -> order.getStatut() == StatutCommande.LIVREE)
                .toList();
    }

    private ProofOfDeliveryResponse findProof(Long deliveryOrderId) {
        try {
            return proofOfDeliveryService.findByDeliveryOrderId(deliveryOrderId);
        } catch (ResourceNotFoundException e) {
            return null;
        }
    }
}
