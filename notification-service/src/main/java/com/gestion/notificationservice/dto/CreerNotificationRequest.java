package com.gestion.notificationservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreerNotificationRequest(
        @Min(1) int userId,
        @NotBlank @Email String email,
        @NotBlank String message) {
}