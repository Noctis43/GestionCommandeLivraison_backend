package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private Long id;
    private String code;
    private String nom;
    private String description;
    private String categorie;
    private String matiere;
    private BigDecimal prixUnitaireBase;
    private TypeProduit type;
    private int quantiteStock;
    private Double poidsUnitaireKg;
    private Double volumeUnitaireM3;
    private boolean disponibleImmediatement;
}
