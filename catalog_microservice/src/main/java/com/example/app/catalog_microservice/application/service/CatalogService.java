package com.example.app.catalog_microservice.application.service;

import com.example.app.catalog_microservice.application.exception.ProdusCosmeticNotFoundException;
import com.example.app.catalog_microservice.domain.model.ProdusCatalogFilter;
import com.example.app.catalog_microservice.domain.model.ProdusCosmetic;
import com.example.app.catalog_microservice.domain.model.SortareProdus;
import com.example.app.catalog_microservice.domain.contract.ProdusCosmeticRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogService {
    private final ProdusCosmeticRepository produsRepository;

    public CatalogService(ProdusCosmeticRepository produsRepository) {
        this.produsRepository = produsRepository;
    }

    public List<ProdusCosmetic> getProduse(ProdusCatalogFilter filter, SortareProdus sortare) {
        return produsRepository.findAll(filter, sortare);
    }

    public ProdusCosmetic getProdus(Integer idProdus) {
        return produsRepository.findById(idProdus)
                .orElseThrow(() -> new ProdusCosmeticNotFoundException(idProdus));
    }

    public List<ProdusCosmetic> cautaDupaDenumire(String denumire) {
        return produsRepository.findByDenumire(denumire);
    }

    public List<ProdusCosmetic> cautaDupaProducator(String producator) {
        return produsRepository.findByProducator(producator);
    }
}
