package com.TPE.GestionCommandeLivraison.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ZoneResponse {

    private Long id;
    private String nom;
    private String description;
    private double coefficientTarif;
    @Builder.Default
    private List<String> codesPostaux = new ArrayList<>();
}
