package com.TPE.GestionCommandeLivraison.dto.request;

import com.TPE.GestionCommandeLivraison.enumeration.RoleUtilisateur;
import com.TPE.GestionCommandeLivraison.enumeration.TypeClient;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateUserRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "Le téléphone est obligatoire")
    private String telephone;

    private String motDePasse; // Optionnel lors de la mise à jour

    private Boolean actif;

    // Spécifique UtilisateurTextile
    private RoleUtilisateur roleUtilisateur;

    // Spécifique Client
    private TypeClient typeClient;
    private String raisonSociale;
    private String adresseFacturation;

    // Spécifique Livreur
    private String numeroPermis;
    private Double capaciteMaximale;
    private Long zoneId;

    // Spécifique Administrateur
    private String niveauAcces;
}
