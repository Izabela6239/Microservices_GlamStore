package com.example.app.catalog_microservice.presentation.dto;

public record ImagineProdusResponse(
        Integer idImagine,
        String urlImagine,
        String descriereAlternativa
) {
}
