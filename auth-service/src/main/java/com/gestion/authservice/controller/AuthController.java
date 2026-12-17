package com.gestion.authservice.controller;

import com.gestion.authservice.dto.AuthResponse;
import com.gestion.authservice.dto.SigninRequest;
import com.gestion.authservice.dto.SignupRequest;
import com.gestion.authservice.service.IServiceAuth;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final IServiceAuth serviceAuth;

    public AuthController(IServiceAuth serviceAuth) {
        this.serviceAuth = serviceAuth;
    }

    // POST /auth/signup
    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse signup(@Valid @RequestBody SignupRequest demande) {
        return serviceAuth.signup(demande);
    }

    // POST /auth/signin
    @PostMapping("/signin")
    public AuthResponse signin(@Valid @RequestBody SigninRequest demande) {
        return serviceAuth.signin(demande);
    }

    // GET /auth/me : necessite un JWT valide, renvoie les infos contenues dans le token
    @GetMapping("/me")
    public Map<String, Object> moi(@AuthenticationPrincipal Jwt jwt) {
        return Map.of(
                "email", jwt.getSubject(),
                "userId", jwt.getClaim("userId"),
                "role", jwt.getClaim("role"));
    }
}