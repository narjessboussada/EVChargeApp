package com.gestion.chargingservice.dto;

import jakarta.validation.constraints.Min;

public record DemarrerSessionRequest(
        @Min(1) int vehiculeId,
        @Min(1) int borneId) {
}