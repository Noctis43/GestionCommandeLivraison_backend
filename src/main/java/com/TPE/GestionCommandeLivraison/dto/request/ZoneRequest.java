package com.TPE.GestionCommandeLivraison.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ZoneRequest {

    @NotBlank(message = "Le nom de la zone est obligatoire.")
    private String nom;

    private String description;

    @Positive(message = "Le coefficient tarifaire doit être supérieur à zéro.")
    @Builder.Default
    private Double coefficientTarif = 1.0;

    @Builder.Default
    private List<String> codesPostaux = new ArrayList<>();
}
