package com.gestion.chargingservice.event;

// Message publie quand une session de recharge se termine
public record SessionTermineeEvent(
        int sessionId,
        int userId,
        String email,
        double energieKwh,
        String debut) {   // date de debut au format ISO, ex : 2026-12-19T14:30:00
}