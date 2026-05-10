package com.example.app.sales_microservice.application.exception;

public class VanzareNotFoundException extends RuntimeException {
    public VanzareNotFoundException(Long idVanzare) {
        super("Vanzarea cu id " + idVanzare + " nu exista.");
    }
}
