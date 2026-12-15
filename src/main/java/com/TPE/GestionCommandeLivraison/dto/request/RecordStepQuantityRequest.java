package com.TPE.GestionCommandeLivraison.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecordStepQuantityRequest {

    @NotNull(message = "La ligne de commande est obligatoire")
    private Long ligneCommandeId;

    @Positive(message = "La quantité traitée doit être supérieure à zéro")
    private int quantiteTraitee;
}
