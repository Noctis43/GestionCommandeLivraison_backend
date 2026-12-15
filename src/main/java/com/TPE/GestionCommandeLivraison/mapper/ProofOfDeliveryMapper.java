package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.request.ProofOfDeliveryRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ProofOfDeliveryResponse;
import com.TPE.GestionCommandeLivraison.entity.PreuveLivraison;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ProofOfDeliveryMapper {

    public ProofOfDeliveryResponse toResponse(PreuveLivraison entity) {
        if (entity == null) {
            return null;
        }

        Long commandeId = entity.getCommande() != null ? entity.getCommande().getId() : null;

        return ProofOfDeliveryResponse.builder()
                .id(entity.getId())
                .dateHeure(entity.getDateHeure())
                .nomReceptionnaire(entity.getNomReceptionnaire())
                .codeConfirmation(entity.getCodeConfirmation())
                .signatureUrl(entity.getSignatureUrl())
                .commentaire(entity.getCommentaire())
                .estComplete(entity.estComplete())
                .commandeId(commandeId)
                .build();
    }

    public PreuveLivraison toEntity(ProofOfDeliveryRequest request) {
        if (request == null) {
            return null;
        }

        return PreuveLivraison.builder()
                .dateHeure(request.getDateHeure() != null ? request.getDateHeure() : LocalDateTime.now())
                .nomReceptionnaire(request.getNomReceptionnaire())
                .codeConfirmation(request.getCodeConfirmation())
                .signatureUrl(request.getSignatureUrl())
                .commentaire(request.getCommentaire())
                .build();
    }
}
