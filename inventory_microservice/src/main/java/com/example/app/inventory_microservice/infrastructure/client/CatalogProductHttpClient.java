package com.example.app.inventory_microservice.infrastructure.client;

import com.example.app.inventory_microservice.domain.model.CatalogProdus;
import com.example.app.inventory_microservice.domain.model.StocFilter;
import com.example.app.inventory_microservice.domain.model.SortareInventar;
import com.example.app.inventory_microservice.domain.contract.CatalogProductClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
public class CatalogProductHttpClient implements CatalogProductClient {
    private final RestClient catalogRestClient;

    public CatalogProductHttpClient(RestClient catalogRestClient) {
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
            return Optional.ofNullable(toDomain(response));
        } catch (ProductNotFoundFromCatalogException exception) {
            return Optional.empty();
        }
    }

    @Override
    public List<CatalogProdus> findAll(StocFilter filter, SortareInventar sortare) {
        List<CatalogProductResponse> responses = catalogRestClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.path("/api/catalog/produse");
                    if (filter != null) {
                        addParam(uriBuilder, "denumire", filter.denumire());
                        addParam(uriBuilder, "producator", filter.producator());
                        addParam(uriBuilder, "pretMinim", filter.pretMinim());
                        addParam(uriBuilder, "pretMaxim", filter.pretMaxim());
                    }
                    uriBuilder.queryParam("sortare", sortare == SortareInventar.PRET_DESC ? "PRET_DESC" :
                            sortare == SortareInventar.PRET_ASC ? "PRET_ASC" : "DENUMIRE_ASC");
                    return uriBuilder.build();
                })
                .retrieve()
                .body(new ParameterizedTypeReference<>() {
                });

        if (responses == null) {
            return List.of();
        }
        return responses.stream().map(this::toDomain).toList();
    }

    private void addParam(org.springframework.web.util.UriBuilder uriBuilder, String name, Object value) {
        if (value instanceof String text && !text.isBlank()) {
            uriBuilder.queryParam(name, text);
        } else if (value instanceof BigDecimal number) {
            uriBuilder.queryParam(name, number);
        }
    }

    private CatalogProdus toDomain(CatalogProductResponse response) {
        if (response == null) {
            return null;
        }
        List<String> imagini = response.imagini() == null
                ? List.of()
                : response.imagini().stream().map(CatalogImageResponse::urlImagine).toList();
        return new CatalogProdus(
                response.idProdus(),
                response.denumire(),
                response.producator(),
                response.pretAchizitie(),
                response.pretVanzare(),
                response.descriere(),
                imagini
        );
    }

    private static class ProductNotFoundFromCatalogException extends RuntimeException {
    }

    private record CatalogProductResponse(
            Integer idProdus,
            String denumire,
            String producator,
            BigDecimal pretAchizitie,
            BigDecimal pretVanzare,
            String descriere,
            List<CatalogImageResponse> imagini
    ) {
    }

    private record CatalogImageResponse(
            Integer idImagine,
            String urlImagine,
            String descriereAlternativa
    ) {
    }
}
