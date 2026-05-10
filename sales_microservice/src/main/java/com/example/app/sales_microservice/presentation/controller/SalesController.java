package com.example.app.sales_microservice.presentation.controller;

import com.example.app.sales_microservice.application.security.RolUtilizator;
import com.example.app.sales_microservice.application.service.VanzareService;
import com.example.app.sales_microservice.presentation.dto.VanzareRequest;
import com.example.app.sales_microservice.presentation.dto.VanzareResponse;
import com.example.app.sales_microservice.presentation.mapper.VanzareRestMapper;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SalesController {
    private final VanzareService vanzareService;
    private final VanzareRestMapper mapper;
    private final AuthHeaderResolver authHeaderResolver;

    public SalesController(VanzareService vanzareService, VanzareRestMapper mapper, AuthHeaderResolver authHeaderResolver) {
        this.vanzareService = vanzareService;
        this.mapper = mapper;
        this.authHeaderResolver = authHeaderResolver;
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public VanzareResponse checkout(@RequestHeader HttpHeaders headers, @Valid @RequestBody VanzareRequest request) {
        RolUtilizator rol = authHeaderResolver.role(headers);
        return mapper.toResponse(vanzareService.creeazaVanzare(
                rol,
                authHeaderResolver.username(headers),
                authHeaderResolver.storeId(headers),
                request.idMagazin(),
                request.metodaPlata(),
                mapper.toApplicationItems(request.iteme())
        ));
    }

    @GetMapping("/{idVanzare}")
    public VanzareResponse getVanzare(@PathVariable Long idVanzare) {
        return mapper.toResponse(vanzareService.getVanzare(idVanzare));
    }

    @GetMapping("/magazine/{idMagazin}")
    public List<VanzareResponse> getVanzariMagazin(@PathVariable Integer idMagazin) {
        return mapper.toResponseList(vanzareService.getVanzariMagazin(idMagazin));
    }

    @GetMapping
    public List<VanzareResponse> getVanzariInterval(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ) {
        return mapper.toResponseList(vanzareService.getVanzariInterval(start, end));
    }
}
