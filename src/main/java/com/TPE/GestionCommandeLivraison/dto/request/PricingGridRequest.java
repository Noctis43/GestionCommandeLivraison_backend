package com.TPE.GestionCommandeLivraison.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricingGridRequest {

    @NotNull(message = "Le prix de base est obligatoire")
    @PositiveOrZero(message = "Le prix de base doit être positif ou nul")
    private Double prixBase;

    @NotNull(message = "Le prix par km est obligatoire")
    @PositiveOrZero(message = "Le prix par km doit être positif ou nul")
    private Double prixParKm;

    @NotNull(message = "Le prix par kg est obligatoire")
    @PositiveOrZero(message = "Le prix par kg doit être positif ou nul")
    private Double prixParKg;

    @NotNull(message = "Le prix par m3 est obligatoire")
    @PositiveOrZero(message = "Le prix par m3 doit être positif ou nul")
    private Double prixParM3;

    @Builder.Default
    private Double majorationPrioriteBasse = 0.0;

    @Builder.Default
    private Double majorationPrioriteNormale = 0.0;

    @NotNull(message = "La majoration pour priorité haute est obligatoire")
    @PositiveOrZero(message = "La majoration doit être positive ou nulle")
    private Double majorationPrioriteHaute;

    @NotNull(message = "La majoration pour priorité urgente est obligatoire")
    @PositiveOrZero(message = "La majoration doit être positive ou nulle")
    private Double majorationPrioriteUrgente;

    @NotNull(message = "La date effective est obligatoire")
    private LocalDateTime dateEffective;

    private Long zoneId;

    private boolean active;
}
