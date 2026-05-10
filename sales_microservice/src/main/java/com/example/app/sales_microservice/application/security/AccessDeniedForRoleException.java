package com.example.app.sales_microservice.application.security;

public class AccessDeniedForRoleException extends RuntimeException {
    public AccessDeniedForRoleException(String message) {
        super(message);
    }
}
