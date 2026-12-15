package com.TPE.GestionCommandeLivraison.service.impl;

import com.TPE.GestionCommandeLivraison.dto.request.NotifyClientRequest;
import com.TPE.GestionCommandeLivraison.dto.response.NotifyClientResponse;
import com.TPE.GestionCommandeLivraison.entity.Commande;
import com.TPE.GestionCommandeLivraison.exception.ResourceNotFoundException;
import com.TPE.GestionCommandeLivraison.repository.CommandeRepository;
import com.TPE.GestionCommandeLivraison.service.NotifyClientService;
import com.TPE.GestionCommandeLivraison.util.NotificationSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class NotifyClientServiceImpl implements NotifyClientService {

    private final CommandeRepository commandeRepository;
    private final NotificationSender notificationSender;

    @Override
    public NotifyClientResponse notify(Long deliveryOrderId, NotifyClientRequest request) {
        Commande commande = commandeRepository.findById(deliveryOrderId)
                .orElseThrow(() -> new ResourceNotFoundException("Commande non trouvée avec l'id : " + deliveryOrderId));

        String destinataire = commande.getClient() != null ? commande.getClient().getEmail() : "client@system.local";
        String sujet = "Information concernant votre commande " + commande.getNumero();

        LocalDateTime now = LocalDateTime.now();
        String statutEnvoi = "SUCCES";

        try {
            boolean sent = notificationSender.sendNotification(destinataire, sujet, request.getMessage(), request.getCanal());
            if (!sent) {
                statutEnvoi = "ECHEC";
            }
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de la notification au client pour la commande " + deliveryOrderId, e);
            statutEnvoi = "ECHEC";
        }

        return NotifyClientResponse.builder()
                .dateEnvoi(now)
                .statutEnvoi(statutEnvoi)
                .build();
    }
}
