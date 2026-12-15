package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.DelivererResponse;
import com.TPE.GestionCommandeLivraison.entity.Livreur;
import org.springframework.stereotype.Component;

@Component
public class DelivererMapper {

    public DelivererResponse toResponse(Livreur entity) {
        if (entity == null) {
            return null;
        }

        String immatriculation = entity.getVehicule() != null ? entity.getVehicule().getImmatriculation() : null;
        Long vehiculeId = entity.getVehicule() != null ? entity.getVehicule().getId() : null;
        Long zoneId = entity.getZone() != null ? entity.getZone().getId() : null;
        String zoneNom = entity.getZone() != null ? entity.getZone().getNom() : null;

        return DelivererResponse.builder()
                .id(entity.getId())
                .nom(entity.getNom())
                .prenom(entity.getPrenom())
                .email(entity.getEmail())
                .telephone(entity.getTelephone())
                .numeroPermis(entity.getNumeroPermis())
                .statut(entity.getStatut())
                .capaciteMaximale(entity.getCapaciteMaximale())
                .capaciteRestante(entity.getCapaciteRestante())
                .noteMoyenne(entity.getNoteMoyenne())
                .nombreLivraisonsEffectuees(entity.getNombreLivraisonsEffectuees())
                .vehiculeImmatriculation(immatriculation)
                .vehiculeId(vehiculeId)
                .zoneId(zoneId)
                .zoneNom(zoneNom)
                .actif(entity.isActif())
                .build();
    }
}
