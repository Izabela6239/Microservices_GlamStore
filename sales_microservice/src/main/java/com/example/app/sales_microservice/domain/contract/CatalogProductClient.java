package com.example.app.sales_microservice.domain.contract;

import com.example.app.sales_microservice.domain.model.CatalogProdus;

import java.util.Optional;

public interface CatalogProductClient {
    Optional<CatalogProdus> findById(Integer idProdus);
}
