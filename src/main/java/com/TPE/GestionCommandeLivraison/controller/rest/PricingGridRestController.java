package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.PricingGridRequest;
import com.TPE.GestionCommandeLivraison.dto.response.PricingGridResponse;
import com.TPE.GestionCommandeLivraison.service.PricingGridService;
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
@RequestMapping("/api/pricing-grids")
@RequiredArgsConstructor
@PreAuthorize(ApiRoles.ADMIN)
public class PricingGridRestController {

    private final PricingGridService pricingGridService;

    @GetMapping
    public Page<PricingGridResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return pricingGridService.findAll(PageRequest.of(page, size));
    }

    @GetMapping("/active")
    public PricingGridResponse findActiveForZone(@RequestParam(required = false) Long zoneId) {
        return pricingGridService.findActiveForZone(zoneId);
    }

    @GetMapping("/{id}")
    public PricingGridResponse findById(@PathVariable Long id) {
        return pricingGridService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PricingGridResponse create(@Valid @RequestBody PricingGridRequest request) {
        return pricingGridService.create(request);
    }

    @PutMapping("/{id}")
    public PricingGridResponse update(@PathVariable Long id, @Valid @RequestBody PricingGridRequest request) {
        return pricingGridService.update(id, request);
    }

    @PutMapping("/{id}/activate")
    public PricingGridResponse activate(@PathVariable Long id) {
        return pricingGridService.activate(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        pricingGridService.delete(id);
    }
}
