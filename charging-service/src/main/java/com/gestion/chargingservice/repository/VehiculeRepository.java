package com.gestion.chargingservice.repository;

import com.gestion.chargingservice.entities.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VehiculeRepository extends JpaRepository<Vehicule, Integer> {

    List<Vehicule> findByUserId(int userId);
}