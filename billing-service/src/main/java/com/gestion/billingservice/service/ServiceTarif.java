package com.gestion.billingservice.service;

import com.gestion.billingservice.entities.Tarif;
import com.gestion.billingservice.repository.TarifRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ServiceTarif implements IServiceTarif {

    private final TarifRepository tarifRepository;

    public ServiceTarif(TarifRepository tarifRepository) {
        this.tarifRepository = tarifRepository;
    }

    // Il n'y a qu'un seul tarif en vigueur : la ligne creee par le script SQL
    @Override
    public Tarif obtenir() {
        return tarifRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun tarif configure"));
    }

    @Override
    public Tarif modifier(Tarif donnees) {
        Tarif tarif = obtenir();
        tarif.setPrixKwhHeuresPleines(donnees.getPrixKwhHeuresPleines());
        tarif.setPrixKwhHeuresCreuses(donnees.getPrixKwhHeuresCreuses());
        return tarifRepository.save(tarif);
    }
}