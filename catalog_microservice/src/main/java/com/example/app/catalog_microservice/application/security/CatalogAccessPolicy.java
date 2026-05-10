package com.example.app.catalog_microservice.application.security;

import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class CatalogAccessPolicy {
    private static final Set<RolUtilizator> MANAGER_ROLES = Set.of(
            RolUtilizator.MANAGER,
            RolUtilizator.ADMINISTRATOR
    );

    public void requireManager(RolUtilizator rolUtilizator) {
        if (!MANAGER_ROLES.contains(rolUtilizator)) {
            throw new AccessDeniedForRoleException("Operatia este permisa doar pentru manager sau administrator.");
        }
    }
}
