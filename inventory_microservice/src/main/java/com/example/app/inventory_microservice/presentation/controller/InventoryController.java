package com.example.app.inventory_microservice.presentation.controller;

import com.example.app.inventory_microservice.application.security.RolUtilizator;
import com.example.app.inventory_microservice.application.service.InventoryService;
import com.example.app.inventory_microservice.presentation.dto.ProdusInventarResponse;
import com.example.app.inventory_microservice.presentation.dto.StocRequest;
import com.example.app.inventory_microservice.presentation.mapper.InventoryRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory/magazine/{idMagazin}")
public class InventoryController {
    private final InventoryService inventoryService;
    private final InventoryRestMapper mapper;
    private final AuthHeaderResolver authHeaderResolver;

    public InventoryController(InventoryService inventoryService, InventoryRestMapper mapper, AuthHeaderResolver authHeaderResolver) {
        this.inventoryService = inventoryService;
        this.mapper = mapper;
        this.authHeaderResolver = authHeaderResolver;
    }

    @GetMapping("/produse/{idProdus}/stoc")
    public ProdusInventarResponse getStatusStoc(@PathVariable Integer idMagazin, @PathVariable Integer idProdus) {
        return mapper.toResponse(inventoryService.getStatusStoc(idMagazin, idProdus));
    }

    @PutMapping("/stocuri")
    public ProdusInventarResponse actualizeazaStoc(
            @RequestHeader HttpHeaders headers,
            @PathVariable Integer idMagazin,
            @Valid @RequestBody StocRequest request
    ) {
        RolUtilizator rol = authHeaderResolver.role(headers);
        Integer storeId = authHeaderResolver.storeId(headers);
        return mapper.toResponse(inventoryService.actualizeazaStoc(
                rol,
                storeId,
                idMagazin,
                request.idProdus(),
                request.cantitate()
        ));
    }

}
