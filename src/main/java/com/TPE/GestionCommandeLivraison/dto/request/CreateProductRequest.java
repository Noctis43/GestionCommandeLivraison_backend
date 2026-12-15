package com.TPE.GestionCommandeLivraison.dto.request;

import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
public class CreateProductRequest {

    @NotBlank(message = "Le code produit est obligatoire")
    private String code;

    @NotBlank(message = "Le nom du produit est obligatoire")
    private String nom;

    private String description;

    private String categorie;

    private String matiere;

    @NotNull(message = "Le prix unitaire de base est obligatoire")
    @Positive(message = "Le prix unitaire doit être supérieur à zéro")
    private BigDecimal prixUnitaireBase;

    @NotNull(message = "Le type de produit est obligatoire")
    private TypeProduit type;

    @Min(value = 0, message = "La quantité en stock ne peut pas être négative")
    private int quantiteStock;

    @Positive(message = "Le poids unitaire doit être supérieur à zéro")
    @Builder.Default
    private Double poidsUnitaireKg = 0.5;

    @Positive(message = "Le volume unitaire doit être supérieur à zéro")
    @Builder.Default
    private Double volumeUnitaireM3 = 0.01;
}
