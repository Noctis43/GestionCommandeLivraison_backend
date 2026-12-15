package com.TPE.GestionCommandeLivraison.enumeration;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Enumération représentant les différents statuts d'une commande de livraison
 * et la matrice de transitions autorisées pour la machine à états.
 */
public enum StatutCommande {
    CREEE,
    ASSIGNEE,
    PRISE_EN_CHARGE,
    EN_TRANSIT,
    LIVREE,
    ANNULEE,
    ECHEC_LIVRAISON,
    RETOURNEE;

    private static final Map<StatutCommande, Set<StatutCommande>> TRANSITIONS_AUTORISEES = Map.of(
            CREEE, EnumSet.of(ASSIGNEE, ANNULEE),
            ASSIGNEE, EnumSet.of(PRISE_EN_CHARGE, CREEE, ECHEC_LIVRAISON, ANNULEE),
            PRISE_EN_CHARGE, EnumSet.of(EN_TRANSIT, ECHEC_LIVRAISON, CREEE, ANNULEE),
            EN_TRANSIT, EnumSet.of(LIVREE, ECHEC_LIVRAISON, CREEE, ANNULEE),
            ECHEC_LIVRAISON, EnumSet.of(ASSIGNEE, RETOURNEE, ANNULEE),
            LIVREE, Collections.emptySet(),
            ANNULEE, Collections.emptySet(),
            RETOURNEE, Collections.emptySet()
    );

    /**
     * Vérifie si la transition depuis le statut courant vers le statut cible est autorisée.
     *
     * @param cible le statut cible visé
     * @return true si la transition est possible, false sinon
     */
    public boolean peutPasserA(StatutCommande cible) {
        if (cible == null) {
            return false;
        }
        Set<StatutCommande> autorises = TRANSITIONS_AUTORISEES.get(this);
        return autorises != null && autorises.contains(cible);
    }

    /**
     * Indique si le statut est un état final (aucun changement possible ultérieurement).
     *
     * @return true pour LIVREE, ANNULEE ou RETOURNEE
     */
    public boolean estFinal() {
        return this == LIVREE || this == ANNULEE || this == RETOURNEE;
    }
}
