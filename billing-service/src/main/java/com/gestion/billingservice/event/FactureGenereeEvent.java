package com.gestion.billingservice.event;

// Message publie quand une facture vient d'etre creee
public record FactureGenereeEvent(
        int factureId,
        int sessionId,
        int userId,
        String email,
        double montant,
        double energieKwh) {
}