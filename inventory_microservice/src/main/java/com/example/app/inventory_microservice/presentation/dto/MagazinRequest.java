package com.example.app.inventory_microservice.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MagazinRequest(
        @NotBlank(message = "Numele magazinului este obligatoriu.")
        @Size(max = 100)
        String nume,

        @NotBlank(message = "Adresa magazinului este obligatorie.")
        @Size(max = 255)
        String adresa,

        @NotBlank(message = "Orasul este obligatoriu.")
        @Size(max = 50)
        String oras
) {
}
