package com.gestion.stationservice.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "borne")
@Getter @Setter @NoArgsConstructor
public class Borne {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String code;

    @Enumerated(EnumType.STRING)
    private TypeConnecteur type;

    @Column(name = "puissance_kw")
    private double puissanceKw;

    @Enumerated(EnumType.STRING)
    private StatutBorne statut = StatutBorne.DISPONIBLE;

    @ManyToOne
    @JoinColumn(name = "station_id")
    private Station station;
}