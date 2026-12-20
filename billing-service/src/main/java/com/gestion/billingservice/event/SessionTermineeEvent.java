package com.gestion.billingservice.event;

public record SessionTermineeEvent(
        int sessionId,
        int userId,
        String email,
        double energieKwh,
        String debut) {
}