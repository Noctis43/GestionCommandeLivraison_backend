package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.NotifyClientRequest;
import com.TPE.GestionCommandeLivraison.dto.response.NotifyClientResponse;

public interface NotifyClientService {

    NotifyClientResponse notify(Long deliveryOrderId, NotifyClientRequest request);
}
