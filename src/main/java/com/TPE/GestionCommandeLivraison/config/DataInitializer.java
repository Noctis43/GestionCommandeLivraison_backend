package com.TPE.GestionCommandeLivraison.config;

import com.TPE.GestionCommandeLivraison.entity.Administrateur;
import com.TPE.GestionCommandeLivraison.repository.AdministrateurRepository;
import com.TPE.GestionCommandeLivraison.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final AdministrateurRepository administrateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        String adminEmail = "admin@admin.com";

        if (!utilisateurRepository.existsByEmail(adminEmail)) {
            Administrateur admin = Administrateur.builder()
                    .nom("Admin")
                    .prenom("Systeme")
                    .email(adminEmail)
                    .motDePasse(passwordEncoder.encode("admin123"))
                    .telephone("0600000000")
                    .niveauAcces("SUPER_ADMIN")
                    .actif(true)
                    .build();

            administrateurRepository.save(admin);

            log.info("==================================================================");
            log.info(">>> COMPTE ADMINISTRATEUR PAR DÉFAUT CRÉÉ AVEC SUCCÈS <<<");
            log.info(">>> Email        : {} <<<", adminEmail);
            log.info(">>> Mot de passe : [MASQUÉ] <<<");
            log.info("==================================================================");
        } else {
            log.info(">>> Le compte administrateur ({}) existe déjà dans la base de données. <<<", adminEmail);
        }
    }
}
