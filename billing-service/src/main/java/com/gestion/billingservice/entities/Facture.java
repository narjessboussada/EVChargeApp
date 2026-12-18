package com.gestion.billingservice.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// Facture d'une session de recharge
@Entity
@Table(name = "facture")
@Getter @Setter @NoArgsConstructor
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // References par identifiant vers charging-service et auth-service (autres bases)
    @Column(name = "session_id", nullable = false, unique = true)
    private int sessionId;

    @Column(name = "user_id", nullable = false)
    private int userId;

    @Column(name = "energie_kwh")
    private double energieKwh;

    private double montant;

    @Column(name = "date_emission")
    private LocalDateTime dateEmission;

    // Un tarif peut apparaitre sur plusieurs factures (meme service, donc vraie cle etrangere)
    @ManyToOne
    @JoinColumn(name = "tarif_id")
    private Tarif tarif;
}