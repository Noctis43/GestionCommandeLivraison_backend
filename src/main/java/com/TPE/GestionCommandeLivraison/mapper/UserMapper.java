package com.TPE.GestionCommandeLivraison.mapper;

import com.TPE.GestionCommandeLivraison.dto.response.UserResponse;
import com.TPE.GestionCommandeLivraison.entity.*;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(Utilisateur u) {
        if (u == null) {
            return null;
        }

        UserResponse.UserResponseBuilder builder = UserResponse.builder()
                .id(u.getId())
                .nom(u.getNom())
                .prenom(u.getPrenom())
                .email(u.getEmail())
                .telephone(u.getTelephone())
                .dateCreation(u.getDateCreation())
                .actif(u.isActif());

        if (u instanceof Administrateur admin) {
            builder.typeUtilisateur("ADMINISTRATEUR")
                   .niveauAcces(admin.getNiveauAcces());
        } else if (u instanceof Client client) {
            builder.typeUtilisateur("CLIENT")
                   .typeClient(client.getType())
                   .raisonSociale(client.getRaisonSociale())
                   .adresseFacturation(client.getAdresseFacturation());
        } else if (u instanceof Livreur livreur) {
            builder.typeUtilisateur("LIVREUR")
                   .numeroPermis(livreur.getNumeroPermis())
                   .statutLivreur(livreur.getStatut())
                   .capaciteMaximale(livreur.getCapaciteMaximale())
                   .capaciteRestante(livreur.getCapaciteRestante())
                   .noteMoyenne(livreur.getNoteMoyenne())
                   .nombreLivraisonsEffectuees(livreur.getNombreLivraisonsEffectuees());

            if (livreur.getZone() != null) {
                builder.zoneId(livreur.getZone().getId())
                       .zoneNom(livreur.getZone().getNom());
            }
        } else if (u instanceof UtilisateurTextile textile) {
            builder.typeUtilisateur("UTILISATEUR_TEXTILE")
                   .roleUtilisateur(textile.getRole());
        } else {
            builder.typeUtilisateur("UTILISATEUR");
        }

        return builder.build();
    }
}
