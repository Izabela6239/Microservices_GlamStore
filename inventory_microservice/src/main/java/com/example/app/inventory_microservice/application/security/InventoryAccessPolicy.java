package com.example.app.inventory_microservice.application.security;

import org.springframework.stereotype.Component;

@Component
public class InventoryAccessPolicy {
    public void requireManager(RolUtilizator rol) {
        if (rol != RolUtilizator.MANAGER && rol != RolUtilizator.ADMINISTRATOR) {
            throw new AccessDeniedForRoleException("Operatia este permisa doar pentru manager sau administrator.");
        }
    }

    public void requireEmployeeForStoreOrManager(RolUtilizator rol, Integer storeFromToken, Integer idMagazin) {
        if (rol == RolUtilizator.MANAGER || rol == RolUtilizator.ADMINISTRATOR) {
            return;
        }
        if (rol == RolUtilizator.ANGAJAT && storeFromToken != null && storeFromToken.equals(idMagazin)) {
            return;
        }
        throw new AccessDeniedForRoleException("Operatia este permisa doar angajatului din magazinul cerut sau unui manager.");
    }
}
