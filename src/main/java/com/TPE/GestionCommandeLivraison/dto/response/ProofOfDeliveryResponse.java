package com.TPE.GestionCommandeLivraison.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProofOfDeliveryResponse {

    private Long id;
    private LocalDateTime dateHeure;
    private String nomReceptionnaire;
    private String codeConfirmation;
    private String signatureUrl;
    private String commentaire;
    private boolean estComplete;
    private Long commandeId;
}
