package com.gestion.notificationservice.listener;

import com.gestion.notificationservice.config.RabbitConfig;
import com.gestion.notificationservice.dto.CreerNotificationRequest;
import com.gestion.notificationservice.event.FactureGenereeEvent;
import com.gestion.notificationservice.service.IServiceNotification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

// CONSOMMATEUR de FactureGenereeEvent : cree une notification ET envoie un email
@Component
public class FactureGenereeListener {

    private static final Logger log = LoggerFactory.getLogger(FactureGenereeListener.class);

    private final IServiceNotification serviceNotification;

    public FactureGenereeListener(IServiceNotification serviceNotification) {
        this.serviceNotification = serviceNotification;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE_FACTURE)
    public void recevoir(FactureGenereeEvent evenement) {
        log.info("Message recu : facture {} generee", evenement.factureId());

        String message = "Votre recharge (session " + evenement.sessionId() + ") est terminee : "
                + evenement.energieKwh() + " kWh consommes. Facture n° " + evenement.factureId()
                + " : " + evenement.montant() + " DT.";

        serviceNotification.notifier(
                new CreerNotificationRequest(evenement.userId(), evenement.email(), message));
    }
}