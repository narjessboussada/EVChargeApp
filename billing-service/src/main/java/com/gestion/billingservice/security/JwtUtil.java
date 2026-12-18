package com.gestion.billingservice.security;

import org.springframework.security.oauth2.jwt.Jwt;

public final class JwtUtil {

    private JwtUtil() {
    }

    public static int userId(Jwt jwt) {
        return ((Number) jwt.getClaim("userId")).intValue();
    }

    public static boolean estAdmin(Jwt jwt) {
        return "ADMIN".equals(jwt.getClaimAsString("role"));
    }
}