package com.example.app.inventory_microservice.presentation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record StocRequest(
        @NotNull(message = "Id-ul produsului este obligatoriu.")
        Integer idProdus,

        @Min(value = 0, message = "Cantitatea nu poate fi negativa.")
        int cantitate
) {
}
