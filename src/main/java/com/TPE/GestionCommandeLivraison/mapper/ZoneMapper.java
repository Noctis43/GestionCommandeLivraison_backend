package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.ZoneResponse;
import com.TPE.GestionCommandeLivraison.entity.Zone;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class ZoneMapper {

    public ZoneResponse toResponse(Zone entity) {
        if (entity == null) {
            return null;
        }

        return ZoneResponse.builder()
                .id(entity.getId())
                .nom(entity.getNom())
                .description(entity.getDescription())
                .coefficientTarif(entity.getCoefficientTarif() > 0 ? entity.getCoefficientTarif() : 1.0)
                .codesPostaux(entity.getCodesPostaux() != null ? new ArrayList<>(entity.getCodesPostaux()) : new ArrayList<>())
                .build();
    }
}
