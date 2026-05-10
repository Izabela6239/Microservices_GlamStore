package com.example.app.catalog_microservice.presentation.controller;

import com.example.app.catalog_microservice.application.service.CatalogService;
import com.example.app.catalog_microservice.domain.model.ProdusCatalogFilter;
import com.example.app.catalog_microservice.domain.model.SortareProdus;
import com.example.app.catalog_microservice.presentation.dto.ProdusCosmeticResponse;
import com.example.app.catalog_microservice.presentation.mapper.ProdusCosmeticRestMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/catalog/produse")
public class PublicCatalogController {
    private final CatalogService catalogService;
    private final ProdusCosmeticRestMapper mapper;

    public PublicCatalogController(CatalogService catalogService, ProdusCosmeticRestMapper mapper) {
        this.catalogService = catalogService;
        this.mapper = mapper;
    }

    @GetMapping
    public List<ProdusCosmeticResponse> getProduse(
            @RequestParam(required = false) String denumire,
            @RequestParam(required = false) String producator,
            @RequestParam(required = false) BigDecimal pretMinim,
            @RequestParam(required = false) BigDecimal pretMaxim,
            @RequestParam(defaultValue = "DENUMIRE_ASC") SortareProdus sortare
    ) {
        ProdusCatalogFilter filter = new ProdusCatalogFilter(denumire, producator, pretMinim, pretMaxim);
        return mapper.toResponseList(catalogService.getProduse(filter, sortare));
    }

    @GetMapping("/{idProdus}")
    public ProdusCosmeticResponse getProdus(@PathVariable Integer idProdus) {
        return mapper.toResponse(catalogService.getProdus(idProdus));
    }

    @GetMapping("/cautare/denumire")
    public List<ProdusCosmeticResponse> cautaDupaDenumire(@RequestParam String denumire) {
        return mapper.toResponseList(catalogService.cautaDupaDenumire(denumire));
    }

    @GetMapping("/cautare/producator")
    public List<ProdusCosmeticResponse> cautaDupaProducator(@RequestParam String producator) {
        return mapper.toResponseList(catalogService.cautaDupaProducator(producator));
    }
}
