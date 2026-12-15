package com.TPE.GestionCommandeLivraison.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignOperatorRequest {

    @NotNull(message = "L'identifiant de l'opérateur est obligatoire.")
    private Long operatorId;
}
