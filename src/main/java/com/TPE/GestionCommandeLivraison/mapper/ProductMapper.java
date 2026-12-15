package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.ProductResponse;
import com.TPE.GestionCommandeLivraison.entity.Produit;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Produit p) {
        if (p == null) {
            return null;
        }

        return ProductResponse.builder()
                .id(p.getId())
                .code(p.getCode())
                .nom(p.getNom())
                .description(p.getDescription())
                .categorie(p.getCategorie())
                .matiere(p.getMatiere())
                .prixUnitaireBase(p.getPrixUnitaireBase())
                .type(p.getType())
                .quantiteStock(p.getQuantiteStock())
                .poidsUnitaireKg(p.getPoidsUnitaireKg() != null ? p.getPoidsUnitaireKg() : 0.5)
                .volumeUnitaireM3(p.getVolumeUnitaireM3() != null ? p.getVolumeUnitaireM3() : 0.01)
                .disponibleImmediatement(p.estDisponibleImmediatement())
                .build();
    }
}
