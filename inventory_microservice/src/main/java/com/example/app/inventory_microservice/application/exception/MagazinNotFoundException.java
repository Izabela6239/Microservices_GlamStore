package com.example.app.inventory_microservice.application.exception;

public class MagazinNotFoundException extends RuntimeException {
    public MagazinNotFoundException(Integer idMagazin) {
        super("Magazinul cu id " + idMagazin + " nu exista.");
    }
}
