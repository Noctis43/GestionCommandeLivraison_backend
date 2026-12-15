package com.TPE.GestionCommandeLivraison.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderLineItemRequest {

    @NotNull(message = "L'ID du produit est obligatoire")
    private Long produitId;

    @Positive(message = "La quantité doit être supérieure à 0")
    private int quantite;

    private String taille;

    private String couleur;
}
