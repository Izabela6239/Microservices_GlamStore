package com.example.app.catalog_microservice.presentation.controller;

import com.example.app.catalog_microservice.application.security.RolUtilizator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

@Component
public class RoleHeaderResolver {
    private final String roleHeader;

    public RoleHeaderResolver(@Value("${catalog.security.role-header:X-User-Role}") String roleHeader) {
        this.roleHeader = roleHeader;
    }

    public RolUtilizator resolve(HttpHeaders headers) {
        return RolUtilizator.from(headers.getFirst(roleHeader));
    }
}
