package com.example.app.catalog_microservice.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ProdusCosmetic {
    private final Integer idProdus;
    private final String denumire;
    private final String producator;
    private final BigDecimal pretAchizitie;
    private final BigDecimal pretVanzare;
    private final String descriere;
    private final LocalDateTime creatLa;
    private final List<ImagineProdus> imagini;

    public ProdusCosmetic(
            Integer idProdus,
            String denumire,
            String producator,
            BigDecimal pretAchizitie,
            BigDecimal pretVanzare,
            String descriere,
            LocalDateTime creatLa,
            List<ImagineProdus> imagini
    ) {
        this.idProdus = idProdus;
        this.denumire = Objects.requireNonNull(denumire, "denumire is required");
        this.producator = Objects.requireNonNull(producator, "producator is required");
        this.pretAchizitie = Objects.requireNonNull(pretAchizitie, "pretAchizitie is required");
        this.pretVanzare = Objects.requireNonNull(pretVanzare, "pretVanzare is required");
        this.descriere = descriere;
        this.creatLa = creatLa;
        this.imagini = List.copyOf(imagini == null ? new ArrayList<>() : imagini);
    }

    public Integer getIdProdus() {
        return idProdus;
    }

    public String getDenumire() {
        return denumire;
    }

    public String getProducator() {
        return producator;
    }

    public BigDecimal getPretAchizitie() {
        return pretAchizitie;
    }

    public BigDecimal getPretVanzare() {
        return pretVanzare;
    }

    public String getDescriere() {
        return descriere;
    }

    public LocalDateTime getCreatLa() {
        return creatLa;
    }

    public List<ImagineProdus> getImagini() {
        return imagini;
    }

    public ProdusCosmetic actualizeazaDate(
            String denumire,
            String producator,
            BigDecimal pretAchizitie,
            BigDecimal pretVanzare,
            String descriere
    ) {
        return new ProdusCosmetic(
                idProdus,
                denumire,
                producator,
                pretAchizitie,
                pretVanzare,
                descriere,
                creatLa,
                imagini
        );
    }

    public ProdusCosmetic cuImagini(List<ImagineProdus> imagini) {
        return new ProdusCosmetic(
                idProdus,
                denumire,
                producator,
                pretAchizitie,
                pretVanzare,
                descriere,
                creatLa,
                imagini
        );
    }
}
