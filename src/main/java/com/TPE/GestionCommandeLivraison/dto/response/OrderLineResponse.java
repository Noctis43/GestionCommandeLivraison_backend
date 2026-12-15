package com.TPE.GestionCommandeLivraison.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderLineResponse {

    private Long id;
    private Long produitId;
    private String produitNom;
    private int quantiteCommandee;
    private String taille;
    private String couleur;
    private BigDecimal prixUnitaire;
    private int quantiteProduite;
}
