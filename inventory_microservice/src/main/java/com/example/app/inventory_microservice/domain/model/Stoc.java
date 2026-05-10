package com.example.app.inventory_microservice.domain.model;

import java.time.LocalDateTime;

public class Stoc {
    private final Long idStoc;
    private final Integer idMagazin;
    private final Integer idProdus;
    private final int cantitate;
    private final boolean disponibil;
    private final LocalDateTime ultimaActualizare;

    public Stoc(Long idStoc, Integer idMagazin, Integer idProdus, int cantitate, boolean disponibil, LocalDateTime ultimaActualizare) {
        if (cantitate < 0) {
            throw new IllegalArgumentException("Cantitatea nu poate fi negativa.");
        }
        this.idStoc = idStoc;
        this.idMagazin = idMagazin;
        this.idProdus = idProdus;
        this.cantitate = cantitate;
        this.disponibil = disponibil;
        this.ultimaActualizare = ultimaActualizare;
    }

    public Long getIdStoc() {
        return idStoc;
    }

    public Integer getIdMagazin() {
        return idMagazin;
    }

    public Integer getIdProdus() {
        return idProdus;
    }

    public int getCantitate() {
        return cantitate;
    }

    public boolean isDisponibil() {
        return disponibil;
    }

    public LocalDateTime getUltimaActualizare() {
        return ultimaActualizare;
    }

    public Stoc actualizeazaCantitate(int cantitateNoua) {
        return new Stoc(idStoc, idMagazin, idProdus, cantitateNoua, cantitateNoua > 0, LocalDateTime.now());
    }

    public Stoc decrementeazaCantitate(int cantitateScazuta) {
        if (cantitateScazuta <= 0) {
            throw new IllegalArgumentException("Cantitatea scazuta trebuie sa fie pozitiva.");
        }
        if (cantitateScazuta > cantitate) {
            throw new IllegalArgumentException("Stoc insuficient.");
        }
        return actualizeazaCantitate(cantitate - cantitateScazuta);
    }

}
