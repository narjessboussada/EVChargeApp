package com.gestion.billingservice.service;

import com.gestion.billingservice.entities.Tarif;

public interface IServiceTarif {

    Tarif obtenir();

    Tarif modifier(Tarif donnees);
}