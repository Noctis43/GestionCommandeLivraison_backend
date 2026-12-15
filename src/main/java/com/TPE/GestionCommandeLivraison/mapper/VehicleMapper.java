package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.VehicleResponse;
import com.TPE.GestionCommandeLivraison.entity.Vehicule;
import org.springframework.stereotype.Component;

@Component
public class VehicleMapper {

    public VehicleResponse toResponse(Vehicule entity) {
        if (entity == null) {
            return null;
        }

        return VehicleResponse.builder()
                .id(entity.getId())
                .type(entity.getType())
                .immatriculation(entity.getImmatriculation())
                .marque(entity.getMarque())
                .modele(entity.getModele())
                .capaciteChargeKg(entity.getCapaciteChargeKg())
                .capaciteVolumeM3(entity.getCapaciteVolumeM3())
                .enService(entity.isEnService())
                .build();
    }
}
