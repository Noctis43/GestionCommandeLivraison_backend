package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.ReportIncidentRequest;
import com.TPE.GestionCommandeLivraison.dto.request.ResolveIncidentRequest;
import com.TPE.GestionCommandeLivraison.dto.response.IncidentResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutIncident;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IncidentService {

    IncidentResponse report(Long deliveryOrderId, Long livreurId, ReportIncidentRequest request);

    IncidentResponse takeInCharge(Long id);

    IncidentResponse resolve(Long id, ResolveIncidentRequest request);

    IncidentResponse close(Long id);

    Page<IncidentResponse> findAll(Pageable pageable, StatutIncident statut);

    IncidentResponse findById(Long id);

    List<IncidentResponse> findByCommandeId(Long commandeId);

    List<IncidentResponse> findByLivreurId(Long livreurId);
}
