package com.gestion.chargingservice.security;

import org.springframework.security.oauth2.jwt.Jwt;

public final class JwtUtil {

    private JwtUtil() {
    }

    // Lit le claim "userId" ajoute par auth-service lors du signin
    public static int userId(Jwt jwt) {
        return ((Number) jwt.getClaim("userId")).intValue();
    }
}