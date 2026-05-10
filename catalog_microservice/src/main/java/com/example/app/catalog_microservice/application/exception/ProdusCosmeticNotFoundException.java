package com.example.app.catalog_microservice.application.exception;

public class ProdusCosmeticNotFoundException extends RuntimeException {
    public ProdusCosmeticNotFoundException(Integer idProdus) {
        super("Produsul cosmetic cu id " + idProdus + " nu exista.");
    }
}
