package com.example.app.catalog_microservice.application.service;

import com.example.app.catalog_microservice.application.exception.ProdusCosmeticNotFoundException;
import com.example.app.catalog_microservice.application.security.CatalogAccessPolicy;
import com.example.app.catalog_microservice.application.security.RolUtilizator;
import com.example.app.catalog_microservice.domain.model.ImagineProdus;
import com.example.app.catalog_microservice.domain.model.ProdusCosmetic;
import com.example.app.catalog_microservice.domain.contract.ProdusCosmeticRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ManagerCatalogService {
    private final ProdusCosmeticRepository produsRepository;
    private final CatalogAccessPolicy accessPolicy;

    public ManagerCatalogService(ProdusCosmeticRepository produsRepository, CatalogAccessPolicy accessPolicy) {
        this.produsRepository = produsRepository;
        this.accessPolicy = accessPolicy;
    }

    @Transactional
    public ProdusCosmetic adaugaProdus(
            RolUtilizator rolUtilizator,
            String denumire,
            String producator,
            BigDecimal pretAchizitie,
            BigDecimal pretVanzare,
            String descriere,
            List<ImagineProdus> imagini
    ) {
        accessPolicy.requireManager(rolUtilizator);
        ProdusCosmetic produs = new ProdusCosmetic(
                null,
                denumire,
                producator,
                pretAchizitie,
                pretVanzare,
                descriere,
                LocalDateTime.now(),
                imagini
        );
        return produsRepository.save(produs);
    }

    @Transactional
    public ProdusCosmetic actualizeazaProdus(
            RolUtilizator rolUtilizator,
            Integer idProdus,
            String denumire,
            String producator,
            BigDecimal pretAchizitie,
            BigDecimal pretVanzare,
            String descriere,
            List<ImagineProdus> imagini
    ) {
        accessPolicy.requireManager(rolUtilizator);
        ProdusCosmetic existent = produsRepository.findById(idProdus)
                .orElseThrow(() -> new ProdusCosmeticNotFoundException(idProdus));

        ProdusCosmetic actualizat = existent
                .actualizeazaDate(denumire, producator, pretAchizitie, pretVanzare, descriere)
                .cuImagini(imagini);
        return produsRepository.save(actualizat);
    }

    @Transactional
    public void stergeProdus(RolUtilizator rolUtilizator, Integer idProdus) {
        accessPolicy.requireManager(rolUtilizator);
        if (!produsRepository.existsById(idProdus)) {
            throw new ProdusCosmeticNotFoundException(idProdus);
        }
        produsRepository.deleteById(idProdus);
    }
}
