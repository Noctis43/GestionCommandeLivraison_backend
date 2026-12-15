package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.response.QualityControlQueueItemResponse;
import com.TPE.GestionCommandeLivraison.dto.response.QualityControlResponse;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface QualityControlService {

    QualityControlResponse create(Long commandeId);

    QualityControlResponse validate(Long commandeId);

    QualityControlResponse reject(Long commandeId, String motif);

    QualityControlResponse rejectWithReprise(Long commandeId, String motif, TypeEtape etapeReprise);

    QualityControlResponse findByCommandeId(Long commandeId);

    Page<QualityControlQueueItemResponse> findQueue(Pageable pageable);
}
