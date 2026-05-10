package com.example.app.inventory_microservice.application.exception;

public class ProdusCatalogNotFoundException extends RuntimeException {
    public ProdusCatalogNotFoundException(Integer idProdus) {
        super("Produsul din catalog cu id " + idProdus + " nu exista.");
    }
}
