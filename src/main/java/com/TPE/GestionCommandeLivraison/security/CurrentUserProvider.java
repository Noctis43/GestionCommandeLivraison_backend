package com.TPE.GestionCommandeLivraison.security;

import com.TPE.GestionCommandeLivraison.entity.Client;
import com.TPE.GestionCommandeLivraison.entity.Livreur;
import com.TPE.GestionCommandeLivraison.entity.Utilisateur;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurrentUserProvider {

    private final UtilisateurRepository utilisateurRepository;

    public String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Utilisateur non authentifié");
        }
        return authentication.getName();
    }

    public Utilisateur getCurrentUser() {
        String email = getCurrentUserEmail();
        return utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'email : " + email));
    }

    public Long getCurrentClientId() {
        Utilisateur user = getCurrentUser();
        if (user instanceof Client client) {
            return client.getId();
        }
        return null;
    }

    public Long getCurrentDelivererId() {
        Utilisateur user = getCurrentUser();
        if (user instanceof Livreur livreur) {
            return livreur.getId();
        }
        return null;
    }

    public void checkClientOwnership(Long targetClientId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return; // L'administrateur a tous les accès
        }

        Long currentClientId = getCurrentClientId();
        if (currentClientId == null || !currentClientId.equals(targetClientId)) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à accéder aux données d'un autre client.");
        }
    }

    public void checkDelivererOwnership(Long targetDelivererId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities().stream().anyMatch(a ->
                a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_RESPONSABLE_LIVRAISON"))) {
            return;
        }

        Long currentDelivererId = getCurrentDelivererId();
        if (currentDelivererId == null || !currentDelivererId.equals(targetDelivererId)) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à accéder ou modifier les données d'un autre livreur.");
        }
    }
}
