package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.response.QualityControlQueueItemResponse;
import com.TPE.GestionCommandeLivraison.dto.response.QualityControlResponse;
import com.TPE.GestionCommandeLivraison.entity.CommandeTextile;
import com.TPE.GestionCommandeLivraison.entity.ControleQualite;
import com.TPE.GestionCommandeLivraison.enumeration.ResultatControle;
import com.TPE.GestionCommandeLivraison.enumeration.StatutCommandeTextile;
import com.TPE.GestionCommandeLivraison.enumeration.StatutEtape;
import com.TPE.GestionCommandeLivraison.enumeration.TypeEtape;
import com.TPE.GestionCommandeLivraison.exception.InvalidOperationException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.QualityControlMapper;
import com.TPE.GestionCommandeLivraison.repository.CommandeTextileRepository;
import com.TPE.GestionCommandeLivraison.repository.ControleQualiteRepository;
import com.TPE.GestionCommandeLivraison.service.ProductionWorkflowService;
import com.TPE.GestionCommandeLivraison.service.QualityControlService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class QualityControlServiceImpl implements QualityControlService {

    private final ControleQualiteRepository controleQualiteRepository;
    private final CommandeTextileRepository commandeTextileRepository;
    private final QualityControlMapper qualityControlMapper;
    private final ProductionWorkflowService productionWorkflowService;

    @Override
    public QualityControlResponse create(Long commandeId) {
        CommandeTextile commande = commandeTextileRepository.findById(commandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande textile non trouvée avec l'id : " + commandeId));

        if (commande.getStatut() != StatutCommandeTextile.EN_CONTROLE_QUALITE) {
            throw new InvalidOperationException("La commande n'est pas au statut EN_CONTROLE_QUALITE (statut actuel : " + commande.getStatut() + ").");
        }

        Optional<ControleQualite> existing = controleQualiteRepository.findByCommandeTextileId(commandeId);
        if (existing.isPresent()) {
            ControleQualite cq = existing.get();
            cq.setStatut(StatutEtape.EN_COURS);
            cq.setResultat(null);
            cq.setDateControle(null);
            cq.setDateFinReelle(null);
            cq.setCommentaire(null);
            cq.setDateDebut(LocalDate.now());
            ControleQualite saved = controleQualiteRepository.save(cq);
            return qualityControlMapper.toResponse(saved);
        }

        ControleQualite cq = ControleQualite.builder()
                .statut(StatutEtape.EN_COURS)
                .resultat(null)
                .dateControle(null)
                .dateDebut(LocalDate.now())
                .commandeTextile(commande)
                .build();

        ControleQualite saved = controleQualiteRepository.save(cq);
        return qualityControlMapper.toResponse(saved);
    }

    @Override
    public QualityControlResponse validate(Long commandeId) {
        ControleQualite cq = controleQualiteRepository.findByCommandeTextileId(commandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Contrôle qualité non trouvé pour la commande : " + commandeId));

        cq.setResultat(ResultatControle.CONFORME);
        cq.setDateControle(LocalDate.now());
        cq.setDateFinReelle(LocalDate.now());
        cq.setStatut(StatutEtape.TERMINEE);

        ControleQualite saved = controleQualiteRepository.save(cq);

        CommandeTextile commande = cq.getCommandeTextile();
        commande.setStatut(StatutCommandeTextile.PRETE_LIVRAISON);
        commandeTextileRepository.save(commande);

        return qualityControlMapper.toResponse(saved);
    }

    @Override
    public QualityControlResponse reject(Long commandeId, String motif) {
        return rejectWithReprise(commandeId, motif, TypeEtape.COUTURE);
    }

    @Override
    public QualityControlResponse rejectWithReprise(Long commandeId, String motif, TypeEtape etapeReprise) {
        ControleQualite cq = controleQualiteRepository.findByCommandeTextileId(commandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Contrôle qualité non trouvé pour la commande : " + commandeId));

        cq.setResultat(ResultatControle.NON_CONFORME);
        cq.setDateControle(LocalDate.now());
        cq.setDateFinReelle(LocalDate.now());
        cq.setStatut(StatutEtape.TERMINEE);
        cq.setCommentaire(motif);

        ControleQualite saved = controleQualiteRepository.save(cq);

        productionWorkflowService.reopenStepAfterQualityReject(commandeId, etapeReprise, motif);

        return qualityControlMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public QualityControlResponse findByCommandeId(Long commandeId) {
        ControleQualite cq = controleQualiteRepository.findByCommandeTextileId(commandeId)
                .orElseThrow(() -> new ResourceNotFoundException("Contrôle qualité non trouvé pour la commande : " + commandeId));

        return qualityControlMapper.toResponse(cq);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<QualityControlQueueItemResponse> findQueue(Pageable pageable) {
        return commandeTextileRepository.findQueueByStatut(StatutCommandeTextile.EN_CONTROLE_QUALITE, pageable)
                .map(qualityControlMapper::toQueueItem);
    }
}
