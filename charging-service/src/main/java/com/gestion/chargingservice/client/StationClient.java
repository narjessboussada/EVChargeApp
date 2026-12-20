package com.gestion.chargingservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

// "station-service" est le nom du service dans Eureka : Feign le retrouve tout seul
// (pas d'adresse ni de port ecrits en dur)
@FeignClient(name = "station-service")
public interface StationClient {

    @GetMapping("/api/bornes/{id}")
    BorneDto trouverBorne(@PathVariable("id") int id);

    @PutMapping("/api/bornes/{id}/statut")
    BorneDto changerStatut(@PathVariable("id") int id, @RequestParam("valeur") String valeur);
}