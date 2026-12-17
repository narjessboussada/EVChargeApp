package com.gestion.chargingservice.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Vehicule electrique d'un utilisateur
@Entity
@Table(name = "vehicule")
@Getter @Setter @NoArgsConstructor
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    // Id de l'utilisateur (auth-service) : renseigne depuis le JWT, jamais par le client
    @Column(name = "user_id", nullable = false)
    private int userId;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String immatriculation;

    @NotBlank
    private String modele;

    @Column(name = "capacite_kwh")
    private double capaciteKwh;
}