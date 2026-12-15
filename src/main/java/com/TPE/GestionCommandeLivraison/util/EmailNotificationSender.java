package com.TPE.GestionCommandeLivraison.util;

import com.TPE.GestionCommandeLivraison.enumeration.CanalNotification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailNotificationSender implements NotificationSender {

    @Override
    public boolean sendNotification(String destinataire, String sujet, String message, CanalNotification canal) {
        log.info("Envoi notification via canal [{}] à destination de [{}] - Sujet : [{}] - Contenu : {}",
                canal, destinataire, sujet, message);
        return true;
    }
}
