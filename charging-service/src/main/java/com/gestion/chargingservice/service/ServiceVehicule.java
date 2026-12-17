package com.gestion.chargingservice.service;

import com.gestion.chargingservice.entities.Vehicule;
import com.gestion.chargingservice.repository.VehiculeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ServiceVehicule implements IServiceVehicule {

    private final VehiculeRepository vehiculeRepository;

    public ServiceVehicule(VehiculeRepository vehiculeRepository) {
        this.vehiculeRepository = vehiculeRepository;
    }

    @Override
    public Vehicule ajouter(int userId, Vehicule vehicule) {
        vehicule.setUserId(userId); // le proprietaire vient du token
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public List<Vehicule> mesVehicules(int userId) {
        return vehiculeRepository.findByUserId(userId);
    }

    @Override
    public Vehicule trouverPourUtilisateur(int id, int userId) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicule introuvable : " + id));
        if (vehicule.getUserId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce vehicule ne vous appartient pas");
        }
        return vehicule;
    }

    @Override
    public void supprimer(int id, int userId) {
        vehiculeRepository.delete(trouverPourUtilisateur(id, userId));
    }
}