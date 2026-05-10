package com.example.app.inventory_microservice.application.exception;

public class StocNotFoundException extends RuntimeException {
    public StocNotFoundException(Integer idMagazin, Integer idProdus) {
        super("Nu exista stoc pentru produsul " + idProdus + " in magazinul " + idMagazin + ".");
    }
}
