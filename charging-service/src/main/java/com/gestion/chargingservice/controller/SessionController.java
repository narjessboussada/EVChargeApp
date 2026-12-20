package com.gestion.chargingservice.controller;

import com.gestion.chargingservice.dto.DemarrerSessionRequest;
import com.gestion.chargingservice.entities.SessionRecharge;
import com.gestion.chargingservice.security.JwtUtil;
import com.gestion.chargingservice.service.IServiceSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    private final IServiceSession serviceSession;

    public SessionController(IServiceSession serviceSession) {
        this.serviceSession = serviceSession;
    }

    // POST /api/sessions/demarrer   corps : { "vehiculeId": 1, "borneId": 2 }
    @PostMapping("/demarrer")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionRecharge demarrer(@AuthenticationPrincipal Jwt jwt,
                                    @Valid @RequestBody DemarrerSessionRequest demande) {
        return serviceSession.demarrer(JwtUtil.userId(jwt), demande);
    }

    // POST /api/sessions/1/terminer?energieKwh=25.5
    @PostMapping("/{id}/terminer")
    public SessionRecharge terminer(@AuthenticationPrincipal Jwt jwt,
                                    @PathVariable int id,
                                    @RequestParam double energieKwh) {
        // jwt.getSubject() = l'email de l'utilisateur (claim "sub")
        return serviceSession.terminer(id, JwtUtil.userId(jwt), jwt.getSubject(), energieKwh);
    }

    // GET /api/sessions/mes-sessions
    @GetMapping("/mes-sessions")
    public List<SessionRecharge> mesSessions(@AuthenticationPrincipal Jwt jwt) {
        return serviceSession.mesSessions(JwtUtil.userId(jwt));
    }

    // GET /api/sessions : toutes les sessions, reserve a l'ADMIN (voir SecurityConfig)
    @GetMapping
    public List<SessionRecharge> toutes() {
        return serviceSession.toutes();
    }
}