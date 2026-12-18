package com.gestion.billingservice.controller;

import com.gestion.billingservice.dto.CreerFactureRequest;
import com.gestion.billingservice.entities.Facture;
import com.gestion.billingservice.security.JwtUtil;
import com.gestion.billingservice.service.IServiceFacture;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/factures")
public class FactureController {

    private final IServiceFacture serviceFacture;

    public FactureController(IServiceFacture serviceFacture) {
        this.serviceFacture = serviceFacture;
    }

    // POST /api/factures : ADMIN seulement (plus tard, remplace par un message RabbitMQ)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Facture creer(@Valid @RequestBody CreerFactureRequest demande) {
        return serviceFacture.creer(demande);
    }

    // GET /api/factures/mes-factures
    @GetMapping("/mes-factures")
    public List<Facture> mesFactures(@AuthenticationPrincipal Jwt jwt) {
        return serviceFacture.mesFactures(JwtUtil.userId(jwt));
    }

    // GET /api/factures/1
    @GetMapping("/{id}")
    public Facture trouver(@AuthenticationPrincipal Jwt jwt, @PathVariable int id) {
        return serviceFacture.trouver(id, JwtUtil.userId(jwt), JwtUtil.estAdmin(jwt));
    }

    // GET /api/factures : toutes les factures, ADMIN seulement
    @GetMapping
    public List<Facture> toutes() {
        return serviceFacture.toutes();
    }
}