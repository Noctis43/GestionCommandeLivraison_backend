package com.TPE.GestionCommandeLivraison.security;

import com.TPE.GestionCommandeLivraison.entity.*;
import com.TPE.GestionCommandeLivraison.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur u = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec l'email : " + email));

        List<GrantedAuthority> authorities = buildAuthorities(u);

        return org.springframework.security.core.userdetails.User
                .withUsername(u.getEmail())
                .password(u.getMotDePasse())
                .authorities(authorities)
                .disabled(!u.isActif())
                .build();
    }

    protected List<GrantedAuthority> buildAuthorities(Utilisateur u) {
        List<GrantedAuthority> authorities = new ArrayList<>();

        if (u instanceof Administrateur) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        } else if (u instanceof Client) {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
            authorities.add(new SimpleGrantedAuthority("ROLE_CLIENT"));
        } else if (u instanceof Livreur) {
            authorities.add(new SimpleGrantedAuthority("ROLE_LIVREUR"));
        } else if (u instanceof UtilisateurTextile textile) {
            if (textile.getRole() != null) {
                switch (textile.getRole()) {
                    case ADMIN -> authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                    case COMMERCIAL -> {
                        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                        authorities.add(new SimpleGrantedAuthority("ROLE_COMMERCIAL"));
                    }
                    case RESPONSABLE_PRODUCTION -> {
                        authorities.add(new SimpleGrantedAuthority("ROLE_MANAGER"));
                        authorities.add(new SimpleGrantedAuthority("ROLE_RESPONSABLE_PRODUCTION"));
                    }
                    case RESPONSABLE_LIVRAISON -> {
                        authorities.add(new SimpleGrantedAuthority("ROLE_MANAGER"));
                        authorities.add(new SimpleGrantedAuthority("ROLE_RESPONSABLE_LIVRAISON"));
                    }
                    case OPERATEUR -> {
                        authorities.add(new SimpleGrantedAuthority("ROLE_OPERATOR"));
                        authorities.add(new SimpleGrantedAuthority("ROLE_OPERATEUR"));
                    }
                    case CONTROLEUR_QUALITE -> {
                        authorities.add(new SimpleGrantedAuthority("ROLE_OPERATOR"));
                        authorities.add(new SimpleGrantedAuthority("ROLE_CONTROLEUR_QUALITE"));
                    }
                }
            } else {
                authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
            }
        } else {
            authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
        }

        return authorities;
    }
}
