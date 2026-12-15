package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.entity.Commande;
import com.TPE.GestionCommandeLivraison.entity.HistoriqueStatut;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import com.TPE.GestionCommandeLivraison.exception.InvalidOperationException;
import com.TPE.GestionCommandeLivraison.repository.CommandeRepository;
import com.TPE.GestionCommandeLivraison.repository.HistoriqueStatutRepository;
import com.TPE.GestionCommandeLivraison.service.SuiviStatutCommandeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Implémentation du service de gestion des transitions de statuts des commandes de livraison.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SuiviStatutCommandeServiceImpl implements SuiviStatutCommandeService {

    private final CommandeRepository commandeRepository;
    private final HistoriqueStatutRepository historiqueStatutRepository;

    @Override
    @Transactional
    public Commande changerStatut(Commande commande, StatutCommande statutCible, String acteur, String commentaire) {
        if (commande == null) {
            throw new InvalidOperationException("La commande ne peut pas être nulle pour un changement de statut.");
        }

        StatutCommande statutActuel = commande.getStatut();

        if (statutActuel == statutCible) {
            log.info("La commande {} est déjà au statut {}", commande.getNumero(), statutCible);
            return commande;
        }

        if (!statutActuel.peutPasserA(statutCible)) {
            throw new InvalidOperationException(
                    String.format("Transition de statut impossible pour la commande %s : passage de %s à %s non autorisé.",
                            commande.getNumero(), statutActuel, statutCible)
            );
        }

        commande.setStatut(statutCible);

        HistoriqueStatut historique = HistoriqueStatut.builder()
                .commande(commande)
                .statutPrecedent(statutActuel)
                .nouveauStatut(statutCible)
                .dateChangement(LocalDateTime.now())
                .acteur(acteur != null ? acteur : "SYSTEME")
                .commentaire(commentaire != null ? commentaire : "Changement de statut vers " + statutCible)
                .build();

        historiqueStatutRepository.save(historique);
        if (commande.getHistoriqueStatuts() != null) {
            commande.getHistoriqueStatuts().add(historique);
        }

        log.info("Commande {} : passage de statut {} -> {} par {}", commande.getNumero(), statutActuel, statutCible, acteur);

        return commandeRepository.save(commande);
    }
}
