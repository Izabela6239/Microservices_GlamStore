package com.example.app.catalog_microservice.presentation.controller;

import com.example.app.catalog_microservice.application.security.RolUtilizator;
import com.example.app.catalog_microservice.application.service.ManagerCatalogService;
import com.example.app.catalog_microservice.presentation.dto.ProdusCosmeticRequest;
import com.example.app.catalog_microservice.presentation.dto.ProdusCosmeticResponse;
import com.example.app.catalog_microservice.presentation.mapper.ProdusCosmeticRestMapper;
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
@RequestMapping("/api/manager/catalog/produse")
public class ManagerCatalogController {
    private final ManagerCatalogService managerCatalogService;
    private final ProdusCosmeticRestMapper mapper;
    private final RoleHeaderResolver roleHeaderResolver;

    public ManagerCatalogController(
            ManagerCatalogService managerCatalogService,
            ProdusCosmeticRestMapper mapper,
            RoleHeaderResolver roleHeaderResolver
    ) {
        this.managerCatalogService = managerCatalogService;
        this.mapper = mapper;
        this.roleHeaderResolver = roleHeaderResolver;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdusCosmeticResponse adaugaProdus(
            @RequestHeader HttpHeaders headers,
            @Valid @RequestBody ProdusCosmeticRequest request
    ) {
        RolUtilizator rol = roleHeaderResolver.resolve(headers);
        return mapper.toResponse(managerCatalogService.adaugaProdus(
                rol,
                request.denumire(),
                request.producator(),
                request.pretAchizitie(),
                request.pretVanzare(),
                request.descriere(),
                mapper.toImageDomain(request)
        ));
    }

    @PutMapping("/{idProdus}")
    public ProdusCosmeticResponse actualizeazaProdus(
            @RequestHeader HttpHeaders headers,
            @PathVariable Integer idProdus,
            @Valid @RequestBody ProdusCosmeticRequest request
    ) {
        RolUtilizator rol = roleHeaderResolver.resolve(headers);
        return mapper.toResponse(managerCatalogService.actualizeazaProdus(
                rol,
                idProdus,
                request.denumire(),
                request.producator(),
                request.pretAchizitie(),
                request.pretVanzare(),
                request.descriere(),
                mapper.toImageDomain(request)
        ));
    }

    @DeleteMapping("/{idProdus}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void stergeProdus(@RequestHeader HttpHeaders headers, @PathVariable Integer idProdus) {
        RolUtilizator rol = roleHeaderResolver.resolve(headers);
        managerCatalogService.stergeProdus(rol, idProdus);
    }
}
