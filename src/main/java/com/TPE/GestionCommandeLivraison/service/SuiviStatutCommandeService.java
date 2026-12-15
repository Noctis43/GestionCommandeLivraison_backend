package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.entity.Commande;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;

/**
 * Service dédié au suivi et aux changements de statut des commandes de livraison
 * dans le respect strict de la machine à états métier.
 */
public interface SuiviStatutCommandeService {

    /**
     * Change le statut d'une commande en appliquant les vérifications de la machine à états,
     * génère une entrée d'historique de statut et sauvegarde la commande.
     *
     * @param commande    la commande concernée
     * @param statutCible le nouveau statut visé
     * @param acteur      l'utilisateur ou composant effectuant la modification
     * @param commentaire description ou justification du changement
     * @return la commande mise à jour
     */
    Commande changerStatut(Commande commande, StatutCommande statutCible, String acteur, String commentaire);
}
