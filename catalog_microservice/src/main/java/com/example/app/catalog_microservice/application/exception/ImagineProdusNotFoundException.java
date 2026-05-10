package com.example.app.catalog_microservice.application.exception;

public class ImagineProdusNotFoundException extends RuntimeException {
    public ImagineProdusNotFoundException(Integer idImagine) {
        super("Imaginea cu id " + idImagine + " nu exista.");
    }
}
