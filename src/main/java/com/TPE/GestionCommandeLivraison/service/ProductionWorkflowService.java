package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.dto.request.RecordStepQuantityRequest;
import com.TPE.GestionCommandeLivraison.dto.response.HistoriqueEtapeResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionStepResponse;
import com.TPE.GestionCommandeLivraison.dto.response.QuantiteEtapeResponse;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;

import java.util.List;

public interface ProductionWorkflowService {

    void demarrerProduction(Long commandeId);

    List<ProductionStepResponse> getSteps(Long commandeId);

    void blockStep(Long commandeId, TypeEtape type, String raison);

    void unblockStep(Long commandeId, TypeEtape type);

    void assignOperatorToStep(Long commandeId, TypeEtape type, Long operatorId);

    List<ProductionStepResponse> getMySteps(Long operateurId);

    void startStep(Long commandeId, TypeEtape type);

    void completeStep(Long commandeId, TypeEtape type);

    void cancelOrder(Long commandeId);

    void reopenStepAfterQualityReject(Long commandeId, TypeEtape targetStep, String motif);

    QuantiteEtapeResponse recordQuantity(Long commandeId, TypeEtape type, RecordStepQuantityRequest request);

    List<HistoriqueEtapeResponse> getStepHistory(Long commandeId, TypeEtape type);

    List<QuantiteEtapeResponse> getStepQuantities(Long commandeId, TypeEtape type);
}
