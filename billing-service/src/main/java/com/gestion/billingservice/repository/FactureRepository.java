package com.gestion.billingservice.repository;

import com.gestion.billingservice.entities.Facture;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FactureRepository extends JpaRepository<Facture, Integer> {

    List<Facture> findByUserId(int userId);

    boolean existsBySessionId(int sessionId);
}