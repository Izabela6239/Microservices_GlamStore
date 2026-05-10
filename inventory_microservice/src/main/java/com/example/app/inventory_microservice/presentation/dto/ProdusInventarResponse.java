package com.example.app.inventory_microservice.presentation.dto;

import java.time.LocalDateTime;

public record ProdusInventarResponse(
        CatalogProdusResponse produs,
        MagazinResponse magazin,
        Long idStoc,
        int cantitate,
        boolean disponibil,
        LocalDateTime ultimaActualizare
) {
}
