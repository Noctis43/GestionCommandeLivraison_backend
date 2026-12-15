package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.AddOrderLineRequest;
import com.TPE.GestionCommandeLivraison.dto.request.OrderLineItemRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateOrderLineRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateProductionOrderRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderStatusResponse;
import com.TPE.GestionCommandeLivraison.dto.response.OrderLineResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionOrderResponse;
import com.TPE.GestionCommandeLivraison.enumeration.Priorite;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductionOrderService {

    ProductionOrderResponse createOrder(Long clientId, List<OrderLineItemRequest> lignesSurMesure);

    ProductionOrderResponse createOrderForClient(Long clientId, List<OrderLineItemRequest> lignes, Priorite priorite);

    Page<ProductionOrderResponse> findByClient(Long clientId, Pageable pageable);

    Page<ProductionOrderResponse> findCreatedByCommercial(Long commercialId, Pageable pageable);

    ProductionOrderResponse findById(Long id);

    Page<ProductionOrderResponse> findAll(Pageable pageable, StatutCommandeTextile statut, String search);

    Page<ProductionOrderResponse> findPendingShipments(Pageable pageable);

    ProductionOrderResponse update(Long id, UpdateProductionOrderRequest request);

    void delete(Long id);

    void deleteLine(Long orderId, Long ligneId);

    OrderLineResponse addLine(Long orderId, AddOrderLineRequest request);

    OrderLineResponse updateLine(Long orderId, Long ligneId, UpdateOrderLineRequest request);

    Page<ProductionOrderResponse> findDelayed(Pageable pageable);

    Page<ProductionOrderResponse> findAtRiskOrders(Pageable pageable);

    DeliveryOrderStatusResponse getDeliveryStatus(Long commandeTextileId);
}
