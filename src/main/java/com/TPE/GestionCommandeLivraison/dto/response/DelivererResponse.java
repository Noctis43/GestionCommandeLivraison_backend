package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DelivererResponse {

    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String numeroPermis;
    private StatutLivreur statut;
    private double capaciteMaximale;
    private double capaciteRestante;
    private double noteMoyenne;
    private int nombreLivraisonsEffectuees;
    private String vehiculeImmatriculation;
    private Long vehiculeId;
    private Long zoneId;
    private String zoneNom;
    private boolean actif;
}
