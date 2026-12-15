package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.AssignOperatorRequest;
import com.TPE.GestionCommandeLivraison.dto.request.BlockStepRequest;
import com.TPE.GestionCommandeLivraison.dto.request.RecordStepQuantityRequest;
import com.TPE.GestionCommandeLivraison.dto.response.HistoriqueEtapeResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionStepResponse;
import com.TPE.GestionCommandeLivraison.dto.response.QuantiteEtapeResponse;
import com.TPE.GestionCommandeLivraison.dto.response.UserResponse;
import com.TPE.GestionCommandeLivraison.enumeration.RoleUtilisateur;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.ProductionWorkflowService;
import com.TPE.GestionCommandeLivraison.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/production-orders")
@RequiredArgsConstructor
public class ProductionWorkflowRestController {

    private final ProductionWorkflowService productionWorkflowService;
    private final UserService userService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/operators")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    public List<UserResponse> findOperators() {
        return userService.findByRole(RoleUtilisateur.OPERATEUR);
    }

    @GetMapping("/my-steps")
    @PreAuthorize(ApiRoles.OPERATOR)
    public List<ProductionStepResponse> findMySteps() {
        return productionWorkflowService.getMySteps(currentUserProvider.getCurrentUser().getId());
    }

    @GetMapping("/{id}/production/steps")
    @PreAuthorize(ApiRoles.PRODUCTION_STEPS_READ)
    public List<ProductionStepResponse> findSteps(@PathVariable Long id) {
        return productionWorkflowService.getSteps(id);
    }

    @PostMapping("/{id}/production/start")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void startProduction(@PathVariable Long id) {
        productionWorkflowService.demarrerProduction(id);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelOrder(@PathVariable Long id) {
        productionWorkflowService.cancelOrder(id);
    }

    @PostMapping("/{id}/steps/{typeEtape}/assign-operator")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignOperator(
            @PathVariable Long id,
            @PathVariable TypeEtape typeEtape,
            @Valid @RequestBody AssignOperatorRequest request) {
        productionWorkflowService.assignOperatorToStep(id, typeEtape, request.getOperatorId());
    }

    @PostMapping("/{id}/steps/{typeEtape}/block")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void blockStep(
            @PathVariable Long id,
            @PathVariable TypeEtape typeEtape,
            @RequestBody(required = false) BlockStepRequest request) {
        String raison = request != null ? request.getRaison() : null;
        productionWorkflowService.blockStep(id, typeEtape, raison);
    }

    @PostMapping("/{id}/steps/{typeEtape}/unblock")
    @PreAuthorize(ApiRoles.PRODUCTION_MANAGER)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unblockStep(@PathVariable Long id, @PathVariable TypeEtape typeEtape) {
        productionWorkflowService.unblockStep(id, typeEtape);
    }

    @PostMapping("/{id}/steps/{typeEtape}/start")
    @PreAuthorize(ApiRoles.OPERATOR_OR_ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void startStep(@PathVariable Long id, @PathVariable TypeEtape typeEtape) {
        productionWorkflowService.startStep(id, typeEtape);
    }

    @PostMapping("/{id}/steps/{typeEtape}/complete")
    @PreAuthorize(ApiRoles.OPERATOR_OR_ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void completeStep(@PathVariable Long id, @PathVariable TypeEtape typeEtape) {
        productionWorkflowService.completeStep(id, typeEtape);
    }

    @GetMapping("/{id}/steps/{typeEtape}/quantities")
    @PreAuthorize(ApiRoles.PRODUCTION_STEPS_READ)
    public List<QuantiteEtapeResponse> findStepQuantities(@PathVariable Long id, @PathVariable TypeEtape typeEtape) {
        return productionWorkflowService.getStepQuantities(id, typeEtape);
    }

    @PostMapping("/{id}/steps/{typeEtape}/quantities")
    @PreAuthorize(ApiRoles.OPERATOR_OR_ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public QuantiteEtapeResponse recordQuantity(
            @PathVariable Long id,
            @PathVariable TypeEtape typeEtape,
            @Valid @RequestBody RecordStepQuantityRequest request) {
        return productionWorkflowService.recordQuantity(id, typeEtape, request);
    }

    @GetMapping("/{id}/steps/{typeEtape}/history")
    @PreAuthorize(ApiRoles.PRODUCTION_STEPS_READ)
    public List<HistoriqueEtapeResponse> findStepHistory(@PathVariable Long id, @PathVariable TypeEtape typeEtape) {
        return productionWorkflowService.getStepHistory(id, typeEtape);
    }
}
