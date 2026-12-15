package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.PricingGridRequest;
import com.TPE.GestionCommandeLivraison.dto.response.PricingGridResponse;
import com.TPE.GestionCommandeLivraison.entity.Administrateur;
import com.TPE.GestionCommandeLivraison.entity.GrilleTarifaire;
import com.TPE.GestionCommandeLivraison.entity.Zone;
import com.TPE.GestionCommandeLivraison.exception.InvalidOperationException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.PricingGridMapper;
import com.TPE.GestionCommandeLivraison.repository.AdministrateurRepository;
import com.TPE.GestionCommandeLivraison.repository.GrilleTarifaireRepository;
import com.TPE.GestionCommandeLivraison.repository.ZoneRepository;
import com.TPE.GestionCommandeLivraison.service.PricingGridService;
import com.TPE.GestionCommandeLivraison.service.ServiceTarification;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PricingGridServiceImpl implements PricingGridService {

    private final GrilleTarifaireRepository grilleTarifaireRepository;
    private final ZoneRepository zoneRepository;
    private final AdministrateurRepository administrateurRepository;
    private final PricingGridMapper pricingGridMapper;
    private final ObjectProvider<ServiceTarification> serviceTarificationProvider;

    @Override
    public PricingGridResponse create(PricingGridRequest request) {
        Zone zone = null;
        if (request.getZoneId() != null) {
            zone = zoneRepository.findById(request.getZoneId())
                    .orElseThrow(() -> new ResourceNotFoundException("Zone non trouvée avec l'id : " + request.getZoneId()));
        }

        Administrateur admin = getCurrentAdmin();

        if (request.isActive()) {
            deactivateOtherGridsInZone(request.getZoneId());
        }

        GrilleTarifaire grille = GrilleTarifaire.builder()
                .prixBase(request.getPrixBase())
                .prixParKm(request.getPrixParKm())
                .prixParKg(request.getPrixParKg())
                .prixParM3(request.getPrixParM3())
                .majorationPrioriteBasse(request.getMajorationPrioriteBasse() != null ? request.getMajorationPrioriteBasse() : 0.0)
                .majorationPrioriteNormale(request.getMajorationPrioriteNormale() != null ? request.getMajorationPrioriteNormale() : 0.0)
                .majorationPrioriteHaute(request.getMajorationPrioriteHaute())
                .majorationPrioriteUrgente(request.getMajorationPrioriteUrgente())
                .dateEffective(request.getDateEffective())
                .active(request.isActive())
                .zone(zone)
                .administrateur(admin)
                .build();

        GrilleTarifaire saved = grilleTarifaireRepository.save(grille);
        return pricingGridMapper.toResponse(saved);
    }

    @Override
    public PricingGridResponse update(Long id, PricingGridRequest request) {
        GrilleTarifaire grille = grilleTarifaireRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grille tarifaire non trouvée avec l'id : " + id));

        Zone zone = null;
        if (request.getZoneId() != null) {
            zone = zoneRepository.findById(request.getZoneId())
                    .orElseThrow(() -> new ResourceNotFoundException("Zone non trouvée avec l'id : " + request.getZoneId()));
        }

        if (request.isActive() && !grille.isActive()) {
            deactivateOtherGridsInZone(request.getZoneId());
        }

        grille.setPrixBase(request.getPrixBase());
        grille.setPrixParKm(request.getPrixParKm());
        grille.setPrixParKg(request.getPrixParKg());
        grille.setPrixParM3(request.getPrixParM3());
        if (request.getMajorationPrioriteBasse() != null) {
            grille.setMajorationPrioriteBasse(request.getMajorationPrioriteBasse());
        }
        if (request.getMajorationPrioriteNormale() != null) {
            grille.setMajorationPrioriteNormale(request.getMajorationPrioriteNormale());
        }
        grille.setMajorationPrioriteHaute(request.getMajorationPrioriteHaute());
        grille.setMajorationPrioriteUrgente(request.getMajorationPrioriteUrgente());
        grille.setDateEffective(request.getDateEffective());
        grille.setActive(request.isActive());
        grille.setZone(zone);

        GrilleTarifaire saved = grilleTarifaireRepository.save(grille);
        return pricingGridMapper.toResponse(saved);
    }

    @Override
    public PricingGridResponse activate(Long id) {
        GrilleTarifaire grille = grilleTarifaireRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grille tarifaire non trouvée avec l'id : " + id));

        Long zoneId = grille.getZone() != null ? grille.getZone().getId() : null;
        deactivateOtherGridsInZone(zoneId);

        grille.setActive(true);
        GrilleTarifaire saved = grilleTarifaireRepository.save(grille);
        return pricingGridMapper.toResponse(saved);
    }

    @Override
    public void delete(Long id) {
        GrilleTarifaire grille = grilleTarifaireRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grille tarifaire non trouvée avec l'id : " + id));

        if (grille.isActive()) {
            throw new InvalidOperationException("Impossible de supprimer une grille tarifaire active. Activez d'abord une autre grille.");
        }

        grilleTarifaireRepository.delete(grille);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PricingGridResponse> findAll(Pageable pageable) {
        return grilleTarifaireRepository.findAll(pageable)
                .map(pricingGridMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public PricingGridResponse findById(Long id) {
        GrilleTarifaire grille = grilleTarifaireRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grille tarifaire non trouvée avec l'id : " + id));
        return pricingGridMapper.toResponse(grille);
    }

    @Override
    @Transactional(readOnly = true)
    public PricingGridResponse findActiveForZone(Long zoneId) {
        ServiceTarification serviceTarification = serviceTarificationProvider.getIfAvailable();
        if (serviceTarification != null) {
            try {
                GrilleTarifaire grille = serviceTarification.obtenirGrilleApplicable(zoneId);
                return pricingGridMapper.toResponse(grille);
            } catch (Exception e) {
                return null;
            }
        }
        if (zoneId != null) {
            return grilleTarifaireRepository.findByZoneIdAndActiveTrue(zoneId)
                    .map(pricingGridMapper::toResponse)
                    .orElseGet(() -> grilleTarifaireRepository.findByZoneIdAndActiveTrue(null)
                            .map(pricingGridMapper::toResponse)
                            .orElse(null));
        }
        return grilleTarifaireRepository.findByZoneIdAndActiveTrue(null)
                .map(pricingGridMapper::toResponse)
                .orElse(null);
    }

    private void deactivateOtherGridsInZone(Long zoneId) {
        List<GrilleTarifaire> grilles = grilleTarifaireRepository.findByZoneId(zoneId);
        for (GrilleTarifaire g : grilles) {
            if (g.isActive()) {
                g.setActive(false);
                grilleTarifaireRepository.save(g);
            }
        }
    }

    private Administrateur getCurrentAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            String email = auth.getName();
            List<Administrateur> admins = administrateurRepository.findAll();
            for (Administrateur a : admins) {
                if (a.getEmail().equalsIgnoreCase(email)) {
                    return a;
                }
            }
        }
        List<Administrateur> admins = administrateurRepository.findAll();
        if (!admins.isEmpty()) {
            return admins.getFirst();
        }
        Administrateur defaultAdmin = Administrateur.builder()
                .nom("System")
                .prenom("Admin")
                .email("admin@system.com")
                .motDePasse("protected")
                .telephone("00000000")
                .actif(true)
                .niveauAcces("SUPER_ADMIN")
                .build();
        return administrateurRepository.save(defaultAdmin);
    }
}
