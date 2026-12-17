package com.gestion.chargingservice.repository;

import com.gestion.chargingservice.entities.SessionRecharge;
import com.gestion.chargingservice.entities.StatutSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SessionRepository extends JpaRepository<SessionRecharge, Integer> {

    List<SessionRecharge> findByUserId(int userId);

    // Une borne ne peut avoir qu'une session en cours a la fois
    boolean existsByBorneIdAndStatut(int borneId, StatutSession statut);

    // Un vehicule ne peut charger que sur une borne a la fois
    boolean existsByVehiculeIdAndStatut(int vehiculeId, StatutSession statut);
}