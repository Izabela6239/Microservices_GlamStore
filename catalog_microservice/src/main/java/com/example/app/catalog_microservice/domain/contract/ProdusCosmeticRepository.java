package com.example.app.catalog_microservice.domain.contract;

import com.example.app.catalog_microservice.domain.model.ProdusCatalogFilter;
import com.example.app.catalog_microservice.domain.model.ProdusCosmetic;
import com.example.app.catalog_microservice.domain.model.SortareProdus;

import java.util.List;
import java.util.Optional;

public interface ProdusCosmeticRepository {
    ProdusCosmetic save(ProdusCosmetic produsCosmetic);

    Optional<ProdusCosmetic> findById(Integer idProdus);

    List<ProdusCosmetic> findAll(ProdusCatalogFilter filter, SortareProdus sortare);

    List<ProdusCosmetic> findByDenumire(String denumire);

    List<ProdusCosmetic> findByProducator(String producator);

    boolean existsById(Integer idProdus);

    void deleteById(Integer idProdus);
}
