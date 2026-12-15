package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.CreateUserRequest;
import com.TPE.GestionCommandeLivraison.dto.request.UpdateDelivererRequest;
import com.TPE.GestionCommandeLivraison.dto.response.DelivererResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface DelivererService {

    DelivererResponse create(CreateUserRequest request);

    DelivererResponse update(Long id, UpdateDelivererRequest request);

    void delete(Long id);

    Page<DelivererResponse> findAll(Pageable pageable, StatutLivreur statut);

    List<DelivererResponse> findAvailable();

    DelivererResponse updateStatus(Long id, StatutLivreur statut);

    DelivererResponse findById(Long id);

    DelivererResponse getMyStats(Long delivererId);
}
