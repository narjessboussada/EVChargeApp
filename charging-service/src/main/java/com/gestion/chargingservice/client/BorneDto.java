package com.gestion.chargingservice.client;

// Reponse de station-service (les autres champs du JSON sont ignores)
public record BorneDto(int id, String code, String statut) {
}