package com.example.app.sales_microservice.application.exception;

public class StocInsuficientException extends RuntimeException {
    public StocInsuficientException(Integer idProdus) {
        super("Stoc insuficient pentru produsul " + idProdus + ".");
    }
}
