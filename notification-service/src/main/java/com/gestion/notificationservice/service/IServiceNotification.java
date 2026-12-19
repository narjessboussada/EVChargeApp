package com.gestion.notificationservice.service;

import com.gestion.notificationservice.dto.CreerNotificationRequest;
import com.gestion.notificationservice.entities.Notification;

import java.util.List;

public interface IServiceNotification {

    // Enregistre la notification ET envoie l'email (appelee plus tard par le consommateur RabbitMQ)
    Notification notifier(CreerNotificationRequest demande);

    List<Notification> mesNotifications(int userId);

    Notification marquerLue(int id, int userId);
}