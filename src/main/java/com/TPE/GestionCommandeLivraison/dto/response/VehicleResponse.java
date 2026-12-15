package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.TypeVehicule;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleResponse {

    private Long id;
    private TypeVehicule type;
    private String immatriculation;
    private String marque;
    private String modele;
    private double capaciteChargeKg;
    private double capaciteVolumeM3;
    private boolean enService;
}
