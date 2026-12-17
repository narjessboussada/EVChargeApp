package com.gestion.chargingservice.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// Une session de recharge : un vehicule branche sur une borne
@Entity
@Table(name = "session_recharge")
@Getter @Setter @NoArgsConstructor
public class SessionRecharge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "user_id", nullable = false)
    private int userId;

    @Column(name = "vehicule_id", nullable = false)
    private int vehiculeId;

    // Id de la borne (station-service) : reference par identifiant, sans cle etrangere
    @Column(name = "borne_id", nullable = false)
    private int borneId;

    @Column(nullable = false)
    private LocalDateTime debut;

    private LocalDateTime fin;

    @Column(name = "energie_kwh")
    private double energieKwh;

    @Enumerated(EnumType.STRING)
    private StatutSession statut = StatutSession.EN_COURS;
}