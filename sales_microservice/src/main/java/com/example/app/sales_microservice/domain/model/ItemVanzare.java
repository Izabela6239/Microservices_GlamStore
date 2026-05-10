package com.example.app.sales_microservice.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

public class ItemVanzare {
    private final Long idItem;
    private final Integer idProdus;
    private final String denumireSnapshot;
    private final BigDecimal pretSnapshot;
    private final int cantitate;
    private final BigDecimal subtotal;

    public ItemVanzare(Long idItem, Integer idProdus, String denumireSnapshot, BigDecimal pretSnapshot, int cantitate) {
        if (cantitate <= 0) {
            throw new IllegalArgumentException("Cantitatea vanduta trebuie sa fie pozitiva.");
        }
        this.idItem = idItem;
        this.idProdus = Objects.requireNonNull(idProdus, "idProdus is required");
        this.denumireSnapshot = Objects.requireNonNull(denumireSnapshot, "denumireSnapshot is required");
        this.pretSnapshot = Objects.requireNonNull(pretSnapshot, "pretSnapshot is required");
        this.cantitate = cantitate;
        this.subtotal = pretSnapshot.multiply(BigDecimal.valueOf(cantitate));
    }

    public Long getIdItem() {
        return idItem;
    }

    public Integer getIdProdus() {
        return idProdus;
    }

    public String getDenumireSnapshot() {
        return denumireSnapshot;
    }

    public BigDecimal getPretSnapshot() {
        return pretSnapshot;
    }

    public int getCantitate() {
        return cantitate;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}
