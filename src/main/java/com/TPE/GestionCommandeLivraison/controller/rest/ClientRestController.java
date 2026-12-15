package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.request.AddressRequest;
import com.TPE.GestionCommandeLivraison.dto.request.ClientRegisterRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.response.AddressResponse;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.UserResponse;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.AdresseService;
import com.TPE.GestionCommandeLivraison.service.DeliveryOrderService;
import com.TPE.GestionCommandeLivraison.service.ProductionOrderService;
import com.TPE.GestionCommandeLivraison.service.UserService;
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
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientRestController {

    private final UserService userService;
    private final AdresseService adresseService;
    private final DeliveryOrderService deliveryOrderService;
    private final ProductionOrderService productionOrderService;
    private final CurrentUserProvider currentUserProvider;

    @GetMapping
    @PreAuthorize(ApiRoles.COMMERCIAL_OR_ADMIN)
    public Page<UserResponse> search(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return userService.searchClients(search, PageRequest.of(page, size));
    }

    @PostMapping
    @PreAuthorize(ApiRoles.COMMERCIAL_OR_ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody ClientRegisterRequest request) {
        return userService.registerClient(request);
    }

    @GetMapping("/me")
    @PreAuthorize(ApiRoles.CLIENT)
    public UserResponse myProfile() {
        return userService.findById(currentUserProvider.getCurrentClientId());
    }

    @PutMapping("/me")
    @PreAuthorize(ApiRoles.CLIENT)
    public UserResponse updateMyProfile(@Valid @RequestBody UpdateUserRequest request) {
        request.setActif(null);
        request.setRoleUtilisateur(null);
        return userService.updateUser(currentUserProvider.getCurrentClientId(), request);
    }

    @GetMapping("/{id}/addresses")
    @PreAuthorize(ApiRoles.CLIENT_OR_ADMIN)
    public List<AddressResponse> findAddresses(@PathVariable Long id) {
        return adresseService.findByClient(id);
    }

    @PostMapping("/{id}/addresses")
    @PreAuthorize(ApiRoles.CLIENT_OR_ADMIN)
    @ResponseStatus(HttpStatus.CREATED)
    public AddressResponse createAddress(@PathVariable Long id, @Valid @RequestBody AddressRequest request) {
        return adresseService.create(id, request);
    }

    @PutMapping("/{id}/addresses/{addressId}")
    @PreAuthorize(ApiRoles.CLIENT_OR_ADMIN)
    public AddressResponse updateAddress(
            @PathVariable Long id,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request) {
        return adresseService.update(id, addressId, request);
    }

    @DeleteMapping("/{id}/addresses/{addressId}")
    @PreAuthorize(ApiRoles.CLIENT_OR_ADMIN)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAddress(@PathVariable Long id, @PathVariable Long addressId) {
        adresseService.delete(id, addressId);
    }

    @GetMapping("/{id}/delivery-orders")
    @PreAuthorize(ApiRoles.CLIENT_OR_ADMIN)
    public Page<DeliveryOrderResponse> findDeliveryOrders(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return deliveryOrderService.findByClient(id, PageRequest.of(page, size));
    }

    @GetMapping("/{id}/production-orders")
    @PreAuthorize(ApiRoles.CLIENT_OR_ADMIN)
    public Page<ProductionOrderResponse> findProductionOrders(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return productionOrderService.findByClient(id, PageRequest.of(page, size));
    }
}
