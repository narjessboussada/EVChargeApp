package com.gestion.stationservice.service;

import com.gestion.stationservice.entities.Borne;
import com.gestion.stationservice.entities.StatutBorne;
import com.gestion.stationservice.repository.BorneRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
@Service
public class ServiceBorne implements IServiceBorne {
    private final BorneRepository borneRepository;
    private final IServiceStation serviceStation;

    public ServiceBorne(BorneRepository borneRepository, IServiceStation serviceStation) {
        this.borneRepository = borneRepository;
        this.serviceStation = serviceStation;
    }

    @Override
    public Borne ajouterBorne(int stationId, Borne borne) {
        borne.setStation(serviceStation.trouverStation(stationId));
        return borneRepository.save(borne);
    }

    @Override
    public Borne trouverBorne(int id) {
        return borneRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Borne introuvable : " + id));

    }

    @Override
    public List<Borne> listerBornesDeStation(int stationId) {
        serviceStation.trouverStation(stationId); // leve une 404 si la station n'existe pas
        return borneRepository.findByStationId(stationId);
    }

    @Override
    public List<Borne> listerBornes(StatutBorne statut) {
        return statut == null ? borneRepository.findAll() : borneRepository.findByStatut(statut);

    }

    @Override
    public Borne changerStatut(int id, StatutBorne statut) {
        Borne borne = trouverBorne(id);
        borne.setStatut(statut);
        return borneRepository.save(borne);
    }

    @Override
    public void supprimerBorne(int id) {
        borneRepository.delete(trouverBorne(id));

    }
}
