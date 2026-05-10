package com.example.app.catalog_microservice.application.security;

import java.util.Locale;

public enum RolUtilizator {
    CLIENT,
    ANGAJAT,
    MANAGER,
    ADMINISTRATOR;

    public static RolUtilizator from(String valoare) {
        if (valoare == null || valoare.isBlank()) {
            return CLIENT;
        }

        String normalizat = valoare.trim()
                .replace('-', '_')
                .toUpperCase(Locale.ROOT);
        if ("ADMIN".equals(normalizat)) {
            return ADMINISTRATOR;
        }
        return RolUtilizator.valueOf(normalizat);
    }
}
