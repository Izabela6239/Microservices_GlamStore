package com.example.app.sales_microservice.presentation.dto;

import com.example.app.sales_microservice.domain.model.MetodaPlata;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record VanzareResponse(
        Long idVanzare,
        LocalDateTime dataVanzare,
        String idAngajat,
        Integer idMagazin,
        BigDecimal totalGeneral,
        MetodaPlata metodaPlata,
        List<ItemVanzareResponse> iteme
) {
}
