package com.gestion.stationservice.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

// Pas de @AllArgsConstructor : Jackson utilise le constructeur vide et les setters
@Entity
@Table(name = "station")
@Getter @Setter @NoArgsConstructor
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank
    private String nom;

    private String adresse;

    private double latitude;

    private double longitude;

    @JsonIgnore
    @OneToMany(mappedBy = "station", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Borne> bornes = new ArrayList<>();
}