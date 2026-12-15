package com.TPE.GestionCommandeLivraison.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProofOfDeliveryRequest {

    private LocalDateTime dateHeure;

    @NotBlank(message = "Le nom du réceptionnaire est obligatoire.")
    private String nomReceptionnaire;

    @NotBlank(message = "Le code de confirmation est obligatoire.")
    private String codeConfirmation;

    private String signatureUrl;

    private String commentaire;
}
