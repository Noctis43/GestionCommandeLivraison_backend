package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.ShipRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DeliveryOrderResponse;

public interface ShippingBridgeService {

    DeliveryOrderResponse expedier(Long commandeTextileId, ShipRequest request);

    DeliveryOrderResponse getDeliveryOrderForProductionOrder(Long commandeTextileId);

    void confirmerReception(Long commandeTextileId);
}
