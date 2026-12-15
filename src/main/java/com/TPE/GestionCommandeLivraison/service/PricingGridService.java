package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.PricingGridRequest;
import com.TPE.GestionCommandeLivraison.dto.response.PricingGridResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PricingGridService {

    PricingGridResponse create(PricingGridRequest request);

    PricingGridResponse update(Long id, PricingGridRequest request);

    PricingGridResponse activate(Long id);

    Page<PricingGridResponse> findAll(Pageable pageable);

    PricingGridResponse findById(Long id);

    PricingGridResponse findActiveForZone(Long zoneId);

    void delete(Long id);
}
