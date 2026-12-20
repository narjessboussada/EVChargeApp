package com.gestion.chargingservice.service;

import com.gestion.chargingservice.config.RabbitConfig;
import com.gestion.chargingservice.dto.DemarrerSessionRequest;
import com.gestion.chargingservice.entities.SessionRecharge;
import com.gestion.chargingservice.entities.StatutSession;
import com.gestion.chargingservice.event.SessionTermineeEvent;
import com.gestion.chargingservice.repository.SessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ServiceSession implements IServiceSession {

    private static final Logger log = LoggerFactory.getLogger(ServiceSession.class);

    private final SessionRepository sessionRepository;
    private final IServiceVehicule serviceVehicule;
    private final RabbitTemplate rabbitTemplate;

    public ServiceSession(SessionRepository sessionRepository,
                          IServiceVehicule serviceVehicule,
                          RabbitTemplate rabbitTemplate) {
        this.sessionRepository = sessionRepository;
        this.serviceVehicule = serviceVehicule;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public SessionRecharge demarrer(int userId, DemarrerSessionRequest demande) {
        // Le vehicule doit exister et appartenir a l'utilisateur connecte
        serviceVehicule.trouverPourUtilisateur(demande.vehiculeId(), userId);

        if (sessionRepository.existsByVehiculeIdAndStatut(demande.vehiculeId(), StatutSession.EN_COURS)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce vehicule a deja une recharge en cours");
        }
        if (sessionRepository.existsByBorneIdAndStatut(demande.borneId(), StatutSession.EN_COURS)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette borne est deja utilisee");
        }

        // TODO (communication synchrone, OpenFeign) : verifier aupres de station-service
        // que la borne existe et est DISPONIBLE, puis la passer a OCCUPEE.

        SessionRecharge session = new SessionRecharge();
        session.setUserId(userId);
        session.setVehiculeId(demande.vehiculeId());
        session.setBorneId(demande.borneId());
        session.setDebut(LocalDateTime.now());
        session.setStatut(StatutSession.EN_COURS);
        return sessionRepository.save(session);
    }

    @Override
    public SessionRecharge terminer(int sessionId, int userId, String email, double energieKwh) {
        SessionRecharge session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Session introuvable : " + sessionId));
        if (session.getUserId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette session ne vous appartient pas");
        }
        if (session.getStatut() == StatutSession.TERMINEE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette session est deja terminee");
        }
        if (energieKwh <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "L'energie doit etre positive");
        }

        session.setFin(LocalDateTime.now());
        session.setEnergieKwh(energieKwh);
        session.setStatut(StatutSession.TERMINEE);
        SessionRecharge enregistree = sessionRepository.save(session);

        // TODO (communication synchrone) : remettre la borne a DISPONIBLE.

        // COMMUNICATION ASYNCHRONE : on publie l'evenement, puis on repond sans attendre la facture
        SessionTermineeEvent evenement = new SessionTermineeEvent(
                enregistree.getId(), userId, email, energieKwh, session.getDebut().toString());
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.KEY_SESSION, evenement);
            log.info("Evenement publie : session {} terminee", enregistree.getId());
        } catch (AmqpException e) {
            // La session est deja terminee : une panne de RabbitMQ ne doit pas annuler la reponse
            log.warn("RabbitMQ indisponible, evenement non publie pour la session {} : {}",
                    enregistree.getId(), e.getMessage());
        }
        return enregistree;
    }

    @Override
    public List<SessionRecharge> mesSessions(int userId) {
        return sessionRepository.findByUserId(userId);
    }

    @Override
    public List<SessionRecharge> toutes() {
        return sessionRepository.findAll();
    }
}