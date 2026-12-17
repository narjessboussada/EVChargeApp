package com.gestion.stationservice.service;

import com.gestion.stationservice.entities.Station;

import java.util.List;

public interface IServiceStation {
    Station creerStation(Station station);

    List<Station> listerStations();

    Station trouverStation(int id);

    Station modifierStation(int id, Station donnees);

    void supprimerStation(int id);
}
