package com.TPE.GestionCommandeLivraison.dto.request;

import com.TPE.GestionCommandeLivraison.enumeration.RoleUtilisateur;
import com.TPE.GestionCommandeLivraison.enumeration.TypeClient;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserRequest {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    private String motDePasse;

    @NotBlank(message = "Le téléphone est obligatoire")
    private String telephone;

    @NotBlank(message = "Le type d'utilisateur est obligatoire")
    private String typeUtilisateur; // CLIENT, ADMINISTRATEUR, LIVREUR, UTILISATEUR_TEXTILE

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
    private Long vehiculeId;

    // Spécifique Administrateur
    private String niveauAcces;
}
