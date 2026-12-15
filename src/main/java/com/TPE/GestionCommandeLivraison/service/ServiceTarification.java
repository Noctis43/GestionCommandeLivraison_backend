package com.TPE.GestionCommandeLivraison.service;

import com.TPE.GestionCommandeLivraison.entity.Commande;
import com.TPE.GestionCommandeLivraison.entity.GrilleTarifaire;

/**
 * Service de tarification unifié calculant le coût de transport pour les commandes de livraison
 * en fonction de la distance, du poids, du volume, de la priorité et du coefficient de la zone.
 */
public interface ServiceTarification {

    /**
     * Calcule le montant du transport pour une commande donnée.
     *
     * @param commande la commande concernée
     * @return le prix de transport calculé en euros (arrondi à 2 décimales)
     */
    double calculerPrixTransport(Commande commande);

    /**
     * Obtient la grille tarifaire active applicable (grille active de la zone si renseignée, sinon grille active globale).
     *
     * @param zoneId l'identifiant de la zone (peut être null)
     * @return la grille tarifaire active
     */
    GrilleTarifaire obtenirGrilleApplicable(Long zoneId);
}
