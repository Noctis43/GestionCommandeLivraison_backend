package com.TPE.GestionCommandeLivraison.dto.response;

import com.TPE.GestionCommandeLivraison.enumeration.RoleUtilisateur;
import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import com.TPE.GestionCommandeLivraison.enumeration.TypeClient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {

    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private LocalDateTime dateCreation;
    private boolean actif;
    private String typeUtilisateur;

    // Champs UtilisateurTextile
    private RoleUtilisateur roleUtilisateur;

    // Champs Client
    private TypeClient typeClient;
    private String raisonSociale;
    private String adresseFacturation;

    // Champs Livreur
    private String numeroPermis;
    private StatutLivreur statutLivreur;
    private Double capaciteMaximale;
    private Double capaciteRestante;
    private Double noteMoyenne;
    private Integer nombreLivraisonsEffectuees;
    private Long zoneId;
    private String zoneNom;

    // Champs Administrateur
    private String niveauAcces;
}
