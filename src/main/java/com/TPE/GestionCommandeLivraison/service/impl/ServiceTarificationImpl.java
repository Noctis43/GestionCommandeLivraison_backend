package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.entity.Commande;
import com.TPE.GestionCommandeLivraison.entity.GrilleTarifaire;
import com.TPE.GestionCommandeLivraison.enumeration.PrioriteCommande;
import com.TPE.GestionCommandeLivraison.exception.BusinessException;
import com.TPE.GestionCommandeLivraison.repository.GrilleTarifaireRepository;
import com.TPE.GestionCommandeLivraison.service.ServiceTarification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ServiceTarificationImpl implements ServiceTarification {

    private final GrilleTarifaireRepository grilleTarifaireRepository;

    @Override
    public double calculerPrixTransport(Commande commande) {
        if (commande == null) {
            throw new BusinessException("Impossible de calculer le prix de transport pour une commande nulle.");
        }

        Long zoneId = commande.getZone() != null ? commande.getZone().getId() : null;
        GrilleTarifaire grille = obtenirGrilleApplicable(zoneId);

        double base = grille.getPrixBase();
        double km = commande.getDistanceKm() * grille.getPrixParKm();
        double kg = commande.getPoidsTotal() * grille.getPrixParKg();
        double m3 = commande.getVolumeTotal() * grille.getPrixParM3();

        double majoration = obtenirMajorationPriorite(grille, commande.getPriorite());

        double sousTotal = base + km + kg + m3 + majoration;

        double coeffZone = (commande.getZone() != null && commande.getZone().getCoefficientTarif() > 0)
                ? commande.getZone().getCoefficientTarif()
                : 1.0;

        double totalTransport = sousTotal * coeffZone;

        return BigDecimal.valueOf(totalTransport)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    @Override
    public GrilleTarifaire obtenirGrilleApplicable(Long zoneId) {
        if (zoneId != null) {
            Optional<GrilleTarifaire> grilleZone = grilleTarifaireRepository.findFirstByZoneIdAndActiveTrueOrderByDateEffectiveDesc(zoneId);
            if (grilleZone.isPresent()) {
                return grilleZone.get();
            }
        }

        return grilleTarifaireRepository.findFirstByZoneIsNullAndActiveTrueOrderByDateEffectiveDesc()
                .or(() -> grilleTarifaireRepository.findAll().stream().filter(GrilleTarifaire::isActive).findFirst())
                .orElseThrow(() -> new BusinessException("Aucune grille tarifaire active n'a été configurée dans le système."));
    }

    private double obtenirMajorationPriorite(GrilleTarifaire grille, PrioriteCommande priorite) {
        if (priorite == null) {
            return grille.getMajorationPrioriteNormale();
        }
        return switch (priorite) {
            case BASSE -> grille.getMajorationPrioriteBasse();
            case NORMALE -> grille.getMajorationPrioriteNormale();
            case HAUTE -> grille.getMajorationPrioriteHaute();
            case URGENTE -> grille.getMajorationPrioriteUrgente();
        };
    }
}
