package com.example.app.inventory_microservice.domain.model;

import java.util.Objects;

public class Magazin {
    private final Integer idMagazin;
    private final String nume;
    private final String adresa;
    private final String oras;

    public Magazin(Integer idMagazin, String nume, String adresa, String oras) {
        this.idMagazin = idMagazin;
        this.nume = Objects.requireNonNull(nume, "nume is required");
        this.adresa = Objects.requireNonNull(adresa, "adresa is required");
        this.oras = Objects.requireNonNull(oras, "oras is required");
    }

    public Integer getIdMagazin() {
        return idMagazin;
    }

    public String getNume() {
        return nume;
    }

    public String getAdresa() {
        return adresa;
    }

    public String getOras() {
        return oras;
    }
}
