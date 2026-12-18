package com.gestion.billingservice.controller;

import com.gestion.billingservice.entities.Tarif;
import com.gestion.billingservice.service.IServiceTarif;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tarifs")
public class TarifController {

    private final IServiceTarif serviceTarif;

    public TarifController(IServiceTarif serviceTarif) {
        this.serviceTarif = serviceTarif;
    }

    // GET /api/tarifs : tarif en vigueur, visible par tout utilisateur connecte
    @GetMapping
    public Tarif obtenir() {
        return serviceTarif.obtenir();
    }

    // PUT /api/tarifs : reserve a l'ADMIN
    @PutMapping
    public Tarif modifier(@Valid @RequestBody Tarif tarif) {
        return serviceTarif.modifier(tarif);
    }
}