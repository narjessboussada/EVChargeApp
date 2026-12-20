package com.gestion.billingservice.listener;

import com.gestion.billingservice.config.RabbitConfig;
import com.gestion.billingservice.dto.CreerFactureRequest;
import com.gestion.billingservice.entities.Facture;
import com.gestion.billingservice.event.FactureGenereeEvent;
import com.gestion.billingservice.event.SessionTermineeEvent;
import com.gestion.billingservice.service.IServiceFacture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

// CONSOMMATEUR de SessionTermineeEvent, puis PRODUCTEUR de FactureGenereeEvent
@Component
public class SessionTermineeListener {

    private static final Logger log = LoggerFactory.getLogger(SessionTermineeListener.class);

    private final IServiceFacture serviceFacture;
    private final RabbitTemplate rabbitTemplate;

    public SessionTermineeListener(IServiceFacture serviceFacture, RabbitTemplate rabbitTemplate) {
        this.serviceFacture = serviceFacture;
        this.rabbitTemplate = rabbitTemplate;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_SESSION)
    public void recevoir(SessionTermineeEvent evenement) {
        log.info("Message recu : session {} terminee", evenement.sessionId());

        Facture facture;
        try {
            // Meme calcul que l'endpoint manuel : tarif heures pleines / creuses
            facture = serviceFacture.creer(new CreerFactureRequest(
                    evenement.sessionId(),
                    evenement.userId(),
                    evenement.energieKwh(),
                    LocalDateTime.parse(evenement.debut())));
        } catch (ResponseStatusException e) {
            // Session deja facturee (message recu deux fois) ou tarif absent : on abandonne ce message
            log.warn("Message ignore pour la session {} : {}", evenement.sessionId(), e.getReason());
            return;
        }

        // On previent notification-service
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.KEY_FACTURE,
                new FactureGenereeEvent(facture.getId(), facture.getSessionId(), facture.getUserId(),
                        evenement.email(), facture.getMontant(), facture.getEnergieKwh()));
        log.info("Facture {} creee et evenement publie", facture.getId());
    }
}