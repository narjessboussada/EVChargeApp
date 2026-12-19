package com.gestion.notificationservice.service;

import com.gestion.notificationservice.dto.CreerNotificationRequest;
import com.gestion.notificationservice.entities.Notification;
import com.gestion.notificationservice.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ServiceNotification implements IServiceNotification {

    private static final Logger log = LoggerFactory.getLogger(ServiceNotification.class);

    private final NotificationRepository notificationRepository;
    private final JavaMailSender mailSender;
    private final String expediteur;

    public ServiceNotification(NotificationRepository notificationRepository,
                               JavaMailSender mailSender,
                               @Value("${app.mail.from}") String expediteur) {
        this.notificationRepository = notificationRepository;
        this.mailSender = mailSender;
        this.expediteur = expediteur;
    }

    @Override
    public Notification notifier(CreerNotificationRequest demande) {
        // 1. Enregistre d'abord la notification en base
        Notification notification = new Notification();
        notification.setUserId(demande.userId());
        notification.setEmail(demande.email());
        notification.setMessage(demande.message());
        notification.setLue(false);
        notification.setDate(LocalDateTime.now());
        Notification enregistree = notificationRepository.save(notification);

        // 2. Envoie l'email. Un echec d'envoi ne doit pas faire perdre la notification
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(expediteur);
            mail.setTo(demande.email());
            mail.setSubject("EVCharge - Nouvelle notification");
            mail.setText(demande.message());
            mailSender.send(mail);
        } catch (Exception e) {
            log.warn("Email non envoye a {} : {}", demande.email(), e.getMessage());
        }
        return enregistree;
    }

    @Override
    public List<Notification> mesNotifications(int userId) {
        return notificationRepository.findByUserIdOrderByDateDesc(userId);
    }

    @Override
    public Notification marquerLue(int id, int userId) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification introuvable : " + id));
        if (notification.getUserId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette notification ne vous appartient pas");
        }
        notification.setLue(true);
        return notificationRepository.save(notification);
    }
}