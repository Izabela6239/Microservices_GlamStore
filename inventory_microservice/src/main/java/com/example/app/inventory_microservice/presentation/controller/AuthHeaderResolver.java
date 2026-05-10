package com.example.app.inventory_microservice.presentation.controller;

import com.example.app.inventory_microservice.application.security.RolUtilizator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

@Component
public class AuthHeaderResolver {
    private final String roleHeader;
    private final String storeHeader;

    public AuthHeaderResolver(
            @Value("${inventory.security.role-header:X-User-Role}") String roleHeader,
            @Value("${inventory.security.store-header:X-Store-Id}") String storeHeader
    ) {
        this.roleHeader = roleHeader;
        this.storeHeader = storeHeader;
    }

    public RolUtilizator role(HttpHeaders headers) {
        return RolUtilizator.from(headers.getFirst(roleHeader));
    }

    public Integer storeId(HttpHeaders headers) {
        String value = headers.getFirst(storeHeader);
        if (value == null || value.isBlank()) {
            return null;
        }
        return Integer.valueOf(value);
    }
}
