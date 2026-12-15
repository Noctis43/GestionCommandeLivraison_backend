package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.ZoneRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ZoneResponse;
import com.TPE.GestionCommandeLivraison.service.ZoneService;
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
@RequestMapping("/api/zones")
@RequiredArgsConstructor
@PreAuthorize(ApiRoles.DELIVERY_MANAGER)
public class ZoneRestController {

    private final ZoneService zoneService;

    @GetMapping
    public Page<ZoneResponse> findAll(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return zoneService.findAll(PageRequest.of(page, size));
    }

    @GetMapping("/all")
    public List<ZoneResponse> findAllList() {
        return zoneService.findAllList();
    }

    @GetMapping("/{id}")
    public ZoneResponse findById(@PathVariable Long id) {
        return zoneService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ZoneResponse create(@Valid @RequestBody ZoneRequest request) {
        return zoneService.create(request);
    }

    @PutMapping("/{id}")
    public ZoneResponse update(@PathVariable Long id, @Valid @RequestBody ZoneRequest request) {
        return zoneService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        zoneService.delete(id);
    }
}
