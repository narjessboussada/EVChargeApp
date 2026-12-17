package com.gestion.stationservice.controller;

import com.gestion.stationservice.entities.Station;
import com.gestion.stationservice.service.IServiceStation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
public class StationRestController {

    private final IServiceStation serviceStation;

    public StationRestController(IServiceStation serviceStation) {
        this.serviceStation = serviceStation;
    }

    // POST /api/stations
    // @RequestBody : indique a Spring de lire le JSON du corps de la requete
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Station creer(@Valid @RequestBody Station station) {
        return serviceStation.creerStation(station);
    }

    // GET /api/stations
    @GetMapping
    public List<Station> lister() {
        return serviceStation.listerStations();
    }

    // GET /api/stations/1
    @GetMapping("/{id}")
    public Station trouver(@PathVariable int id) {
        return serviceStation.trouverStation(id);
    }

    // PUT /api/stations/1
    @PutMapping("/{id}")
    public Station modifier(@PathVariable int id, @Valid @RequestBody Station station) {
        return serviceStation.modifierStation(id, station);
    }

    // DELETE /api/stations/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable int id) {
        serviceStation.supprimerStation(id);
    }
}