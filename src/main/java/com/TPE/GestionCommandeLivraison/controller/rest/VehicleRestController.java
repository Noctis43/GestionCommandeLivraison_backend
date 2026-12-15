package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.VehicleRequest;
import com.TPE.GestionCommandeLivraison.dto.response.VehicleResponse;
import com.TPE.GestionCommandeLivraison.service.VehicleService;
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

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@PreAuthorize(ApiRoles.DELIVERY_MANAGER)
public class VehicleRestController {

    private final VehicleService vehicleService;

    @GetMapping
    public Page<VehicleResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return vehicleService.findAll(PageRequest.of(page, size));
    }

    @GetMapping("/all")
    public List<VehicleResponse> findAllList() {
        return vehicleService.findAllList();
    }

    @GetMapping("/{id}")
    public VehicleResponse findById(@PathVariable Long id) {
        return vehicleService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse create(@Valid @RequestBody VehicleRequest request) {
        return vehicleService.create(request);
    }

    @PutMapping("/{id}")
    public VehicleResponse update(@PathVariable Long id, @Valid @RequestBody VehicleRequest request) {
        return vehicleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        vehicleService.delete(id);
    }

    @PutMapping("/{id}/put-in-service")
    public VehicleResponse putInService(@PathVariable Long id) {
        return vehicleService.putInService(id);
    }

    @PutMapping("/{id}/take-out-of-service")
    public VehicleResponse takeOutOfService(@PathVariable Long id) {
        return vehicleService.takeOutOfService(id);
    }
}
