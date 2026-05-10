package com.example.app.inventory_microservice.presentation.controller;

import com.example.app.inventory_microservice.application.security.RolUtilizator;
import com.example.app.inventory_microservice.application.service.MagazinService;
import com.example.app.inventory_microservice.presentation.dto.MagazinRequest;
import com.example.app.inventory_microservice.presentation.dto.MagazinResponse;
import com.example.app.inventory_microservice.presentation.mapper.InventoryRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/manager/inventory/magazine")
public class ManagerMagazinController {
    private final MagazinService magazinService;
    private final InventoryRestMapper mapper;
    private final AuthHeaderResolver authHeaderResolver;

    public ManagerMagazinController(MagazinService magazinService, InventoryRestMapper mapper, AuthHeaderResolver authHeaderResolver) {
        this.magazinService = magazinService;
        this.mapper = mapper;
        this.authHeaderResolver = authHeaderResolver;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MagazinResponse adaugaMagazin(@RequestHeader HttpHeaders headers, @Valid @RequestBody MagazinRequest request) {
        RolUtilizator rol = authHeaderResolver.role(headers);
        return mapper.toResponse(magazinService.adaugaMagazin(rol, mapper.toDomain(request)));
    }

    @PutMapping("/{idMagazin}")
    public MagazinResponse actualizeazaMagazin(
            @RequestHeader HttpHeaders headers,
            @PathVariable Integer idMagazin,
            @Valid @RequestBody MagazinRequest request
    ) {
        RolUtilizator rol = authHeaderResolver.role(headers);
        return mapper.toResponse(magazinService.actualizeazaMagazin(rol, idMagazin, mapper.toDomain(request)));
    }

    @DeleteMapping("/{idMagazin}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void stergeMagazin(@RequestHeader HttpHeaders headers, @PathVariable Integer idMagazin) {
        RolUtilizator rol = authHeaderResolver.role(headers);
        magazinService.stergeMagazin(rol, idMagazin);
    }
}
