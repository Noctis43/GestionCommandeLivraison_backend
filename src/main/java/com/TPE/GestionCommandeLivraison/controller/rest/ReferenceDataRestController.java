package com.TPE.GestionCommandeLivraison.controller.rest;

import com.TPE.GestionCommandeLivraison.dto.response.ReferenceDataResponse;
import com.TPE.GestionCommandeLivraison.enumeration.ActionResolutionIncident;
import com.TPE.GestionCommandeLivraison.enumeration.CanalNotification;
import com.TPE.GestionCommandeLivraison.enumeration.Priorite;
import com.TPE.GestionCommandeLivraison.enumeration.PrioriteCommande;
import com.TPE.GestionCommandeLivraison.enumeration.ResultatControle;
import com.TPE.GestionCommandeLivraison.enumeration.RoleUtilisateur;
import com.TPE.GestionCommandeLivraison.enumeration.StatutAffectation;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import com.TPE.GestionCommandeLivraison.enumeration.StatutIncident;
import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import com.TPE.GestionCommandeLivraison.enumeration.TypeClient;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import com.TPE.GestionCommandeLivraison.enumeration.TypeIncident;
import com.TPE.GestionCommandeLivraison.enumeration.TypeProduit;
import com.TPE.GestionCommandeLivraison.enumeration.TypeVehicule;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/reference-data")
public class ReferenceDataRestController {

    @GetMapping
    public ReferenceDataResponse findAll() {
        return ReferenceDataResponse.builder()
                .typesProduit(names(TypeProduit.values()))
                .typesClient(names(TypeClient.values()))
                .rolesUtilisateur(names(RoleUtilisateur.values()))
                .statutsLivreur(names(StatutLivreur.values()))
                .typesVehicule(names(TypeVehicule.values()))
                .statutsCommande(names(StatutCommande.values()))
                .prioritesCommande(names(PrioriteCommande.values()))
                .statutsCommandeTextile(names(StatutCommandeTextile.values()))
                .prioritesProduction(names(Priorite.values()))
                .typesEtape(names(TypeEtape.values()))
                .statutsAffectation(names(StatutAffectation.values()))
                .statutsIncident(names(StatutIncident.values()))
                .typesIncident(names(TypeIncident.values()))
                .actionsResolutionIncident(names(ActionResolutionIncident.values()))
                .canauxNotification(names(CanalNotification.values()))
                .resultatsControle(names(ResultatControle.values()))
                .build();
    }

    private static List<String> names(Enum<?>[] values) {
        return Arrays.stream(values).map(Enum::name).toList();
    }
}
