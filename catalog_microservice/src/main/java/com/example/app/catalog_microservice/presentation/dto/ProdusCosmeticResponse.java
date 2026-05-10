package com.example.app.catalog_microservice.presentation.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProdusCosmeticResponse(
        Integer idProdus,
        String denumire,
        String producator,
        BigDecimal pretAchizitie,
        BigDecimal pretVanzare,
        String descriere,
        LocalDateTime creatLa,
        List<ImagineProdusResponse> imagini
) {
}
