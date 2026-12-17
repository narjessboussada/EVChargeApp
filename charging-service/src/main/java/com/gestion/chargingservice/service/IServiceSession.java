package com.gestion.chargingservice.service;

import com.gestion.chargingservice.dto.DemarrerSessionRequest;
import com.gestion.chargingservice.entities.SessionRecharge;

import java.util.List;

public interface IServiceSession {

    SessionRecharge demarrer(int userId, DemarrerSessionRequest demande);

    SessionRecharge terminer(int sessionId, int userId, double energieKwh);

    List<SessionRecharge> mesSessions(int userId);

    // Reserve a l'ADMIN
    List<SessionRecharge> toutes();
}