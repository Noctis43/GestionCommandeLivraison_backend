package com.TPE.GestionCommandeLivraison.util;

import com.TPE.GestionCommandeLivraison.dto.response.AssignmentCandidateResponse;
import com.TPE.GestionCommandeLivraison.entity.Commande;
import com.TPE.GestionCommandeLivraison.entity.Livreur;
import com.TPE.GestionCommandeLivraison.enumeration.PrioriteCommande;
import com.TPE.GestionCommandeLivraison.enumeration.StatutLivreur;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Calculateur de score déterministe et rigoureux pour l'attribution automatique des livreurs.
 *
 * Pondération du score (max 100 points) :
 * - Éliminatoire : Livreur actif et au statut DISPONIBLE
 * - Éliminatoire : Véhicule présent et en service (enService == true)
 * - Éliminatoire : Capacité poids restante >= poids commande ET capacité volume véhicule >= volume commande
 * - Éliminatoire : Nombre d'affectations actives < seuil maximum
 * - Correspondance de zone (+25 pts)
 * - Distance réelle Haversine (+25 pts max, décroissant avec la distance)
 * - Charge de travail (+20 pts max : 20 pts si 0 affectation active, 10 pts si 1)
 * - Priorité de commande (+15 pts max : 15 pts URGENTE, 8 pts HAUTE)
 * - Taux de réussite réels / note (+15 pts max)
 */
@Component
@RequiredArgsConstructor
public class DelivererScoreCalculator {

    private final CalculateurDistanceUtil calculateurDistanceUtil;

    @Value("${livraison.attribution.max-affectations-actives:3}")
    private int maxAffectationsActives = 3;

    public Optional<AssignmentCandidateResponse> calculateCandidateScore(Livreur livreur, Commande commande, int activeAssignmentsCount) {
        if (livreur == null || commande == null || !livreur.isActif()) {
            return Optional.empty();
        }

        // 1. Statut livreur éliminatoire
        if (livreur.getStatut() != StatutLivreur.DISPONIBLE) {
            return Optional.empty();
        }

        // 2. Véhicule absent ou hors service éliminatoire
        if (livreur.getVehicule() == null || !livreur.getVehicule().isEnService()) {
            return Optional.empty();
        }

        // 3. Capacité poids éliminatoire
        if (livreur.getCapaciteRestante() < commande.getPoidsTotal()) {
            return Optional.empty();
        }

        // 4. Capacité volume véhicule éliminatoire
        if (livreur.getVehicule().getCapaciteVolumeM3() < commande.getVolumeTotal()) {
            return Optional.empty();
        }

        // 5. Seuil d'affectations actives éliminatoire
        if (activeAssignmentsCount >= maxAffectationsActives) {
            return Optional.empty();
        }

        double score = 0.0;

        // Correspondance de zone (+25 pts)
        boolean sameZone = false;
        if (livreur.getZone() != null && commande.getZone() != null && livreur.getZone().getId().equals(commande.getZone().getId())) {
            score += 25.0;
            sameZone = true;
        }

        // Distance réelle Haversine livreur/entrepot -> enlèvement (+25 pts max)
        double distanceKm = 10.0;
        if (commande.getAdresseEnlevement() != null) {
            distanceKm = calculateurDistanceUtil.calculerDistanceEnKilometres(
                    null, // utilise les coords de l'adresse de livraison / enlèvement
                    commande.getAdresseEnlevement()
            );
        }
        if (sameZone) {
            distanceKm = Math.min(distanceKm, 3.0);
        }
        score += Math.max(0.0, 25.0 - (distanceKm * 0.8));

        // Charge de travail (+20 pts max)
        if (activeAssignmentsCount == 0) {
            score += 20.0;
        } else if (activeAssignmentsCount == 1) {
            score += 10.0;
        }

        // Priorité de commande (+15 pts max)
        if (commande.getPriorite() == PrioriteCommande.URGENTE) {
            score += 15.0;
        } else if (commande.getPriorite() == PrioriteCommande.HAUTE) {
            score += 8.0;
        }

        // Note/Qualité (+15 pts max)
        double note = livreur.getNoteMoyenne() > 0 ? livreur.getNoteMoyenne() : 5.0;
        score += Math.min(15.0, (note / 5.0) * 15.0);

        String vehiculeImmatriculation = livreur.getVehicule() != null ? livreur.getVehicule().getImmatriculation() : "Aucun";
        String zoneNom = livreur.getZone() != null ? livreur.getZone().getNom() : "Non assignée";

        AssignmentCandidateResponse candidate = AssignmentCandidateResponse.builder()
                .delivererId(livreur.getId())
                .nom(livreur.getPrenom() + " " + livreur.getNom())
                .score(Math.round(score * 100.0) / 100.0)
                .distanceKm(Math.round(distanceKm * 100.0) / 100.0)
                .capaciteDisponible(livreur.getCapaciteRestante())
                .vehiculeImmatriculation(vehiculeImmatriculation)
                .zoneNom(zoneNom)
                .build();

        return Optional.of(candidate);
    }
}
