package com.example.app.sales_microservice.application.security;

import org.springframework.stereotype.Component;

@Component
public class SalesAccessPolicy {
    public void requireEmployeeForStoreOrManager(RolUtilizator rol, Integer storeFromToken, Integer idMagazin) {
        if (rol == RolUtilizator.MANAGER || rol == RolUtilizator.ADMINISTRATOR) {
            return;
        }
        if (rol == RolUtilizator.ANGAJAT && storeFromToken != null && storeFromToken.equals(idMagazin)) {
            return;
        }
        throw new AccessDeniedForRoleException("Vanzarea este permisa doar angajatului din magazinul cerut sau unui manager.");
    }
}
