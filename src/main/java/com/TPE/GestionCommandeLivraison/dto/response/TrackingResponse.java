package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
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
public class TrackingResponse {

    private Long commandeId;
    private String numeroCommande;
    private StatutCommande statutActuel;

    @Builder.Default
    private List<HistoriqueStatutResponse> historique = new ArrayList<>();
}
