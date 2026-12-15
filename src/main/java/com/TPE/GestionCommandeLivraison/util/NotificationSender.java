package com.TPE.GestionCommandeLivraison.util;

import com.TPE.GestionCommandeLivraison.enumeration.CanalNotification;

public interface NotificationSender {

    boolean sendNotification(String destinataire, String sujet, String message, CanalNotification canal);
}
