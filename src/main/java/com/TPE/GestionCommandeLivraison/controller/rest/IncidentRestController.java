package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.NotifyClientRequest;
import com.TPE.GestionCommandeLivraison.dto.request.ReportIncidentRequest;
import com.TPE.GestionCommandeLivraison.dto.request.ResolveIncidentRequest;
import com.TPE.GestionCommandeLivraison.dto.response.IncidentResponse;
import com.TPE.GestionCommandeLivraison.dto.response.NotifyClientResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutIncident;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.IncidentService;
import com.TPE.GestionCommandeLivraison.service.NotifyClientService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class IncidentRestController {

    private static final String NOTIFICATION_SUCCESS = "SUCCES";

    private final IncidentService incidentService;
    private final NotifyClientService notifyClientService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping("/incidents")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public Page<IncidentResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(required = false) StatutIncident statut) {
        return incidentService.findAll(PageRequest.of(page, size), statut);
    }

    @GetMapping("/incidents/{id}")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public IncidentResponse findById(@PathVariable Long id) {
        return incidentService.findById(id);
    }

    @PutMapping("/incidents/{id}/take-in-charge")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public IncidentResponse takeInCharge(@PathVariable Long id) {
        return incidentService.takeInCharge(id);
    }

    @PutMapping("/incidents/{id}/resolve")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public IncidentResponse resolve(@PathVariable Long id, @Valid @RequestBody ResolveIncidentRequest request) {
        return incidentService.resolve(id, request);
    }

    @PutMapping("/incidents/{id}/close")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public IncidentResponse close(@PathVariable Long id) {
        return incidentService.close(id);
    }

    @PostMapping("/incidents/{id}/notify-client")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public ResponseEntity<NotifyClientResponse> notifyClient(
            @PathVariable Long id,
            @Valid @RequestBody NotifyClientRequest request) {
        IncidentResponse incident = incidentService.findById(id);
        NotifyClientResponse response = notifyClientService.notify(incident.getCommandeId(), request);
        HttpStatus status = NOTIFICATION_SUCCESS.equalsIgnoreCase(response.getStatutEnvoi())
                ? HttpStatus.OK
                : HttpStatus.BAD_GATEWAY;
        return ResponseEntity.status(status).body(response);
    }

    @GetMapping("/delivery-orders/{id}/incidents")
    @PreAuthorize(ApiRoles.DELIVERY_MANAGER)
    public List<IncidentResponse> findByDeliveryOrder(@PathVariable Long id) {
        return incidentService.findByCommandeId(id);
    }

    @GetMapping("/deliverers/{id}/incidents")
    @PreAuthorize(ApiRoles.DELIVERER_OR_DELIVERY_MANAGER)
    public List<IncidentResponse> findByDeliverer(@PathVariable Long id) {
        currentUserProvider.checkDelivererOwnership(id);
        return incidentService.findByLivreurId(id);
    }

    @PostMapping("/delivery-orders/{id}/incidents")
    @PreAuthorize(ApiRoles.DELIVERER)
    @ResponseStatus(HttpStatus.CREATED)
    public IncidentResponse report(@PathVariable Long id, @Valid @RequestBody ReportIncidentRequest request) {
        return incidentService.report(id, currentUserProvider.getCurrentDelivererId(), request);
    }
}
