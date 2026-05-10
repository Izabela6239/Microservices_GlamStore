package com.example.app.sales_microservice.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Vanzare {
    private final Long idVanzare;
    private final LocalDateTime dataVanzare;
    private final String idAngajat;
    private final Integer idMagazin;
    private final BigDecimal totalGeneral;
    private final MetodaPlata metodaPlata;
    private final List<ItemVanzare> iteme;

    public Vanzare(
            Long idVanzare,
            LocalDateTime dataVanzare,
            String idAngajat,
            Integer idMagazin,
            BigDecimal totalGeneral,
            MetodaPlata metodaPlata,
            List<ItemVanzare> iteme
    ) {
        this.idVanzare = idVanzare;
        this.dataVanzare = dataVanzare == null ? LocalDateTime.now() : dataVanzare;
        this.idAngajat = Objects.requireNonNull(idAngajat, "idAngajat is required");
        this.idMagazin = Objects.requireNonNull(idMagazin, "idMagazin is required");
        this.metodaPlata = Objects.requireNonNull(metodaPlata, "metodaPlata is required");
        this.iteme = List.copyOf(iteme == null ? List.of() : iteme);
        if (this.iteme.isEmpty()) {
            throw new IllegalArgumentException("Vanzarea trebuie sa contina cel putin un produs.");
        }
        this.totalGeneral = totalGeneral == null ? calculeazaTotal(this.iteme) : totalGeneral;
    }

    public Long getIdVanzare() {
        return idVanzare;
    }

    public LocalDateTime getDataVanzare() {
        return dataVanzare;
    }

    public String getIdAngajat() {
        return idAngajat;
    }

    public Integer getIdMagazin() {
        return idMagazin;
    }

    public BigDecimal getTotalGeneral() {
        return totalGeneral;
    }

    public MetodaPlata getMetodaPlata() {
        return metodaPlata;
    }

    public List<ItemVanzare> getIteme() {
        return iteme;
    }

    private BigDecimal calculeazaTotal(List<ItemVanzare> iteme) {
        return iteme.stream()
                .map(ItemVanzare::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
