package com.example.app.inventory_microservice.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record CatalogProdus(
        Integer idProdus,
        String denumire,
        String producator,
        BigDecimal pretAchizitie,
        BigDecimal pretVanzare,
        String descriere,
        List<String> imagini
) {
}
