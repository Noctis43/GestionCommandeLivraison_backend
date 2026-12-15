package com.TPE.GestionCommandeLivraison.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ColisRequest {

    @NotBlank(message = "La référence est obligatoire.")
    private String reference;

    private String description;

    @Positive(message = "Le poids doit être strictement positif.")
    private double poids;

    @Positive(message = "Le volume doit être strictement positif.")
    private double volume;

    private boolean fragile;

    private Long produitId;

    private Long ligneCommandeId;
}
