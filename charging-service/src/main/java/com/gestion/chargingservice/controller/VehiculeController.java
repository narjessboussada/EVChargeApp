package com.gestion.chargingservice.controller;

import com.gestion.chargingservice.entities.Vehicule;
import com.gestion.chargingservice.security.JwtUtil;
import com.gestion.chargingservice.service.IServiceVehicule;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
public class VehiculeController {

    private final IServiceVehicule serviceVehicule;

    public VehiculeController(IServiceVehicule serviceVehicule) {
        this.serviceVehicule = serviceVehicule;
    }

    // POST /api/vehicules : le proprietaire est l'utilisateur du token
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule ajouter(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Vehicule vehicule) {
        return serviceVehicule.ajouter(JwtUtil.userId(jwt), vehicule);
    }

    // GET /api/vehicules : mes vehicules uniquement
    @GetMapping
    public List<Vehicule> mesVehicules(@AuthenticationPrincipal Jwt jwt) {
        return serviceVehicule.mesVehicules(JwtUtil.userId(jwt));
    }

    // GET /api/vehicules/1 : 404 si inexistant, 403 s'il appartient a quelqu'un d'autre
    @GetMapping("/{id}")
    public Vehicule trouver(@AuthenticationPrincipal Jwt jwt, @PathVariable int id) {
        return serviceVehicule.trouverPourUtilisateur(id, JwtUtil.userId(jwt));
    }

    // DELETE /api/vehicules/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@AuthenticationPrincipal Jwt jwt, @PathVariable int id) {
        serviceVehicule.supprimer(id, JwtUtil.userId(jwt));
    }
}