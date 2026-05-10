package com.example.app.inventory_microservice.presentation.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record DecrementareStocRequest(
        @NotNull(message = "Id-ul produsului este obligatoriu.")
        Integer idProdus,

        @Min(value = 1, message = "Cantitatea trebuie sa fie cel putin 1.")
        int cantitate
) {
}
