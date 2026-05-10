package com.example.app.catalog_microservice.presentation.controller;

import com.example.app.catalog_microservice.application.security.RolUtilizator;
import com.example.app.catalog_microservice.application.service.ManagerImagineProdusService;
import com.example.app.catalog_microservice.presentation.dto.ImagineProdusRequest;
import com.example.app.catalog_microservice.presentation.dto.ImagineProdusResponse;
import com.example.app.catalog_microservice.presentation.mapper.ProdusCosmeticRestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/manager/catalog/produse/{idProdus}/imagini")
public class ManagerImagineProdusController {
    private final ManagerImagineProdusService imagineProdusService;
    private final ProdusCosmeticRestMapper mapper;
    private final RoleHeaderResolver roleHeaderResolver;

    public ManagerImagineProdusController(
            ManagerImagineProdusService imagineProdusService,
            ProdusCosmeticRestMapper mapper,
            RoleHeaderResolver roleHeaderResolver
    ) {
        this.imagineProdusService = imagineProdusService;
        this.mapper = mapper;
        this.roleHeaderResolver = roleHeaderResolver;
    }

    @GetMapping
    public List<ImagineProdusResponse> getImaginiProdus(@PathVariable Integer idProdus) {
        return imagineProdusService.getImaginiProdus(idProdus)
                .stream()
                .map(mapper::toImageResponse)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ImagineProdusResponse adaugaImagine(
            @RequestHeader HttpHeaders headers,
            @PathVariable Integer idProdus,
            @Valid @RequestBody ImagineProdusRequest request
    ) {
        RolUtilizator rol = roleHeaderResolver.resolve(headers);
        return mapper.toImageResponse(imagineProdusService.adaugaImagine(
                rol,
                idProdus,
                mapper.toImageDomain(request)
        ));
    }

    @PutMapping("/{idImagine}")
    public ImagineProdusResponse actualizeazaImagine(
            @RequestHeader HttpHeaders headers,
            @PathVariable Integer idProdus,
            @PathVariable Integer idImagine,
            @Valid @RequestBody ImagineProdusRequest request
    ) {
        RolUtilizator rol = roleHeaderResolver.resolve(headers);
        return mapper.toImageResponse(imagineProdusService.actualizeazaImagine(
                rol,
                idProdus,
                idImagine,
                mapper.toImageDomain(request)
        ));
    }

    @DeleteMapping("/{idImagine}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void stergeImagine(
            @RequestHeader HttpHeaders headers,
            @PathVariable Integer idImagine
    ) {
        RolUtilizator rol = roleHeaderResolver.resolve(headers);
        imagineProdusService.stergeImagine(rol, idImagine);
    }
}
