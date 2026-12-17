package com.gestion.stationservice.controller;

import com.gestion.stationservice.entities.Borne;
import com.gestion.stationservice.entities.StatutBorne;
import com.gestion.stationservice.service.IServiceBorne;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BorneRestController {

    private final IServiceBorne serviceBorne;

    public BorneRestController(IServiceBorne serviceBorne) {
        this.serviceBorne = serviceBorne;
    }

    // POST /api/stations/1/bornes
    @PostMapping("/stations/{stationId}/bornes")
    @ResponseStatus(HttpStatus.CREATED)
    public Borne ajouter(@PathVariable int stationId, @Valid @RequestBody Borne borne) {
        return serviceBorne.ajouterBorne(stationId, borne);
    }

    // GET /api/stations/1/bornes
    @GetMapping("/stations/{stationId}/bornes")
    public List<Borne> bornesDeStation(@PathVariable int stationId) {
        return serviceBorne.listerBornesDeStation(stationId);
    }

    // GET /api/bornes ou GET /api/bornes?statut=DISPONIBLE
    @GetMapping("/bornes")
    public List<Borne> lister(@RequestParam(required = false) StatutBorne statut) {
        return serviceBorne.listerBornes(statut);
    }

    // GET /api/bornes/1 : sera utilise par charging-service pour verifier la borne
    @GetMapping("/bornes/{id}")
    public Borne trouver(@PathVariable int id) {
        return serviceBorne.trouverBorne(id);
    }

    // PUT /api/bornes/1/statut?valeur=OCCUPEE
    @PutMapping("/bornes/{id}/statut")
    public Borne changerStatut(@PathVariable int id, @RequestParam StatutBorne valeur) {
        return serviceBorne.changerStatut(id, valeur);
    }

    // DELETE /api/bornes/1
    @DeleteMapping("/bornes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable int id) {
        serviceBorne.supprimerBorne(id);
    }
}