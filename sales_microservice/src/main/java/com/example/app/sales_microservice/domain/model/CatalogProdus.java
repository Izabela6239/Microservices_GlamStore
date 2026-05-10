package com.example.app.sales_microservice.domain.model;

import java.math.BigDecimal;

public record CatalogProdus(
        Integer idProdus,
        String denumire,
        String producator,
        BigDecimal pretVanzare
) {
}
