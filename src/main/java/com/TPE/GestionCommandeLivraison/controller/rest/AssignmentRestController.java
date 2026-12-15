package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.AssignDelivererRequest;
import com.TPE.GestionCommandeLivraison.dto.request.RefuseAssignmentRequest;
import com.TPE.GestionCommandeLivraison.dto.response.AssignmentCandidateResponse;
import com.TPE.GestionCommandeLivraison.dto.response.AssignmentResponse;
import com.TPE.GestionCommandeLivraison.service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AssignmentRestController {

    private static final String DEFAULT_REFUSAL_COMMENT = "Refusé par le livreur";

    private final AssignmentService assignmentService;

    @GetMapping("/delivery-orders/{id}/candidates")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public List<AssignmentCandidateResponse> findCandidates(@PathVariable Long id) {
        return assignmentService.findCandidates(id);
    }

    @PostMapping("/delivery-orders/{id}/assignments")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse proposeAutomatic(@PathVariable Long id) {
        return assignmentService.proposeAutomatic(id);
    }

    @PostMapping("/delivery-orders/{id}/assign")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse assignManually(@PathVariable Long id, @Valid @RequestBody AssignDelivererRequest request) {
        return assignmentService.assignManually(id, request.getDelivererId());
    }

    @PutMapping("/assignments/{id}/confirm")
    @PreAuthorize(ApiRoles.DELIVERER_OR_DELIVERY_MANAGER)
    public AssignmentResponse confirm(@PathVariable Long id) {
        return assignmentService.confirm(id);
    }

    @PutMapping("/assignments/{id}/refuse")
    @PreAuthorize(ApiRoles.DELIVERER_OR_DELIVERY_MANAGER)
    public AssignmentResponse refuse(
            @PathVariable Long id,
            @RequestBody(required = false) RefuseAssignmentRequest request) {
        String commentaire = request != null && request.getCommentaire() != null && !request.getCommentaire().isBlank()
                ? request.getCommentaire()
                : DEFAULT_REFUSAL_COMMENT;
        return assignmentService.refuse(id, commentaire);
    }
}
