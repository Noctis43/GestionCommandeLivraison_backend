package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.PricingGridResponse;
import com.TPE.GestionCommandeLivraison.entity.GrilleTarifaire;
import org.springframework.stereotype.Component;

@Component
public class PricingGridMapper {

    public PricingGridResponse toResponse(GrilleTarifaire g) {
        if (g == null) {
            return null;
        }

        PricingGridResponse.PricingGridResponseBuilder builder = PricingGridResponse.builder()
                .id(g.getId())
                .prixBase(g.getPrixBase())
                .prixParKm(g.getPrixParKm())
                .prixParKg(g.getPrixParKg())
                .prixParM3(g.getPrixParM3())
                .majorationPrioriteBasse(g.getMajorationPrioriteBasse())
                .majorationPrioriteNormale(g.getMajorationPrioriteNormale())
                .majorationPrioriteHaute(g.getMajorationPrioriteHaute())
                .majorationPrioriteUrgente(g.getMajorationPrioriteUrgente())
                .dateEffective(g.getDateEffective())
                .active(g.isActive());

        if (g.getAdministrateur() != null) {
            builder.administrateurId(g.getAdministrateur().getId())
                   .administrateurNomComplet(g.getAdministrateur().getPrenom() + " " + g.getAdministrateur().getNom());
        }

        if (g.getZone() != null) {
            builder.zoneId(g.getZone().getId())
                   .zoneNom(g.getZone().getNom());
        }

        return builder.build();
    }
}
