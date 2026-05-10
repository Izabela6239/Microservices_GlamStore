package com.example.app.catalog_microservice.application.security;

public class AccessDeniedForRoleException extends RuntimeException {
    public AccessDeniedForRoleException(String message) {
        super(message);
    }
}
