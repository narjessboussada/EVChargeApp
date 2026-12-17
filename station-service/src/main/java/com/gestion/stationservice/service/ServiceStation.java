package com.gestion.stationservice.service;

import com.gestion.stationservice.entities.Station;
import com.gestion.stationservice.repository.StationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ServiceStation implements IServiceStation{
    private final StationRepository stationRepository;

    public ServiceStation(StationRepository stationRepository) {
        this.stationRepository = stationRepository;
    }

    @Override
    public Station creerStation(Station station) {
        return stationRepository.save(station);
    }

    @Override
    public List<Station> listerStations() {
        return stationRepository.findAll();    }

    @Override
    public Station trouverStation(int id) {
        return stationRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Station introuvable : " + id));
    }

    @Override
    public Station modifierStation(int id, Station donnees) {
        Station station = trouverStation(id);
        station.setNom(donnees.getNom());
        station.setAdresse(donnees.getAdresse());
        station.setLatitude(donnees.getLatitude());
        station.setLongitude(donnees.getLongitude());
        return stationRepository.save(station);
    }


    @Override
    public void supprimerStation(int id) {
        stationRepository.delete(trouverStation(id));
    }


}
