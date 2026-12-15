package com.TPE.GestionCommandeLivraison.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateDelivererRequest {

    private String numeroPermis;
    private Long vehiculeId;
    private Long zoneId;
    private Double capaciteMaximale;
}
