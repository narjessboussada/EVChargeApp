package com.gestion.billingservice.repository;

import com.gestion.billingservice.entities.Tarif;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TarifRepository extends JpaRepository<Tarif, Integer> {
}