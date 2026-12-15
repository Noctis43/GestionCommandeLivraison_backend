package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.StatutEtape;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductionStepResponse {

    private Long commandeId;
    private TypeEtape type;
    private int ordre;
    private StatutEtape statut;
    private LocalDate dateDebut;
    private LocalDate dateFinPrevue;
    private LocalDate dateFinReelle;
    private String responsableNom;
}
