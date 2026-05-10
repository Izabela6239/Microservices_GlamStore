package com.example.app.sales_microservice.infrastructure.client;

import com.example.app.sales_microservice.domain.model.CatalogProdus;
import com.example.app.sales_microservice.domain.contract.CatalogProductClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class CatalogProductHttpClient implements CatalogProductClient {
    private final RestClient catalogRestClient;

    public CatalogProductHttpClient(@Qualifier("catalogRestClient") RestClient catalogRestClient) {
        this.catalogRestClient = catalogRestClient;
    }

    @Override
    public Optional<CatalogProdus> findById(Integer idProdus) {
        try {
            CatalogProductResponse response = catalogRestClient.get()
                    .uri("/api/catalog/produse/{idProdus}", idProdus)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, clientResponse) -> {
                        throw new ProductNotFoundFromCatalogException();
                    })
                    .body(CatalogProductResponse.class);
            if (response == null) {
                return Optional.empty();
            }
            return Optional.of(new CatalogProdus(
                    response.idProdus(),
                    response.denumire(),
                    response.producator(),
                    response.pretVanzare()
            ));
        } catch (ProductNotFoundFromCatalogException exception) {
            return Optional.empty();
        }
    }

    private static class ProductNotFoundFromCatalogException extends RuntimeException {
    }

    private record CatalogProductResponse(
            Integer idProdus,
            String denumire,
            String producator,
            BigDecimal pretVanzare
    ) {
    }
}
