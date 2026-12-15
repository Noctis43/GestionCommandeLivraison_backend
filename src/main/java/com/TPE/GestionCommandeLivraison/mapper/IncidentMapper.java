package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.IncidentResponse;
import com.TPE.GestionCommandeLivraison.entity.Incident;
import org.springframework.stereotype.Component;

@Component
public class IncidentMapper {

    public IncidentResponse toResponse(Incident entity) {
        if (entity == null) {
            return null;
        }

        Long commandeId = entity.getCommande() != null ? entity.getCommande().getId() : null;
        String commandeNumero = entity.getCommande() != null ? entity.getCommande().getNumero() : null;
        Long livreurId = entity.getLivreur() != null ? entity.getLivreur().getId() : null;
        String livreurNom = entity.getLivreur() != null ? entity.getLivreur().getPrenom() + " " + entity.getLivreur().getNom() : null;

        return IncidentResponse.builder()
                .id(entity.getId())
                .type(entity.getType())
                .date(entity.getDate())
                .description(entity.getDescription())
                .statut(entity.getStatut())
                .actionResolution(entity.getActionResolution())
                .resolution(entity.getResolution())
                .dateResolution(entity.getDateResolution())
                .commandeId(commandeId)
                .commandeNumero(commandeNumero)
                .livreurId(livreurId)
                .livreurNom(livreurNom)
                .build();
    }
}
