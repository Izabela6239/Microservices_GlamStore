package com.example.app.inventory_microservice.presentation.dto;

import java.math.BigDecimal;
import java.util.List;

public record CatalogProdusResponse(
        Integer idProdus,
        String denumire,
        String producator,
        BigDecimal pretAchizitie,
        BigDecimal pretVanzare,
        String descriere,
        List<String> imagini
) {
}
