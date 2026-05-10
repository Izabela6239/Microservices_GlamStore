package com.example.app.sales_microservice.presentation.dto;

import com.example.app.sales_microservice.domain.model.MetodaPlata;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record VanzareRequest(
        @NotNull(message = "Id-ul magazinului este obligatoriu.")
        Integer idMagazin,

        @NotNull(message = "Metoda de plata este obligatorie.")
        MetodaPlata metodaPlata,

        @Valid
        @NotEmpty(message = "Vanzarea trebuie sa contina cel putin un produs.")
        List<ItemVanzareRequest> iteme
) {
}
