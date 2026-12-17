package com.gestion.chargingservice.service;

import com.gestion.chargingservice.dto.DemarrerSessionRequest;
import com.gestion.chargingservice.entities.SessionRecharge;
import com.gestion.chargingservice.entities.StatutSession;
import com.gestion.chargingservice.repository.SessionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ServiceSession implements IServiceSession {

    private final SessionRepository sessionRepository;
    private final IServiceVehicule serviceVehicule;

    public ServiceSession(SessionRepository sessionRepository, IServiceVehicule serviceVehicule) {
        this.sessionRepository = sessionRepository;
        this.serviceVehicule = serviceVehicule;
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
    public SessionRecharge terminer(int sessionId, int userId, double energieKwh) {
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
        // TODO (communication asynchrone, RabbitMQ) : publier SessionTermineeEvent
        // pour que billing-service calcule la facture.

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