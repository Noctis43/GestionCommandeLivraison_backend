package com.TPE.GestionCommandeLivraison.dto.request;

import com.TPE.GestionCommandeLivraison.enumeration.TypeIncident;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportIncidentRequest {

    @NotNull(message = "Le type d'incident est obligatoire.")
    private TypeIncident type;

    @NotBlank(message = "La description est obligatoire.")
    private String description;
}
