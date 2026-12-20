package com.gestion.chargingservice.service;

import com.gestion.chargingservice.client.BorneDto;
import com.gestion.chargingservice.client.StationClient;
import com.gestion.chargingservice.config.RabbitConfig;
import com.gestion.chargingservice.dto.DemarrerSessionRequest;
import com.gestion.chargingservice.entities.SessionRecharge;
import com.gestion.chargingservice.entities.StatutSession;
import com.gestion.chargingservice.event.SessionTermineeEvent;
import com.gestion.chargingservice.repository.SessionRepository;
import feign.FeignException;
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
    private final StationClient stationClient;

    public ServiceSession(SessionRepository sessionRepository,
                          IServiceVehicule serviceVehicule,
                          RabbitTemplate rabbitTemplate,
                          StationClient stationClient) {
        this.sessionRepository = sessionRepository;
        this.serviceVehicule = serviceVehicule;
        this.rabbitTemplate = rabbitTemplate;
        this.stationClient = stationClient;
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

        // COMMUNICATION SYNCHRONE (OpenFeign) : la decision depend de la reponse de station-service
        BorneDto borne = trouverBorne(demande.borneId());
        if (!"DISPONIBLE".equals(borne.statut())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Borne non disponible (statut : " + borne.statut() + ")");
        }
        changerStatutBorne(demande.borneId(), "OCCUPEE");

        try {
            SessionRecharge session = new SessionRecharge();
            session.setUserId(userId);
            session.setVehiculeId(demande.vehiculeId());
            session.setBorneId(demande.borneId());
            session.setDebut(LocalDateTime.now());
            session.setStatut(StatutSession.EN_COURS);
            return sessionRepository.save(session);
        } catch (RuntimeException e) {
            // L'enregistrement a echoue : on libere la borne pour ne pas la bloquer
            libererBorne(demande.borneId());
            throw e;
        }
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

        // COMMUNICATION SYNCHRONE : la borne redevient disponible
        libererBorne(session.getBorneId());

        // COMMUNICATION ASYNCHRONE (RabbitMQ) : on publie l'evenement sans attendre la facture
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

    // ----- Appels vers station-service -----

    private BorneDto trouverBorne(int borneId) {
        try {
            return stationClient.trouverBorne(borneId);
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Borne introuvable : " + borneId);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "station-service indisponible");
        }
    }

    private void changerStatutBorne(int borneId, String statut) {
        try {
            stationClient.changerStatut(borneId, statut);
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Impossible de mettre a jour la borne");
        }
    }

    // La session est deja terminee : un echec ici ne doit pas l'annuler, on le journalise
    private void libererBorne(int borneId) {
        try {
            stationClient.changerStatut(borneId, "DISPONIBLE");
        } catch (FeignException e) {
            log.warn("Borne {} non remise a DISPONIBLE : {}", borneId, e.getMessage());
        }
    }
}