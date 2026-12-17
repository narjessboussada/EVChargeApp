package com.gestion.authservice.dto;

// Reponse renvoyee apres inscription ou connexion
public record AuthResponse(String token, String type, String email, String role) {
}