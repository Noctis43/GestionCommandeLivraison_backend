package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.ProofOfDeliveryRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ProofOfDeliveryResponse;

public interface ProofOfDeliveryService {

    ProofOfDeliveryResponse findByDeliveryOrderId(Long deliveryOrderId);

    ProofOfDeliveryResponse recordProof(Long deliveryOrderId, Long delivererId, ProofOfDeliveryRequest request);
}
