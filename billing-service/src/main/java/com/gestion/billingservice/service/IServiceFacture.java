package com.gestion.billingservice.service;

import com.gestion.billingservice.dto.CreerFactureRequest;
import com.gestion.billingservice.entities.Facture;

import java.util.List;

public interface IServiceFacture {

    // Calcule le montant et enregistre la facture d'une session
    Facture creer(CreerFactureRequest demande);

    List<Facture> mesFactures(int userId);

    // Une facture n'est visible que par son proprietaire ou par un ADMIN
    Facture trouver(int id, int userId, boolean admin);

    List<Facture> toutes();
}