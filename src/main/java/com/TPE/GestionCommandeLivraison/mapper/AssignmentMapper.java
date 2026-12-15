package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.AssignmentResponse;
import com.TPE.GestionCommandeLivraison.entity.Affectation;
import org.springframework.stereotype.Component;

@Component
public class AssignmentMapper {

    public AssignmentResponse toResponse(Affectation entity) {
        if (entity == null) {
            return null;
        }

        Long commandeId = entity.getCommande() != null ? entity.getCommande().getId() : null;
        String commandeNumero = entity.getCommande() != null ? entity.getCommande().getNumero() : null;
        Long delivererId = entity.getLivreur() != null ? entity.getLivreur().getId() : null;
        String delivererNom = entity.getLivreur() != null ? entity.getLivreur().getPrenom() + " " + entity.getLivreur().getNom() : null;

        return AssignmentResponse.builder()
                .id(entity.getId())
                .commandeId(commandeId)
                .commandeNumero(commandeNumero)
                .delivererId(delivererId)
                .delivererNom(delivererNom)
                .score(entity.getScore() != 0.0 ? entity.getScore() : null)
                .statut(entity.getStatut())
                .dateAffectation(entity.getDateAffectation())
                .dateReponse(entity.getDateReponse())
                .commentaire(entity.getCommentaire())
                .build();
    }
}
