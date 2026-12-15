package com.TPE.GestionCommandeLivraison.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReferenceDataResponse {

    private List<String> typesProduit;
    private List<String> typesClient;
    private List<String> rolesUtilisateur;
    private List<String> statutsLivreur;
    private List<String> typesVehicule;
    private List<String> statutsCommande;
    private List<String> prioritesCommande;
    private List<String> statutsCommandeTextile;
    private List<String> prioritesProduction;
    private List<String> typesEtape;
    private List<String> statutsAffectation;
    private List<String> statutsIncident;
    private List<String> typesIncident;
    private List<String> actionsResolutionIncident;
    private List<String> canauxNotification;
    private List<String> resultatsControle;
}
