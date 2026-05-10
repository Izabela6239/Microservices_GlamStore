package com.example.app.catalog_microservice.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ImagineProdusRequest(
        Integer idImagine,

        @NotBlank(message = "URL-ul imaginii este obligatoriu.")
        @Size(max = 255, message = "URL-ul imaginii poate avea cel mult 255 de caractere.")
        @Pattern(regexp = "https?://.+", message = "URL-ul imaginii trebuie sa inceapa cu http:// sau https://.")
        String urlImagine,

        @Size(max = 100, message = "Descrierea alternativa poate avea cel mult 100 de caractere.")
        String descriereAlternativa
) {
}
