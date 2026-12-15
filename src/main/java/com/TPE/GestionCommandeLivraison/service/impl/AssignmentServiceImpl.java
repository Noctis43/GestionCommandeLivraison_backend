package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.response.AssignmentCandidateResponse;
import com.TPE.GestionCommandeLivraison.dto.response.AssignmentResponse;
import com.TPE.GestionCommandeLivraison.entity.Affectation;
import com.TPE.GestionCommandeLivraison.entity.Commande;
import com.TPE.GestionCommandeLivraison.entity.Livreur;
import com.TPE.GestionCommandeLivraison.enumeration.StatutAffectation;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommande;
import com.TPE.GestionCommandeLivraison.exception.BusinessException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.AssignmentMapper;
import com.TPE.GestionCommandeLivraison.repository.AffectationRepository;
import com.TPE.GestionCommandeLivraison.repository.CommandeRepository;
import com.TPE.GestionCommandeLivraison.repository.LivreurRepository;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.AssignmentService;
import com.TPE.GestionCommandeLivraison.service.SuiviStatutCommandeService;
import com.TPE.GestionCommandeLivraison.util.DelivererScoreCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class AssignmentServiceImpl implements AssignmentService {

    private final AffectationRepository affectationRepository;
    private final CommandeRepository commandeRepository;
    private final LivreurRepository livreurRepository;
    private final DelivererScoreCalculator scoreCalculator;
    private final AssignmentMapper assignmentMapper;
    private final CurrentUserProvider currentUserProvider;
    private final SuiviStatutCommandeService suiviStatutCommandeService;

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentCandidateResponse> findCandidates(Long deliveryOrderId) {
        Commande commande = commandeRepository.findById(deliveryOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + deliveryOrderId));

        List<Livreur> livreurs = livreurRepository.findAll();

        return livreurs.stream()
                .map(livreur -> {
                    long activeCount = affectationRepository.findByLivreurId(livreur.getId()).stream()
                            .filter(a -> a.getStatut() == StatutAffectation.CONFIRMEE || a.getStatut() == StatutAffectation.PROPOSEE)
                            .count();
                    return scoreCalculator.calculateCandidateScore(livreur, commande, (int) activeCount);
                })
                .filter(Optional::isPresent)
                .map(Optional::get)
                .sorted(Comparator.comparingDouble(AssignmentCandidateResponse::getScore).reversed())
                .toList();
    }

    @Override
    public AssignmentResponse proposeAutomatic(Long deliveryOrderId) {
        Commande commande = commandeRepository.findById(deliveryOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + deliveryOrderId));

        // Passer les anciennes propositions actives au statut ANNULEE
        annulerAnciennesPropositions(commande);

        List<AssignmentCandidateResponse> candidates = findCandidates(deliveryOrderId);
        if (candidates.isEmpty()) {
            throw new BusinessException("Aucun candidat disponible pour l'attribution automatique de cette commande.");
        }

        AssignmentCandidateResponse topCandidate = candidates.getFirst();
        Livreur livreur = livreurRepository.findById(topCandidate.getDelivererId())
                .orElseThrow(() -> new ResourceNotFoundException("Livreur non trouvé : " + topCandidate.getDelivererId()));

        Affectation affectation = Affectation.builder()
                .commande(commande)
                .livreur(livreur)
                .score(topCandidate.getScore())
                .dateAffectation(LocalDateTime.now())
                .statut(StatutAffectation.PROPOSEE)
                .commentaire("Proposition automatique d'affectation (Score: " + topCandidate.getScore() + ")")
                .build();

        Affectation saved = affectationRepository.save(affectation);
        return assignmentMapper.toResponse(saved);
    }

    @Override
    public AssignmentResponse assignManually(Long deliveryOrderId, Long delivererId) {
        Commande commande = commandeRepository.findById(deliveryOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + deliveryOrderId));

        Livreur livreur = livreurRepository.findById(delivererId)
                .orElseThrow(() -> new ResourceNotFoundException("Livreur non trouvé avec l'id : " + delivererId));

        if (!livreur.isActif()) {
            throw new BusinessException("Le livreur sélectionné est inactif.");
        }
        if (livreur.getCapaciteRestante() < commande.getPoidsTotal()) {
            throw new BusinessException("Capacité insuffisante du livreur pour cette commande.");
        }

        annulerAnciennesPropositions(commande);

        suiviStatutCommandeService.changerStatut(
                commande,
                StatutCommande.ASSIGNEE,
                "Responsable Livraison",
                "Attribution manuelle au livreur : " + livreur.getPrenom() + " " + livreur.getNom()
        );

        Affectation affectation = Affectation.builder()
                .commande(commande)
                .livreur(livreur)
                .score(0.0)
                .dateAffectation(LocalDateTime.now())
                .statut(StatutAffectation.CONFIRMEE)
                .commentaire("Attribution manuelle")
                .build();

        // Réduction de la capacité disponible
        livreur.setCapaciteRestante(Math.max(0.0, livreur.getCapaciteRestante() - commande.getPoidsTotal()));
        livreurRepository.save(livreur);

        Affectation saved = affectationRepository.save(affectation);
        return assignmentMapper.toResponse(saved);
    }

    @Override
    public AssignmentResponse confirm(Long assignmentId) {
        Affectation affectation = affectationRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Affectation non trouvée avec l'id : " + assignmentId));

        if (affectation.getStatut() == StatutAffectation.CONFIRMEE) {
            return assignmentMapper.toResponse(affectation); // Déjà confirmée
        }

        if (affectation.getLivreur() != null) {
            currentUserProvider.checkDelivererOwnership(affectation.getLivreur().getId());
        }

        affectation.setStatut(StatutAffectation.CONFIRMEE);
        affectation.setDateReponse(LocalDateTime.now());

        Commande commande = affectation.getCommande();
        Livreur livreur = affectation.getLivreur();

        if (commande != null) {
            suiviStatutCommandeService.changerStatut(
                    commande,
                    StatutCommande.ASSIGNEE,
                    livreur != null ? livreur.getPrenom() + " " + livreur.getNom() : "Système",
                    "Confirmation de l'affectation par le livreur"
            );
        }

        if (livreur != null && commande != null) {
            livreur.setCapaciteRestante(Math.max(0.0, livreur.getCapaciteRestante() - commande.getPoidsTotal()));
            livreurRepository.save(livreur);
        }

        Affectation saved = affectationRepository.save(affectation);
        return assignmentMapper.toResponse(saved);
    }

    @Override
    public AssignmentResponse refuse(Long assignmentId, String commentaire) {
        Affectation affectation = affectationRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Affectation non trouvée avec l'id : " + assignmentId));

        if (affectation.getLivreur() != null) {
            currentUserProvider.checkDelivererOwnership(affectation.getLivreur().getId());
        }

        boolean etaitConfirmee = affectation.getStatut() == StatutAffectation.CONFIRMEE;

        affectation.setStatut(StatutAffectation.REFUSEE);
        affectation.setDateReponse(LocalDateTime.now());
        affectation.setCommentaire(commentaire);

        Commande commande = affectation.getCommande();
        Livreur livreur = affectation.getLivreur();

        // Si l'affectation était confirmée, restituer la capacité réservée
        if (etaitConfirmee && livreur != null && commande != null) {
            livreur.setCapaciteRestante(Math.min(livreur.getCapaciteMaximale(), livreur.getCapaciteRestante() + commande.getPoidsTotal()));
            livreurRepository.save(livreur);
        }

        if (commande != null && commande.getStatut() == StatutCommande.ASSIGNEE) {
            suiviStatutCommandeService.changerStatut(
                    commande,
                    StatutCommande.CREEE,
                    livreur != null ? livreur.getPrenom() + " " + livreur.getNom() : "Livreur",
                    "Refus de l'affectation : " + commentaire
            );
        }

        Affectation saved = affectationRepository.save(affectation);
        return assignmentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> findByDeliverer(Long delivererId) {
        currentUserProvider.checkDelivererOwnership(delivererId);
        return affectationRepository.findByLivreurId(delivererId).stream()
                .map(assignmentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssignmentResponse> findMyAssignments(Long delivererId, StatutAffectation statutFiltre) {
        currentUserProvider.checkDelivererOwnership(delivererId);
        return affectationRepository.findByLivreurId(delivererId).stream()
                .filter(a -> statutFiltre == null || a.getStatut() == statutFiltre)
                .map(assignmentMapper::toResponse)
                .toList();
    }

    private void annulerAnciennesPropositions(Commande commande) {
        if (commande != null && commande.getAffectations() != null) {
            for (Affectation a : commande.getAffectations()) {
                if (a.getStatut() == StatutAffectation.PROPOSEE) {
                    a.setStatut(StatutAffectation.ANNULEE);
                    affectationRepository.save(a);
                }
            }
        }
    }
}
