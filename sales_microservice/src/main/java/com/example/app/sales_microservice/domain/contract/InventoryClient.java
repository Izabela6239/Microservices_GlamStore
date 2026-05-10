package com.example.app.sales_microservice.domain.contract;

public interface InventoryClient {
    boolean confirmaDisponibilitate(Integer idMagazin, Integer idProdus, int cantitate);

    void decrementeazaStoc(Integer idMagazin, Integer idProdus, int cantitate);
}
