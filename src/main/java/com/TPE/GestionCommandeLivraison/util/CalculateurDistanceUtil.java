package com.TPE.GestionCommandeLivraison.util;

import com.TPE.GestionCommandeLivraison.entity.Adresse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Composant utilitaire calculant la distance en kilomètres entre deux adresses
 * par la formule de Haversine basée sur leurs coordonnées géographiques (latitude, longitude).
 */
@Component
public class CalculateurDistanceUtil {

    private static final double RAYON_TERRE_KM = 6371.0;
    private static final double DISTANCE_DEFAUT_KM = 10.0;

    /**
     * Calcule la distance en kilomètres entre une adresse de départ et une adresse d'arrivée.
     * Si les coordonnées ne sont pas valides (0.0, 0.0), retourne une distance estimée.
     *
     * @param depart  l'adresse de départ
     * @param arrivee l'adresse d'arrivée
     * @return la distance arrondie à 2 décimales
     */
    public double calculerDistanceEnKilometres(Adresse depart, Adresse arrivee) {
        if (depart == null || arrivee == null) {
            return DISTANCE_DEFAUT_KM;
        }

        double lat1 = depart.getLatitude();
        double lon1 = depart.getLongitude();
        double lat2 = arrivee.getLatitude();
        double lon2 = arrivee.getLongitude();

        // Si les coordonnées ne sont pas renseignées (0,0), utiliser une estimation par code postal
        if ((lat1 == 0.0 && lon1 == 0.0) || (lat2 == 0.0 && lon2 == 0.0)) {
            return estimerDistanceParCodePostal(depart.getCodePostal(), arrivee.getCodePostal());
        }

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = RAYON_TERRE_KM * c;

        if (distance < 0.1) {
            distance = 1.0;
        }

        return BigDecimal.valueOf(distance)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private double estimerDistanceParCodePostal(String cp1, String cp2) {
        if (cp1 == null || cp2 == null || cp1.trim().equalsIgnoreCase(cp2.trim())) {
            return 3.0; // Même code postal
        }
        if (cp1.length() >= 2 && cp2.length() >= 2 && cp1.substring(0, 2).equals(cp2.substring(0, 2))) {
            return 8.0; // Même département
        }
        return 15.0; // Départements différents
    }
}
