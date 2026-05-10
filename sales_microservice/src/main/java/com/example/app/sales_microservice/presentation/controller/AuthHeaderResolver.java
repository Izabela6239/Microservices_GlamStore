package com.example.app.sales_microservice.presentation.controller;

import com.example.app.sales_microservice.application.security.RolUtilizator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

@Component
public class AuthHeaderResolver {
    private final String roleHeader;
    private final String userHeader;
    private final String storeHeader;

    public AuthHeaderResolver(
            @Value("${sales.security.role-header:X-User-Role}") String roleHeader,
            @Value("${sales.security.user-header:X-Authenticated-User}") String userHeader,
            @Value("${sales.security.store-header:X-Store-Id}") String storeHeader
    ) {
        this.roleHeader = roleHeader;
        this.userHeader = userHeader;
        this.storeHeader = storeHeader;
    }

    public RolUtilizator role(HttpHeaders headers) {
        return RolUtilizator.from(headers.getFirst(roleHeader));
    }

    public String username(HttpHeaders headers) {
        String username = headers.getFirst(userHeader);
        return username == null || username.isBlank() ? "unknown" : username;
    }

    public Integer storeId(HttpHeaders headers) {
        String value = headers.getFirst(storeHeader);
        if (value == null || value.isBlank()) {
            return null;
        }
        return Integer.valueOf(value);
    }
}
