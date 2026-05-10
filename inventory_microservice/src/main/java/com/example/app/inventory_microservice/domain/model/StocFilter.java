package com.example.app.inventory_microservice.domain.model;

import java.math.BigDecimal;

public record StocFilter(
        String denumire,
        String producator,
        Boolean disponibil,
        BigDecimal pretMinim,
        BigDecimal pretMaxim
) {
}
