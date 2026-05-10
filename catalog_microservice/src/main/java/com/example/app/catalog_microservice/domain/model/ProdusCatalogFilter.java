package com.example.app.catalog_microservice.domain.model;

import java.math.BigDecimal;

public record ProdusCatalogFilter(
        String denumire,
        String producator,
        BigDecimal pretMinim,
        BigDecimal pretMaxim
) {
}
