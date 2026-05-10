package com.example.app.inventory_microservice.presentation.controller;

import com.example.app.inventory_microservice.application.service.InventoryService;
import com.example.app.inventory_microservice.application.service.MagazinService;
import com.example.app.inventory_microservice.domain.model.StocFilter;
import com.example.app.inventory_microservice.domain.model.SortareInventar;
import com.example.app.inventory_microservice.presentation.dto.MagazinResponse;
import com.example.app.inventory_microservice.presentation.dto.ProdusInventarResponse;
import com.example.app.inventory_microservice.presentation.mapper.InventoryRestMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/inventory/public")
public class PublicInventoryController {
    private final MagazinService magazinService;
    private final InventoryService inventoryService;
    private final InventoryRestMapper mapper;

    public PublicInventoryController(MagazinService magazinService, InventoryService inventoryService, InventoryRestMapper mapper) {
        this.magazinService = magazinService;
        this.inventoryService = inventoryService;
        this.mapper = mapper;
    }

    @GetMapping("/magazine")
    public List<MagazinResponse> getMagazine() {
        return magazinService.getMagazine().stream().map(mapper::toResponse).toList();
    }

    @GetMapping("/produse/{idProdus}/magazine")
    public List<ProdusInventarResponse> getMagazineUndeProdusulEsteDisponibil(@PathVariable Integer idProdus) {
        return mapper.toProductInventoryResponseList(inventoryService.getMagazineUndeEsteDisponibil(idProdus));
    }

    @GetMapping("/magazine/{idMagazin}/produse")
    public List<ProdusInventarResponse> getProduseDinMagazin(
            @PathVariable Integer idMagazin,
            @RequestParam(required = false) String denumire,
            @RequestParam(required = false) String producator,
            @RequestParam(required = false) Boolean disponibil,
            @RequestParam(required = false) BigDecimal pretMinim,
            @RequestParam(required = false) BigDecimal pretMaxim,
            @RequestParam(defaultValue = "DENUMIRE_ASC") SortareInventar sortare
    ) {
        StocFilter filter = new StocFilter(denumire, producator, disponibil, pretMinim, pretMaxim);
        return mapper.toProductInventoryResponseList(inventoryService.getProduseDinMagazin(idMagazin, filter, sortare));
    }
}
