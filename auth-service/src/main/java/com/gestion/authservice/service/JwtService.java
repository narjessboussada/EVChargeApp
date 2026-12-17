package com.gestion.authservice.service;

import com.gestion.authservice.entities.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

// Genere les JWT
@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final long dureeMinutes;

    public JwtService(JwtEncoder encoder, @Value("${app.jwt.expiration-minutes}") long dureeMinutes) {
        this.encoder = encoder;
        this.dureeMinutes = dureeMinutes;
    }

    public String generer(User user) {
        Instant maintenant = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getEmail())                       // "sub" : qui est l'utilisateur
                .issuedAt(maintenant)                           // "iat" : date de creation
                .expiresAt(maintenant.plus(Duration.ofMinutes(dureeMinutes))) // "exp" : date d'expiration
                .claim("userId", user.getId())
                .claim("role", user.getRole().name())
                .build();
        JwsHeader entete = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(entete, claims)).getTokenValue();
    }
}