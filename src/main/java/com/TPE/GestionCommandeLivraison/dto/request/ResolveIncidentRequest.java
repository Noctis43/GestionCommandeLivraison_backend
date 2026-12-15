package com.TPE.GestionCommandeLivraison.dto.request;

import com.TPE.GestionCommandeLivraison.enumeration.ActionResolutionIncident;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResolveIncidentRequest {

    @NotBlank(message = "La résolution est obligatoire.")
    private String resolution;

    private ActionResolutionIncident actionResolution;
}
