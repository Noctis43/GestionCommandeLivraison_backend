package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.ActionResolutionIncident;
import com.TPE.GestionCommandeLivraison.enumeration.StatutIncident;
import com.TPE.GestionCommandeLivraison.enumeration.TypeIncident;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IncidentResponse {

    private Long id;
    private TypeIncident type;
    private LocalDateTime date;
    private String description;
    private StatutIncident statut;
    private ActionResolutionIncident actionResolution;
    private String resolution;
    private LocalDateTime dateResolution;
    private Long commandeId;
    private String commandeNumero;
    private Long livreurId;
    private String livreurNom;
}
