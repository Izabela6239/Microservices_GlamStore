package com.example.app.inventory_microservice.domain.model;

public record ProdusInventar(
        CatalogProdus produs,
        Magazin magazin,
        Stoc stoc
) {
}
