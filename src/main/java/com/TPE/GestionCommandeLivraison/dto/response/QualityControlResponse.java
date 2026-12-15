package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.ResultatControle;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QualityControlResponse {

    private Long id;
    private ResultatControle resultat;
    private LocalDate dateControle;
    private String commentaire;
    private String commandeTextileNumero;
    private Long commandeTextileId;
}
