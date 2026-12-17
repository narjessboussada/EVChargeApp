package com.gestion.chargingservice.service;

import com.gestion.chargingservice.entities.Vehicule;

import java.util.List;

public interface IServiceVehicule {

    Vehicule ajouter(int userId, Vehicule vehicule);

    List<Vehicule> mesVehicules(int userId);

    // Verifie que le vehicule existe et appartient a l'utilisateur
    Vehicule trouverPourUtilisateur(int id, int userId);

    void supprimer(int id, int userId);
}