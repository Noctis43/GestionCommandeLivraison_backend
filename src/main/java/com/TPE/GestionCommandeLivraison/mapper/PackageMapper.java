package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.PackageResponse;
import com.TPE.GestionCommandeLivraison.entity.Colis;
import org.springframework.stereotype.Component;

@Component
public class PackageMapper {

    public PackageResponse toResponse(Colis colis) {
        if (colis == null) {
            return null;
        }

        return PackageResponse.builder()
                .id(colis.getId())
                .reference(colis.getReference())
                .description(colis.getDescription())
                .poids(colis.getPoids())
                .volume(colis.getVolume())
                .fragile(colis.isFragile())
                .build();
    }
}
