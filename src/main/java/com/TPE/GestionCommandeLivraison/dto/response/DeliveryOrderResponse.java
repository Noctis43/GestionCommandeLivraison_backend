package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.PrioriteCommande;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeliveryOrderResponse {

    private Long id;
    private String numero;
    private StatutCommande statut;
    private PrioriteCommande priorite;
    private LocalDateTime dateCreation;
    private LocalDateTime datePrevue;
    private double prix;
    private double poidsTotal;
    private double volumeTotal;
    private double distanceKm;
    private String codeConfirmation;
    private String referenceSignature;

    private Long clientId;
    private Long adresseLivraisonId;
    private String adresseLivraisonComplete;
    private Long zoneId;
    private String zoneNom;

    @Builder.Default
    private List<PackageResponse> colis = new ArrayList<>();
}
