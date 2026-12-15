package com.TPE.GestionCommandeLivraison.controller.rest;

/**
 * Expressions d'autorisation partagées par les contrôleurs REST.
 * Elles reprennent les rôles exigés par les contrôleurs web correspondants,
 * l'administrateur étant systématiquement autorisé.
 */
final class ApiRoles {

    static final String ADMIN = "hasRole('ADMIN')";
    static final String CLIENT = "hasRole('CLIENT')";
    static final String CLIENT_OR_ADMIN = "hasAnyRole('CLIENT','ADMIN')";
    static final String COMMERCIAL = "hasRole('COMMERCIAL')";
    static final String COMMERCIAL_OR_ADMIN = "hasAnyRole('COMMERCIAL','ADMIN')";

    static final String PRODUCTION_MANAGER = "hasAnyRole('RESPONSABLE_PRODUCTION','ADMIN')";
    static final String PRODUCTION_ORDER_READ = "hasAnyRole('RESPONSABLE_PRODUCTION','RESPONSABLE_LIVRAISON','COMMERCIAL','OPERATEUR','CONTROLEUR_QUALITE','ADMIN')";
    static final String PRODUCTION_STEPS_READ = "hasAnyRole('RESPONSABLE_PRODUCTION','OPERATEUR','ADMIN')";
    static final String OPERATOR = "hasRole('OPERATEUR')";
    static final String OPERATOR_OR_ADMIN = "hasAnyRole('OPERATEUR','ADMIN')";
    static final String QUALITY_CONTROLLER = "hasAnyRole('CONTROLEUR_QUALITE','ADMIN')";

    static final String DELIVERY_MANAGER = "hasAnyRole('RESPONSABLE_LIVRAISON','ADMIN')";
    static final String DELIVERY_OR_PRODUCTION_MANAGER = "hasAnyRole('RESPONSABLE_LIVRAISON','RESPONSABLE_PRODUCTION','ADMIN')";
    static final String DELIVERER = "hasRole('LIVREUR')";
    static final String DELIVERER_OR_DELIVERY_MANAGER = "hasAnyRole('LIVREUR','RESPONSABLE_LIVRAISON','ADMIN')";
    static final String DELIVERY_ORDER_READ = "hasAnyRole('CLIENT','LIVREUR','RESPONSABLE_LIVRAISON','ADMIN')";

    private ApiRoles() {
    }
}
