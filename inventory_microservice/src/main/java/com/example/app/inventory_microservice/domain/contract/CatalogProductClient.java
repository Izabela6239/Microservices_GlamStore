package com.example.app.inventory_microservice.domain.contract;

import com.example.app.inventory_microservice.domain.model.CatalogProdus;
import com.example.app.inventory_microservice.domain.model.StocFilter;
import com.example.app.inventory_microservice.domain.model.SortareInventar;

import java.util.List;
import java.util.Optional;

public interface CatalogProductClient {
    Optional<CatalogProdus> findById(Integer idProdus);

    List<CatalogProdus> findAll(StocFilter filter, SortareInventar sortare);
}
