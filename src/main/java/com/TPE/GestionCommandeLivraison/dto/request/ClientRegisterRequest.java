package com.TPE.GestionCommandeLivraison.dto.request;

import com.TPE.GestionCommandeLivraison.enumeration.TypeClient;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientRegisterRequest {

    @NotBlank(message = "Le nom est obligatoire.")
    private String nom;

    @NotBlank(message = "Le prénom est obligatoire.")
    private String prenom;

    @NotBlank(message = "L'email est obligatoire.")
    @Email(message = "Veuillez saisir une adresse email valide.")
    private String email;

    @NotBlank(message = "Le mot de passe est obligatoire.")
    private String motDePasse;

    @NotBlank(message = "Le téléphone est obligatoire.")
    private String telephone;

    @Builder.Default
    private TypeClient type = TypeClient.PARTICULIER;

    private String raisonSociale;

    private String adresseFacturation;
}
