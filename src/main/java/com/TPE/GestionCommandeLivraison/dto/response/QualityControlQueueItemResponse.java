package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.Priorite;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QualityControlQueueItemResponse {

    private Long commandeTextileId;
    private String numero;
    private String clientNom;
    private Priorite priorite;
    private LocalDate dateFinFinition;
}
