package com.TPE.GestionCommandeLivraison.dto.request;

import com.TPE.GestionCommandeLivraison.enumeration.TypeVehicule;
import jakarta.validation.constraints.NotBlank;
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
public class VehicleRequest {

    @NotNull(message = "Le type de véhicule est obligatoire.")
    private TypeVehicule type;

    @NotBlank(message = "L'immatriculation est obligatoire.")
    private String immatriculation;

    @NotBlank(message = "La marque est obligatoire.")
    private String marque;

    @NotBlank(message = "Le modèle est obligatoire.")
    private String modele;

    @Positive(message = "La capacité de charge doit être strictement positive.")
    private double capaciteChargeKg;

    @Positive(message = "La capacité en volume doit être strictement positive.")
    private double capaciteVolumeM3;

    @Builder.Default
    private boolean enService = true;
}
