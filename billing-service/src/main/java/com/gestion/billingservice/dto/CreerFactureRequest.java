package com.gestion.billingservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

// Donnees d'une session terminee (plus tard, elles viendront d'un message RabbitMQ)
public record CreerFactureRequest(
        @Min(1) int sessionId,
        @Min(1) int userId,
        @Positive double energieKwh,
        @NotNull LocalDateTime debut) {
}