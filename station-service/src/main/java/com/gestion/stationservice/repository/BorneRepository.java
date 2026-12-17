package com.gestion.stationservice.repository;

import com.gestion.stationservice.entities.Borne;
import com.gestion.stationservice.entities.StatutBorne;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorneRepository extends JpaRepository<Borne,Integer> {

    // Requetes derivees : Spring genere le SQL a partir du nom de la methode
    List<Borne> findByStatut(StatutBorne statut);

    List<Borne> findByStationId(int stationId);
}
