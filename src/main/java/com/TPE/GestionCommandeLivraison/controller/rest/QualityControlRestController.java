package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.QualityControlDecisionRequest;
import com.TPE.GestionCommandeLivraison.dto.response.QualityControlQueueItemResponse;
import com.TPE.GestionCommandeLivraison.dto.response.QualityControlResponse;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import com.TPE.GestionCommandeLivraison.service.QualityControlService;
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
@PreAuthorize(ApiRoles.QUALITY_CONTROLLER)
public class QualityControlRestController {

    private static final TypeEtape DEFAULT_REWORK_STEP = TypeEtape.COUTURE;

    private final QualityControlService qualityControlService;

    @GetMapping("/quality-control/queue")
    public Page<QualityControlQueueItemResponse> findQueue(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return qualityControlService.findQueue(PageRequest.of(page, size));
    }

    @GetMapping("/{id}/quality-control")
    public QualityControlResponse findByOrder(@PathVariable Long id) {
        return qualityControlService.findByCommandeId(id);
    }

    @PostMapping("/{id}/quality-control")
    @ResponseStatus(HttpStatus.CREATED)
    public QualityControlResponse create(@PathVariable Long id) {
        return qualityControlService.create(id);
    }

    @PutMapping("/{id}/quality-control/validate")
    public QualityControlResponse validate(@PathVariable Long id) {
        return qualityControlService.validate(id);
    }

    @PutMapping("/{id}/quality-control/reject")
    public QualityControlResponse reject(
            @PathVariable Long id,
            @RequestBody(required = false) QualityControlDecisionRequest request) {
        String motif = request != null ? request.getMotifRejet() : null;
        TypeEtape reworkStep = request != null && request.getEtapeReprise() != null
                ? request.getEtapeReprise()
                : DEFAULT_REWORK_STEP;
        return qualityControlService.rejectWithReprise(id, motif, reworkStep);
    }
}
