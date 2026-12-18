package com.gestion.billingservice.service;

import com.gestion.billingservice.dto.CreerFactureRequest;
import com.gestion.billingservice.entities.Facture;
import com.gestion.billingservice.entities.Tarif;
import com.gestion.billingservice.repository.FactureRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ServiceFacture implements IServiceFacture {

    private final FactureRepository factureRepository;
    private final IServiceTarif serviceTarif;

    public ServiceFacture(FactureRepository factureRepository, IServiceTarif serviceTarif) {
        this.factureRepository = factureRepository;
        this.serviceTarif = serviceTarif;
    }

    @Override
    public Facture creer(CreerFactureRequest demande) {
        // Une seule facture par session
        if (factureRepository.existsBySessionId(demande.sessionId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette session est deja facturee");
        }

        Tarif tarif = serviceTarif.obtenir();

        // Heures creuses : de 22h a 6h, d'apres l'heure de debut de la session
        int heure = demande.debut().getHour();
        boolean heuresCreuses = heure >= 22 || heure < 6;
        double prixKwh = heuresCreuses ? tarif.getPrixKwhHeuresCreuses() : tarif.getPrixKwhHeuresPleines();

        // Montant arrondi a 2 decimales
        double montant = Math.round(demande.energieKwh() * prixKwh * 100.0) / 100.0;

        Facture facture = new Facture();
        facture.setSessionId(demande.sessionId());
        facture.setUserId(demande.userId());
        facture.setEnergieKwh(demande.energieKwh());
        facture.setMontant(montant);
        facture.setDateEmission(LocalDateTime.now());
        facture.setTarif(tarif);
        return factureRepository.save(facture);
    }

    @Override
    public List<Facture> mesFactures(int userId) {
        return factureRepository.findByUserId(userId);
    }

    @Override
    public Facture trouver(int id, int userId, boolean admin) {
        Facture facture = factureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Facture introuvable : " + id));
        if (!admin && facture.getUserId() != userId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette facture ne vous appartient pas");
        }
        return facture;
    }

    @Override
    public List<Facture> toutes() {
        return factureRepository.findAll();
    }
}