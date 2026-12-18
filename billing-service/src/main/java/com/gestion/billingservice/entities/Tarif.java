package com.gestion.billingservice.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Prix du kWh, en heures pleines et en heures creuses
@Entity
@Table(name = "tarif")
@Getter @Setter @NoArgsConstructor
public class Tarif {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Positive
    @Column(name = "prix_kwh_heures_pleines")
    private double prixKwhHeuresPleines;

    @Positive
    @Column(name = "prix_kwh_heures_creuses")
    private double prixKwhHeuresCreuses;
}