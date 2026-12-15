package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.CreateOrderRequest;
import com.TPE.GestionCommandeLivraison.dto.response.CreateOrderResponse;

public interface OrderRoutingService {

    CreateOrderResponse createOrder(Long clientId, CreateOrderRequest request);
}
