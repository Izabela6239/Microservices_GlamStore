package com.example.app.inventory_microservice.application.security;

import java.util.Locale;

public enum RolUtilizator {
    CLIENT,
    ANGAJAT,
    MANAGER,
    ADMINISTRATOR;

    public static RolUtilizator from(String value) {
        if (value == null || value.isBlank()) {
            return CLIENT;
        }
        String normalized = value.trim().replace('-', '_').toUpperCase(Locale.ROOT);
        if ("ADMIN".equals(normalized)) {
            return ADMINISTRATOR;
        }
        return RolUtilizator.valueOf(normalized);
    }
}
