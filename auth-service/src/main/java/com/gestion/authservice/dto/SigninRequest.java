package com.gestion.authservice.dto;

import jakarta.validation.constraints.NotBlank;

public record SigninRequest(
        //est une annotation de validation qui vérifie qu'une valeur texte n'est ni null, ni vide ("")
        @NotBlank String email,
        @NotBlank String password) {
}