package com.TPE.GestionCommandeLivraison.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShipRequest {

    @NotBlank(message = "L'adresse de livraison est obligatoire.")
    private String adresseLivraison;

    private String transporteur;

    private String modeLivraison;
}
