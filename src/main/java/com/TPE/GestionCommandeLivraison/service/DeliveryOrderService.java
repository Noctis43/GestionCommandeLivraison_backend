package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.AddPackageRequest;
import com.TPE.GestionCommandeLivraison.dto.request.ColisRequest;
import com.TPE.GestionCommandeLivraison.dto.request.OrderLineItemRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;
import com.TPE.GestionCommandeLivraison.dto.response.PackageResponse;
import com.TPE.GestionCommandeLivraison.dto.response.TrackingResponse;
import com.TPE.GestionCommandeLivraison.enumeration.PrioriteCommande;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DeliveryOrderService {

    DeliveryOrderResponse createDirectOrder(Long clientId, List<OrderLineItemRequest> lignesEnStock, Long adresseLivraisonId);

    DeliveryOrderResponse createDirectOrderWithPriority(Long clientId, List<OrderLineItemRequest> lignesEnStock, Long adresseLivraisonId, PrioriteCommande priorite);

    DeliveryOrderResponse createFromProductionOrder(Long clientId, Long adresseId, List<ColisRequest> colisRequests);

    Page<DeliveryOrderResponse> findByClient(Long clientId, Pageable pageable);

    Page<DeliveryOrderResponse> findAll(Pageable pageable, StatutCommande statut, Long zoneId);

    DeliveryOrderResponse findById(Long id);

    void cancel(Long id);

    List<PackageResponse> getPackages(Long id);

    PackageResponse addPackage(Long id, AddPackageRequest request);

    TrackingResponse getTracking(Long id);

    void pickup(Long deliveryOrderId, Long delivererId);

    void start(Long deliveryOrderId, Long delivererId);

    void deliver(Long deliveryOrderId, Long delivererId);
}
