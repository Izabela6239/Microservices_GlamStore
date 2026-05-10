package com.example.app.inventory_microservice.presentation.controller;

import com.example.app.inventory_microservice.application.service.InventoryService;
import com.example.app.inventory_microservice.presentation.dto.DecrementareStocRequest;
import com.example.app.inventory_microservice.presentation.dto.DisponibilitateResponse;
import com.example.app.inventory_microservice.presentation.dto.ProdusInventarResponse;
import com.example.app.inventory_microservice.presentation.mapper.InventoryRestMapper;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/inventory")
public class InternalInventoryController {
    private final InventoryService inventoryService;
    private final InventoryRestMapper mapper;

    public InternalInventoryController(InventoryService inventoryService, InventoryRestMapper mapper) {
        this.inventoryService = inventoryService;
        this.mapper = mapper;
    }

    @GetMapping("/magazine/{idMagazin}/produse/{idProdus}/disponibilitate")
    public DisponibilitateResponse verificaDisponibilitate(
            @PathVariable Integer idMagazin,
            @PathVariable Integer idProdus,
            @RequestParam int cantitate
    ) {
        return new DisponibilitateResponse(inventoryService.esteDisponibil(idMagazin, idProdus, cantitate));
    }

    @PatchMapping("/magazine/{idMagazin}/stocuri/decrementare")
    public ProdusInventarResponse decrementeazaStoc(
            @PathVariable Integer idMagazin,
            @Valid @RequestBody DecrementareStocRequest request
    ) {
        return mapper.toResponse(inventoryService.decrementeazaStoc(idMagazin, request.idProdus(), request.cantitate()));
    }
}
