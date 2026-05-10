package com.example.app.sales_microservice.presentation.dto;

import java.math.BigDecimal;

public record ItemVanzareResponse(
        Long idItem,
        Integer idProdus,
        String denumireSnapshot,
        BigDecimal pretSnapshot,
        int cantitate,
        BigDecimal subtotal
) {
}
