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
public class PricingGridResponse {

    private Long id;
    private double prixBase;
    private double prixParKm;
    private double prixParKg;
    private double prixParM3;
    private double majorationPrioriteBasse;
    private double majorationPrioriteNormale;
    private double majorationPrioriteHaute;
    private double majorationPrioriteUrgente;
    private LocalDateTime dateEffective;
    private boolean active;

    private Long administrateurId;
    private String administrateurNomComplet;

    private Long zoneId;
    private String zoneNom;
}
