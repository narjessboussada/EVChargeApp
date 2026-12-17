package com.gestion.stationservice.repository;

import com.gestion.stationservice.entities.Station;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StationRepository extends JpaRepository<Station, Integer
        > {
}
