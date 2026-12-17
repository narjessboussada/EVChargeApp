package com.gestion.stationservice.service;

import com.gestion.stationservice.entities.Borne;
import com.gestion.stationservice.entities.StatutBorne;

import java.util.List;

public interface IServiceBorne {

    Borne ajouterBorne(int stationId, Borne borne);

    Borne trouverBorne(int id);

    List<Borne> listerBornesDeStation(int stationId);

    // statut = null : toutes les bornes, sinon filtre sur le statut
    List<Borne> listerBornes(StatutBorne statut);

    // Sera appelee plus tard par charging-service (OpenFeign)
    Borne changerStatut(int id, StatutBorne statut);

    void supprimerBorne(int id);
}