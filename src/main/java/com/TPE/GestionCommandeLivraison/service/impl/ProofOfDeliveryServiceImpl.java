package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.ProofOfDeliveryRequest;
import com.TPE.GestionCommandeLivraison.dto.response.ProofOfDeliveryResponse;
import com.TPE.GestionCommandeLivraison.entity.Commande;
import com.TPE.GestionCommandeLivraison.entity.PreuveLivraison;
import com.TPE.GestionCommandeLivraison.exception.BusinessException;
import com.TPE.GestionCommandeLivraison.exception.InvalidOperationException;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.mapper.ProofOfDeliveryMapper;
import com.TPE.GestionCommandeLivraison.repository.CommandeRepository;
import com.TPE.GestionCommandeLivraison.repository.PreuveLivraisonRepository;
import com.TPE.GestionCommandeLivraison.security.CurrentUserProvider;
import com.TPE.GestionCommandeLivraison.service.ProofOfDeliveryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class ProofOfDeliveryServiceImpl implements ProofOfDeliveryService {

    private final PreuveLivraisonRepository preuveLivraisonRepository;
    private final CommandeRepository commandeRepository;
    private final ProofOfDeliveryMapper proofOfDeliveryMapper;
    private final CurrentUserProvider currentUserProvider;

    @Override
    @Transactional(readOnly = true)
    public ProofOfDeliveryResponse findByDeliveryOrderId(Long deliveryOrderId) {
        PreuveLivraison preuve = preuveLivraisonRepository.findByCommandeId(deliveryOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Aucune preuve de livraison trouvée pour la commande : " + deliveryOrderId));
        return proofOfDeliveryMapper.toResponse(preuve);
    }

    @Override
    public ProofOfDeliveryResponse recordProof(Long deliveryOrderId, Long delivererId, ProofOfDeliveryRequest request) {
        if (delivererId != null) {
            currentUserProvider.checkDelivererOwnership(delivererId);
        }

        Commande commande = commandeRepository.findById(deliveryOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + deliveryOrderId));

        if (commande.getStatut().estFinal()) {
            throw new InvalidOperationException("Impossible d'enregistrer une preuve de livraison pour une commande dans l'état final : " + commande.getStatut());
        }

        if (request.getNomReceptionnaire() == null || request.getNomReceptionnaire().isBlank()) {
            throw new BusinessException("Le nom du réceptionnaire est obligatoire.");
        }

        if (request.getCodeConfirmation() == null || request.getCodeConfirmation().isBlank()) {
            throw new BusinessException("Le code de confirmation à 6 chiffres est obligatoire.");
        }

        // 1. Vérification stricte du code de confirmation à 6 chiffres
        String codeAttendu = commande.getCodeConfirmationLivraison();
        if (codeAttendu != null && !codeAttendu.isBlank()) {
            if (!codeAttendu.trim().equalsIgnoreCase(request.getCodeConfirmation().trim())) {
                throw new BusinessException("Validation échouée : le code de confirmation saisi (" + request.getCodeConfirmation() + ") est incorrect.");
            }
        }

        // 2. Vérification stricte de la référence de signature unique du client
        String sigAttendue = commande.getReferenceSignature();
        if (sigAttendue != null && !sigAttendue.isBlank()) {
            String sigSaisie = request.getSignatureUrl();
            if (sigSaisie == null || sigSaisie.isBlank() || !sigAttendue.trim().equalsIgnoreCase(sigSaisie.trim())) {
                throw new BusinessException("Validation échouée : la référence de signature saisie (" + sigSaisie + ") est incorrecte.");
            }
        }

        PreuveLivraison preuve = preuveLivraisonRepository.findByCommandeId(deliveryOrderId)
                .orElseGet(() -> PreuveLivraison.builder()
                        .commande(commande)
                        .build());

        preuve.setDateHeure(LocalDateTime.now());
        preuve.setNomReceptionnaire(request.getNomReceptionnaire().trim());
        preuve.setCodeConfirmation(request.getCodeConfirmation().trim());
        preuve.setSignatureUrl(request.getSignatureUrl() != null ? request.getSignatureUrl().trim() : null);
        preuve.setCommentaire(request.getCommentaire());

        PreuveLivraison saved = preuveLivraisonRepository.save(preuve);
        commande.setPreuveLivraison(saved);
        commandeRepository.save(commande);

        return proofOfDeliveryMapper.toResponse(saved);
    }
}
