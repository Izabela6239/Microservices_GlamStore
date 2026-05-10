package com.example.app.inventory_microservice.application.security;

public class AccessDeniedForRoleException extends RuntimeException {
    public AccessDeniedForRoleException(String message) {
        super(message);
    }
}
