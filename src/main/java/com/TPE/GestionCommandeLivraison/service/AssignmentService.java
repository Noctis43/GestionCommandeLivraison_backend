package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.response.AssignmentCandidateResponse;
import com.TPE.GestionCommandeLivraison.dto.response.AssignmentResponse;
import com.TPE.GestionCommandeLivraison.enumeration.StatutAffectation;

import java.util.List;

public interface AssignmentService {

    List<AssignmentCandidateResponse> findCandidates(Long deliveryOrderId);

    AssignmentResponse proposeAutomatic(Long deliveryOrderId);

    AssignmentResponse assignManually(Long deliveryOrderId, Long delivererId);

    AssignmentResponse confirm(Long assignmentId);

    AssignmentResponse refuse(Long assignmentId, String commentaire);

    List<AssignmentResponse> findByDeliverer(Long delivererId);

    List<AssignmentResponse> findMyAssignments(Long delivererId, StatutAffectation statutFiltre);
}
