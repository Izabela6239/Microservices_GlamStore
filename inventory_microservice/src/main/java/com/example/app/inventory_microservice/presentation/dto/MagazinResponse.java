package com.example.app.inventory_microservice.presentation.dto;

public record MagazinResponse(
        Integer idMagazin,
        String nume,
        String adresa,
        String oras
) {
}
