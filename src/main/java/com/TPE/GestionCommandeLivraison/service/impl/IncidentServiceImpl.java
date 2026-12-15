package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.ReportIncidentRequest;
import com.TPE.GestionCommandeLivraison.dto.request.ResolveIncidentRequest;
import com.TPE.GestionCommandeLivraison.dto.response.IncidentResponse;
import com.TPE.GestionCommandeLivraison.entity.Affectation;
import com.TPE.GestionCommandeLivraison.entity.Commande;
import com.TPE.GestionCommandeLivraison.entity.Incident;
import com.TPE.GestionCommandeLivraison.entity.Livreur;
import com.TPE.GestionCommandeLivraison.enumeration.*;
import com.TPE.GestionCommandeLivraison.exception.BusinessException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.IncidentMapper;
import com.TPE.GestionCommandeLivraison.repository.AffectationRepository;
import com.TPE.GestionCommandeLivraison.repository.CommandeRepository;
import com.TPE.GestionCommandeLivraison.repository.IncidentRepository;
import com.TPE.GestionCommandeLivraison.repository.LivreurRepository;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.IncidentService;
import com.TPE.GestionCommandeLivraison.service.SuiviStatutCommandeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class IncidentServiceImpl implements IncidentService {

    private final IncidentRepository incidentRepository;
    private final CommandeRepository commandeRepository;
    private final LivreurRepository livreurRepository;
    private final AffectationRepository affectationRepository;
    private final IncidentMapper incidentMapper;
    private final CurrentUserProvider currentUserProvider;
    private final SuiviStatutCommandeService suiviStatutCommandeService;

    @Value("${livraison.incidents.max-tentatives:3}")
    private int maxTentatives = 3;

    @Override
    public IncidentResponse report(Long deliveryOrderId, Long livreurId, ReportIncidentRequest request) {
        Commande commande = commandeRepository.findById(deliveryOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + deliveryOrderId));

        Livreur livreur = null;
        if (livreurId != null) {
            currentUserProvider.checkDelivererOwnership(livreurId);
            livreur = livreurRepository.findById(livreurId).orElse(null);
        } else {
            Long currentDelivererId = currentUserProvider.getCurrentDelivererId();
            if (currentDelivererId != null) {
                livreur = livreurRepository.findById(currentDelivererId).orElse(null);
            }
        }

        if (livreur == null) {
            livreur = affectationRepository.findByCommandeIdAndStatutIn(deliveryOrderId, List.of(StatutAffectation.CONFIRMEE))
                    .map(Affectation::getLivreur)
                    .orElse(null);
        }

        if (livreur == null) {
            throw new BusinessException("Aucun livreur associé à cette livraison pour déclarer un incident.");
        }

        Incident incident = Incident.builder()
                .type(request.getType())
                .date(LocalDateTime.now())
                .description(request.getDescription())
                .statut(StatutIncident.OUVERT)
                .commande(commande)
                .livreur(livreur)
                .build();

        String nomActeur = livreur.getPrenom() + " " + livreur.getNom();

        switch (request.getType()) {
            case CLIENT_ABSENT -> {
                suiviStatutCommandeService.changerStatut(
                        commande,
                        StatutCommande.ECHEC_LIVRAISON,
                        nomActeur,
                        "Incident : Client absent - " + request.getDescription()
                );
                int tentatives = commande.getNombreTentatives() + 1;
                commande.setNombreTentatives(tentatives);
                log.info("Commande {} : tentative de livraison #{}", commande.getNumero(), tentatives);

                if (tentatives >= maxTentatives) {
                    suiviStatutCommandeService.changerStatut(
                            commande,
                            StatutCommande.RETOURNEE,
                            "SYSTEME",
                            "Seuil de " + maxTentatives + " tentatives atteint. Commande retournée."
                    );
                }
            }
            case ADRESSE_INCORRECTE, COLIS_ENDOMMAGE -> {
                suiviStatutCommandeService.changerStatut(
                        commande,
                        StatutCommande.ECHEC_LIVRAISON,
                        nomActeur,
                        "Incident : " + request.getType() + " - " + request.getDescription()
                );
            }
            case VEHICULE_EN_PANNE -> {
                livreur.setStatut(StatutLivreur.INDISPONIBLE);
                livreur.setCapaciteRestante(Math.min(livreur.getCapaciteMaximale(), livreur.getCapaciteRestante() + commande.getPoidsTotal()));
                livreurRepository.save(livreur);

                // Annuler les affectations actives
                List<Affectation> affectations = affectationRepository.findByLivreurId(livreur.getId());
                for (Affectation a : affectations) {
                    if (a.getCommande().getId().equals(deliveryOrderId) && (a.getStatut() == StatutAffectation.CONFIRMEE || a.getStatut() == StatutAffectation.PROPOSEE)) {
                        a.setStatut(StatutAffectation.ANNULEE);
                        affectationRepository.save(a);
                    }
                }

                suiviStatutCommandeService.changerStatut(
                        commande,
                        StatutCommande.CREEE,
                        nomActeur,
                        "Incident : Véhicule en panne. Réaffectation nécessaire."
                );
            }
            case REFUS_CLIENT -> {
                suiviStatutCommandeService.changerStatut(
                        commande,
                        StatutCommande.ECHEC_LIVRAISON,
                        nomActeur,
                        "Incident : Refus du client - " + request.getDescription()
                );
                suiviStatutCommandeService.changerStatut(
                        commande,
                        StatutCommande.RETOURNEE,
                        nomActeur,
                        "Refus client confirmé. Commande retournée."
                );
            }
        }

        Incident saved = incidentRepository.save(incident);
        return incidentMapper.toResponse(saved);
    }

    @Override
    public IncidentResponse takeInCharge(Long id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident non trouvé avec l'id : " + id));

        incident.setStatut(StatutIncident.EN_COURS);
        Incident saved = incidentRepository.save(incident);
        return incidentMapper.toResponse(saved);
    }

    @Override
    public IncidentResponse resolve(Long id, ResolveIncidentRequest request) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident non trouvé avec l'id : " + id));

        incident.setStatut(StatutIncident.RESOLU);
        incident.setResolution(request.getResolution());
        incident.setActionResolution(request.getActionResolution());
        incident.setDateResolution(LocalDateTime.now());

        Commande commande = incident.getCommande();
        if (commande != null && request.getActionResolution() != null) {
            String acteur = currentUserProvider.getCurrentUserEmail();
            switch (request.getActionResolution()) {
                case REPROGRAMMER, REAFFECTER -> {
                    if (commande.getStatut() == StatutCommande.ECHEC_LIVRAISON) {
                        suiviStatutCommandeService.changerStatut(
                                commande,
                                StatutCommande.ASSIGNEE,
                                acteur,
                                "Incident résolu par réaffectation / reprogrammation"
                        );
                    }
                }
                case RETOURNER -> {
                    if (commande.getStatut() == StatutCommande.ECHEC_LIVRAISON) {
                        suiviStatutCommandeService.changerStatut(
                                commande,
                                StatutCommande.RETOURNEE,
                                acteur,
                                "Incident résolu par retour de la commande"
                        );
                    }
                }
            }
        }

        Incident saved = incidentRepository.save(incident);
        return incidentMapper.toResponse(saved);
    }

    @Override
    public IncidentResponse close(Long id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident non trouvé avec l'id : " + id));

        incident.setStatut(StatutIncident.FERME);
        Incident saved = incidentRepository.save(incident);
        return incidentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IncidentResponse> findAll(Pageable pageable, StatutIncident statut) {
        if (statut != null) {
            return incidentRepository.findByStatut(statut, pageable).map(incidentMapper::toResponse);
        }
        return incidentRepository.findAll(pageable).map(incidentMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentResponse findById(Long id) {
        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident non trouvé avec l'id : " + id));
        return incidentMapper.toResponse(incident);
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentResponse> findByCommandeId(Long commandeId) {
        return incidentRepository.findByCommandeId(commandeId).stream()
                .map(incidentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentResponse> findByLivreurId(Long livreurId) {
        return incidentRepository.findByLivreurId(livreurId).stream()
                .map(incidentMapper::toResponse)
                .toList();
    }
}
