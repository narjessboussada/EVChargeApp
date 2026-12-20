package com.gestion.notificationservice.event;

public record FactureGenereeEvent(
        int factureId,
        int sessionId,
        int userId,
        String email,
        double montant,
        double energieKwh) {
}