package com.gestion.chargingservice.service;

import com.gestion.chargingservice.dto.DemarrerSessionRequest;
import com.gestion.chargingservice.entities.SessionRecharge;

import java.util.List;

public interface IServiceSession {

    SessionRecharge demarrer(int userId, DemarrerSessionRequest demande);

    // email : lu dans le JWT, il servira a notifier l'utilisateur
    SessionRecharge terminer(int sessionId, int userId, String email, double energieKwh);

    List<SessionRecharge> mesSessions(int userId);

    List<SessionRecharge> toutes();
}