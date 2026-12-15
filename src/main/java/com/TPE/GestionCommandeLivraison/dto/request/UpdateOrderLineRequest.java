package com.TPE.GestionCommandeLivraison.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateOrderLineRequest {

    @Positive(message = "La quantité commandée doit être strictly positive")
    private int quantiteCommandee;

    private String taille;

    private String couleur;

    @NotNull(message = "Le prix unitaire est obligatoire")
    @Positive(message = "Le prix unitaire doit être supérieur à zéro")
    private BigDecimal prixUnitaire;
}
