package com.example.app.catalog_microservice.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record ProdusCosmeticRequest(
        @NotBlank(message = "Denumirea este obligatorie.")
        @Size(max = 100, message = "Denumirea poate avea cel mult 100 de caractere.")
        String denumire,

        @NotBlank(message = "Producatorul este obligatoriu.")
        @Size(max = 100, message = "Producatorul poate avea cel mult 100 de caractere.")
        String producator,

        @NotNull(message = "Pretul de achizitie este obligatoriu.")
        @DecimalMin(value = "0.00", inclusive = false, message = "Pretul de achizitie trebuie sa fie pozitiv.")
        BigDecimal pretAchizitie,

        @NotNull(message = "Pretul de vanzare este obligatoriu.")
        @DecimalMin(value = "0.00", inclusive = false, message = "Pretul de vanzare trebuie sa fie pozitiv.")
        BigDecimal pretVanzare,

        String descriere,

        @Valid
        List<ImagineProdusRequest> imagini
) {
}
