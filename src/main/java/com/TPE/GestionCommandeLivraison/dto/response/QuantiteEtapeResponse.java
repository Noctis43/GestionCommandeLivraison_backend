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
public class QuantiteEtapeResponse {

    private Long id;
    private int quantiteTraitee;
    private LocalDateTime dateEnregistrement;
    private Long ligneCommandeId;
    private String produitNom;
}
