package com.example.app.sales_microservice.infrastructure.client;

import com.example.app.sales_microservice.domain.contract.InventoryClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class InventoryHttpClient implements InventoryClient {
    private final RestClient inventoryRestClient;

    public InventoryHttpClient(@Qualifier("inventoryRestClient") RestClient inventoryRestClient) {
        this.inventoryRestClient = inventoryRestClient;
    }

    @Override
    public boolean confirmaDisponibilitate(Integer idMagazin, Integer idProdus, int cantitate) {
        DisponibilitateResponse response = inventoryRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/internal/inventory/magazine/{idMagazin}/produse/{idProdus}/disponibilitate")
                        .queryParam("cantitate", cantitate)
                        .build(idMagazin, idProdus))
                .retrieve()
                .body(DisponibilitateResponse.class);
        return response != null && response.disponibil();
    }

    @Override
    public void decrementeazaStoc(Integer idMagazin, Integer idProdus, int cantitate) {
        inventoryRestClient.patch()
                .uri("/internal/inventory/magazine/{idMagazin}/stocuri/decrementare", idMagazin)
                .body(new DecrementareStocRequest(idProdus, cantitate))
                .retrieve()
                .toBodilessEntity();
    }

    private record DisponibilitateResponse(boolean disponibil) {
    }

    private record DecrementareStocRequest(Integer idProdus, int cantitate) {
    }
}
