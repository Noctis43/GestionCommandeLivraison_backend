package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.RecordStepQuantityRequest;
import com.TPE.GestionCommandeLivraison.dto.response.HistoriqueEtapeResponse;
import com.TPE.GestionCommandeLivraison.dto.response.ProductionStepResponse;
import com.TPE.GestionCommandeLivraison.dto.response.QuantiteEtapeResponse;
import com.TPE.GestionCommandeLivraison.entity.CommandeTextile;
import com.TPE.GestionCommandeLivraison.entity.EtapeProduction;
import com.TPE.GestionCommandeLivraison.entity.HistoriqueEtape;
import com.TPE.GestionCommandeLivraison.entity.LigneCommande;
import com.TPE.GestionCommandeLivraison.entity.QuantiteEtape;
import com.TPE.GestionCommandeLivraison.entity.Utilisateur;
import com.TPE.GestionCommandeLivraison.entity.UtilisateurTextile;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import com.TPE.GestionCommandeLivraison.enumeration.StatutEtape;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import com.TPE.GestionCommandeLivraison.exception.BusinessException;
import com.TPE.GestionCommandeLivraison.exception.InvalidOperationException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.ProductionOrderMapper;
import com.TPE.GestionCommandeLivraison.repository.CommandeTextileRepository;
import com.TPE.GestionCommandeLivraison.repository.EtapeProductionRepository;
import com.TPE.GestionCommandeLivraison.repository.HistoriqueEtapeRepository;
import com.TPE.GestionCommandeLivraison.repository.LigneCommandeRepository;
import com.TPE.GestionCommandeLivraison.repository.QuantiteEtapeRepository;
import com.TPE.GestionCommandeLivraison.repository.UtilisateurTextileRepository;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.ProductionWorkflowService;
import com.TPE.GestionCommandeLivraison.service.QualityControlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProductionWorkflowServiceImpl implements ProductionWorkflowService {

    private final CommandeTextileRepository commandeTextileRepository;
    private final EtapeProductionRepository etapeProductionRepository;
    private final HistoriqueEtapeRepository historiqueEtapeRepository;
    private final QuantiteEtapeRepository quantiteEtapeRepository;
    private final LigneCommandeRepository ligneCommandeRepository;
    private final UtilisateurTextileRepository utilisateurTextileRepository;
    private final ProductionOrderMapper productionOrderMapper;
    private final CurrentUserProvider currentUserProvider;
    private final ObjectProvider<QualityControlService> qualityControlServiceProvider;

    @Value("${production.reprises.max:3}")
    private int maxReprises = 3;

    @Override
    public void demarrerProduction(Long commandeId) {
        CommandeTextile commande = commandeTextileRepository.findById(commandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + commandeId));

        if (commande.getStatut() != StatutCommandeTextile.CREEE) {
            throw new InvalidOperationException("Seule une commande au statut CREEE peut être démarrée en production.");
        }

        commande.setStatut(StatutCommandeTextile.EN_PRODUCTION);

        EtapeProduction coupe = EtapeProduction.builder()
                .type(TypeEtape.COUPE)
                .ordre(1)
                .statut(StatutEtape.EN_COURS)
                .dateDebut(LocalDate.now())
                .dateFinPrevue(LocalDate.now().plusDays(2))
                .commandeTextile(commande)
                .build();

        EtapeProduction couture = EtapeProduction.builder()
                .type(TypeEtape.COUTURE)
                .ordre(2)
                .statut(StatutEtape.NON_DEMARREE)
                .dateFinPrevue(LocalDate.now().plusDays(5))
                .commandeTextile(commande)
                .build();

        EtapeProduction finition = EtapeProduction.builder()
                .type(TypeEtape.FINITION)
                .ordre(3)
                .statut(StatutEtape.NON_DEMARREE)
                .dateFinPrevue(LocalDate.now().plusDays(7))
                .commandeTextile(commande)
                .build();

        etapeProductionRepository.saveAll(List.of(coupe, couture, finition));
        commandeTextileRepository.save(commande);

        HistoriqueEtape historiqueCoupe = HistoriqueEtape.builder()
                .ancienStatut(StatutEtape.NON_DEMARREE)
                .nouveauStatut(StatutEtape.EN_COURS)
                .dateChangement(LocalDateTime.now())
                .commentaire("Démarrage de la production - Étape Coupe initialisée")
                .etapeWorkflow(coupe)
                .auteur(getCurrentUserTextile())
                .build();

        historiqueEtapeRepository.save(historiqueCoupe);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductionStepResponse> getSteps(Long commandeId) {
        List<EtapeProduction> steps = etapeProductionRepository.findByCommandeTextileIdOrderByOrdre(commandeId);
        return steps.stream()
                .map(productionOrderMapper::toStepResponse)
                .toList();
    }

    @Override
    public void blockStep(Long commandeId, TypeEtape type, String raison) {
        EtapeProduction etape = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, type)
                .orElseThrow(() -> new ResourceNotFoundException("Étape de production " + type + " non trouvée pour la commande : " + commandeId));

        StatutEtape ancienStatut = etape.getStatut();
        if (ancienStatut == StatutEtape.BLOQUEE) {
            throw new InvalidOperationException("L'étape " + type + " est déjà bloquée.");
        }

        etape.setStatut(StatutEtape.BLOQUEE);
        etapeProductionRepository.save(etape);

        String commentaireBlocage = (raison != null && !raison.isBlank()) ? raison : "Étape bloquée par le responsable production";

        HistoriqueEtape historique = HistoriqueEtape.builder()
                .ancienStatut(ancienStatut)
                .nouveauStatut(StatutEtape.BLOQUEE)
                .dateChangement(LocalDateTime.now())
                .commentaire(commentaireBlocage)
                .etapeWorkflow(etape)
                .auteur(getCurrentUserTextile())
                .build();

        historiqueEtapeRepository.save(historique);
    }

    @Override
    public void unblockStep(Long commandeId, TypeEtape type) {
        EtapeProduction etape = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, type)
                .orElseThrow(() -> new ResourceNotFoundException("Étape de production " + type + " non trouvée pour la commande : " + commandeId));

        if (etape.getStatut() != StatutEtape.BLOQUEE) {
            throw new InvalidOperationException("L'étape " + type + " n'est pas bloquée.");
        }

        StatutEtape statutRestaure = etape.getDateDebut() != null ? StatutEtape.EN_COURS : StatutEtape.NON_DEMARREE;

        if (etape.getHistoriques() != null) {
            for (int i = etape.getHistoriques().size() - 1; i >= 0; i--) {
                HistoriqueEtape h = etape.getHistoriques().get(i);
                if (h.getNouveauStatut() == StatutEtape.BLOQUEE && h.getAncienStatut() != null && h.getAncienStatut() != StatutEtape.BLOQUEE) {
                    statutRestaure = h.getAncienStatut();
                    break;
                }
            }
        }

        etape.setStatut(statutRestaure);
        etapeProductionRepository.save(etape);

        HistoriqueEtape historique = HistoriqueEtape.builder()
                .ancienStatut(StatutEtape.BLOQUEE)
                .nouveauStatut(statutRestaure)
                .dateChangement(LocalDateTime.now())
                .commentaire("Déblocage de l'étape par le responsable production")
                .etapeWorkflow(etape)
                .auteur(getCurrentUserTextile())
                .build();

        historiqueEtapeRepository.save(historique);
    }

    @Override
    public void assignOperatorToStep(Long commandeId, TypeEtape type, Long operatorId) {
        EtapeProduction etape = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, type)
                .orElseThrow(() -> new ResourceNotFoundException("Étape de production " + type + " non trouvée pour la commande : " + commandeId));

        if (etape.getResponsable() != null) {
            throw new InvalidOperationException("L'étape " + type + " est déjà assignée et confirmée à l'opérateur "
                    + etape.getResponsable().getPrenom() + " " + etape.getResponsable().getNom() + ". L'assignation ne peut plus être modifiée.");
        }

        UtilisateurTextile operateur = utilisateurTextileRepository.findById(operatorId)
                .orElseThrow(() -> new ResourceNotFoundException("Opérateur non trouvé avec l'id : " + operatorId));

        etape.setResponsable(operateur);
        etapeProductionRepository.save(etape);

        log.info("Opérateur {} assigné à l'étape {} de la commande {}", operateur.getPrenom() + " " + operateur.getNom(), type, commandeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductionStepResponse> getMySteps(Long operateurId) {
        Long targetId = operateurId;
        if (targetId == null) {
            UtilisateurTextile currentUser = getCurrentUserTextile();
            if (currentUser != null) {
                targetId = currentUser.getId();
            }
        }

        if (targetId == null) {
            return List.of();
        }

        List<EtapeProduction> steps = etapeProductionRepository.findByResponsableId(targetId);
        return steps.stream()
                .map(productionOrderMapper::toStepResponse)
                .toList();
    }

    @Override
    public void startStep(Long commandeId, TypeEtape type) {
        EtapeProduction etape = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, type)
                .orElseThrow(() -> new ResourceNotFoundException("Étape de production " + type + " non trouvée pour la commande : " + commandeId));

        if (etape.getStatut() == StatutEtape.BLOQUEE) {
            throw new InvalidOperationException("Impossible de démarrer l'étape " + type + " car elle est bloquée.");
        }

        if (type == TypeEtape.COUTURE) {
            verifierEtapePrecedenteTerminee(commandeId, TypeEtape.COUPE);
        } else if (type == TypeEtape.FINITION) {
            verifierEtapePrecedenteTerminee(commandeId, TypeEtape.COUTURE);
        }

        StatutEtape ancienStatut = etape.getStatut();
        etape.setStatut(StatutEtape.EN_COURS);
        if (etape.getDateDebut() == null) {
            etape.setDateDebut(LocalDate.now());
        }
        etapeProductionRepository.save(etape);

        HistoriqueEtape historique = HistoriqueEtape.builder()
                .ancienStatut(ancienStatut)
                .nouveauStatut(StatutEtape.EN_COURS)
                .dateChangement(LocalDateTime.now())
                .commentaire("Démarrage de l'étape " + type + " par l'opérateur")
                .etapeWorkflow(etape)
                .auteur(getCurrentUserTextile())
                .build();

        historiqueEtapeRepository.save(historique);
    }

    @Override
    public void completeStep(Long commandeId, TypeEtape type) {
        EtapeProduction etape = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, type)
                .orElseThrow(() -> new ResourceNotFoundException("Étape de production " + type + " non trouvée pour la commande : " + commandeId));

        if (etape.getStatut() != StatutEtape.EN_COURS) {
            throw new InvalidOperationException("L'étape " + type + " doit être au statut EN_COURS pour être terminée (statut actuel : " + etape.getStatut() + ").");
        }

        // Vérification du cumul des quantités saisies vs quantité commandée
        CommandeTextile commande = etape.getCommandeTextile();
        if (commande.getLignesCommande() != null && !commande.getLignesCommande().isEmpty()) {
            List<QuantiteEtape> qtes = quantiteEtapeRepository.findByEtapeProductionIdOrderByDateEnregistrementDesc(etape.getId());

            for (LigneCommande ligne : commande.getLignesCommande()) {
                int qteRequiree = ligne.getQuantiteCommandee();
                int qteCumuleeTraitee = qtes.stream()
                        .filter(q -> q.getLigneCommande().getId().equals(ligne.getId()))
                        .mapToInt(QuantiteEtape::getQuantiteTraitee)
                        .sum();

                if (qteCumuleeTraitee < qteRequiree) {
                    int reste = qteRequiree - qteCumuleeTraitee;
                    String produitNom = (ligne.getProduit() != null) ? ligne.getProduit().getNom() : ("Ligne #" + ligne.getId());
                    throw new BusinessException("Impossible de terminer l'étape " + type + " : la quantité cumulée traitée (" 
                            + qteCumuleeTraitee + ") est inférieure à la quantité requise (" + qteRequiree 
                            + ") pour le produit " + produitNom + ". Il reste encore " + reste + " unité(s) à traiter avant de pouvoir terminer l'étape.");
                }
            }
        }

        StatutEtape ancienStatut = etape.getStatut();
        etape.setStatut(StatutEtape.TERMINEE);
        etape.setDateFinReelle(LocalDate.now());
        etapeProductionRepository.save(etape);

        HistoriqueEtape historique = HistoriqueEtape.builder()
                .ancienStatut(ancienStatut)
                .nouveauStatut(StatutEtape.TERMINEE)
                .dateChangement(LocalDateTime.now())
                .commentaire("Fin de l'étape " + type + " par l'opérateur")
                .etapeWorkflow(etape)
                .auteur(getCurrentUserTextile())
                .build();

        historiqueEtapeRepository.save(historique);

        if (type == TypeEtape.FINITION) {
            commande.setStatut(StatutCommandeTextile.EN_CONTROLE_QUALITE);
            commandeTextileRepository.save(commande);

            QualityControlService qcService = qualityControlServiceProvider.getIfAvailable();
            if (qcService != null) {
                try {
                    qcService.create(commandeId);
                } catch (Exception e) {
                    log.info("Contrôle qualité déjà initialisé pour la commande {}", commandeId);
                }
            }
        }
    }

    @Override
    public void cancelOrder(Long commandeId) {
        CommandeTextile commande = commandeTextileRepository.findById(commandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + commandeId));

        if (commande.getStatut() == StatutCommandeTextile.LIVREE || commande.getStatut() == StatutCommandeTextile.ANNULEE) {
            throw new InvalidOperationException("La commande est déjà dans un état final (" + commande.getStatut() + ").");
        }

        EtapeProduction couture = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, TypeEtape.COUTURE).orElse(null);
        if (couture != null && (couture.getStatut() == StatutEtape.EN_COURS || couture.getStatut() == StatutEtape.TERMINEE)) {
            throw new InvalidOperationException("Impossible d'annuler la commande : la production a dépassé l'étape de COUPE (Couture au statut " + couture.getStatut() + ").");
        }

        commande.setStatut(StatutCommandeTextile.ANNULEE);
        commandeTextileRepository.save(commande);
        log.info("Commande textile {} annulée avec succès.", commande.getNumero());
    }

    @Override
    public void reopenStepAfterQualityReject(Long commandeId, TypeEtape targetStep, String motif) {
        CommandeTextile commande = commandeTextileRepository.findById(commandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + commandeId));

        int reprises = commande.getNombreReprises() + 1;
        if (reprises > maxReprises) {
            throw new BusinessException("Limite maximale de " + maxReprises + " reprises atteinte pour la commande " + commande.getNumero() + ". Intervention manuelle du responsable requise.");
        }

        commande.setNombreReprises(reprises);
        commande.setStatut(StatutCommandeTextile.EN_PRODUCTION);

        TypeEtape stepAChanger = (targetStep != null) ? targetStep : TypeEtape.COUTURE;

        EtapeProduction targetEtape = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, stepAChanger)
                .orElseThrow(() -> new ResourceNotFoundException("Étape " + stepAChanger + " non trouvée pour la commande : " + commandeId));

        targetEtape.setStatut(StatutEtape.EN_COURS);
        etapeProductionRepository.save(targetEtape);

        if (stepAChanger == TypeEtape.COUTURE) {
            EtapeProduction finition = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, TypeEtape.FINITION).orElse(null);
            if (finition != null) {
                finition.setStatut(StatutEtape.NON_DEMARREE);
                etapeProductionRepository.save(finition);
            }
        }

        commandeTextileRepository.save(commande);
        log.info("Commande {} : reprise de production autorisée à l'étape {} (reprise #{})", commande.getNumero(), stepAChanger, reprises);
    }

    @Override
    public QuantiteEtapeResponse recordQuantity(Long commandeId, TypeEtape type, RecordStepQuantityRequest request) {
        EtapeProduction etape = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, type)
                .orElseThrow(() -> new ResourceNotFoundException("Étape de production " + type + " non trouvée pour la commande : " + commandeId));

        if (etape.getStatut() != StatutEtape.EN_COURS) {
            throw new InvalidOperationException("Impossible d'enregistrer une quantité : l'étape " + type + " n'est pas au statut EN_COURS.");
        }

        LigneCommande ligne = ligneCommandeRepository.findById(request.getLigneCommandeId())
                .orElseThrow(() -> new ResourceNotFoundException("Ligne de commande non trouvée avec l'id : " + request.getLigneCommandeId()));

        if (!ligne.getCommandeTextile().getId().equals(commandeId)) {
            throw new InvalidOperationException("La ligne de commande n'appartient pas à la commande spécifiée.");
        }

        int quantiteCommandee = ligne.getQuantiteCommandee();
        int maxAutorisee = quantiteCommandee;

        if (type == TypeEtape.COUTURE) {
            int totalCoupe = quantiteEtapeRepository
                    .findByLigneCommandeIdAndEtapeProduction_TypeOrderByDateEnregistrementDesc(ligne.getId(), TypeEtape.COUPE)
                    .stream().mapToInt(QuantiteEtape::getQuantiteTraitee).sum();
            if (totalCoupe <= 0) {
                throw new BusinessException("Saisie refusée : aucune quantité validée à l'étape précédente (COUPE) pour le produit " + (ligne.getProduit() != null ? ligne.getProduit().getNom() : "") + ".");
            }
            maxAutorisee = Math.min(quantiteCommandee, totalCoupe);
        } else if (type == TypeEtape.FINITION) {
            int totalCouture = quantiteEtapeRepository
                    .findByLigneCommandeIdAndEtapeProduction_TypeOrderByDateEnregistrementDesc(ligne.getId(), TypeEtape.COUTURE)
                    .stream().mapToInt(QuantiteEtape::getQuantiteTraitee).sum();
            if (totalCouture <= 0) {
                throw new BusinessException("Saisie refusée : aucune quantité validée à l'étape précédente (COUTURE) pour le produit " + (ligne.getProduit() != null ? ligne.getProduit().getNom() : "") + ".");
            }
            maxAutorisee = Math.min(quantiteCommandee, totalCouture);
        }

        int qteCumuleeExiste = quantiteEtapeRepository.findByEtapeProductionIdOrderByDateEnregistrementDesc(etape.getId())
                .stream()
                .filter(q -> q.getLigneCommande().getId().equals(ligne.getId()))
                .mapToInt(QuantiteEtape::getQuantiteTraitee)
                .sum();

        int qteRestante = maxAutorisee - qteCumuleeExiste;
        if (qteRestante <= 0) {
            throw new BusinessException("Saisie refusée : la quantité requise (" + maxAutorisee + ") a déjà été totalement traitée pour cette ligne.");
        }

        if (request.getQuantiteTraitee() > qteRestante) {
            throw new BusinessException("La quantité saisie (" + request.getQuantiteTraitee() +
                    ") dépasse la quantité restante à traiter (" + qteRestante + ") pour le produit " + (ligne.getProduit() != null ? ligne.getProduit().getNom() : "") + ".");
        }

        QuantiteEtape quantiteEtape = QuantiteEtape.builder()
                .quantiteTraitee(request.getQuantiteTraitee())
                .dateEnregistrement(LocalDateTime.now())
                .etapeProduction(etape)
                .ligneCommande(ligne)
                .build();

        QuantiteEtape saved = quantiteEtapeRepository.save(quantiteEtape);

        if (type == TypeEtape.FINITION) {
            ligne.setQuantiteProduite(qteCumuleeExiste + request.getQuantiteTraitee());
            ligneCommandeRepository.save(ligne);
        }

        return productionOrderMapper.toQuantiteResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueEtapeResponse> getStepHistory(Long commandeId, TypeEtape type) {
        EtapeProduction etape = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, type)
                .orElseThrow(() -> new ResourceNotFoundException("Étape de production " + type + " non trouvée pour la commande : " + commandeId));

        return etape.getHistoriques().stream()
                .map(productionOrderMapper::toHistoriqueResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuantiteEtapeResponse> getStepQuantities(Long commandeId, TypeEtape type) {
        EtapeProduction etape = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, type)
                .orElseThrow(() -> new ResourceNotFoundException("Étape de production " + type + " non trouvée pour la commande : " + commandeId));

        return quantiteEtapeRepository.findByEtapeProductionIdOrderByDateEnregistrementDesc(etape.getId()).stream()
                .map(productionOrderMapper::toQuantiteResponse)
                .toList();
    }

    private void verifierEtapePrecedenteTerminee(Long commandeId, TypeEtape typePrecedente) {
        EtapeProduction etapePrecedente = etapeProductionRepository.findByCommandeTextileIdAndType(commandeId, typePrecedente)
                .orElseThrow(() -> new InvalidOperationException("Étape précédente " + typePrecedente + " introuvable."));

        if (etapePrecedente.getStatut() != StatutEtape.TERMINEE) {
            throw new InvalidOperationException("L'étape précédente (" + typePrecedente + ") doit être terminée (statut TERMINEE) avant de pouvoir démarrer cette étape.");
        }
    }

    private UtilisateurTextile getCurrentUserTextile() {
        try {
            Utilisateur current = currentUserProvider.getCurrentUser();
            if (current instanceof UtilisateurTextile ut) {
                return ut;
            }
            return utilisateurTextileRepository.findById(current.getId()).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
}
