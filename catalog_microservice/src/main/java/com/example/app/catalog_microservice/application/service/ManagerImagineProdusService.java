package com.example.app.catalog_microservice.application.service;

import com.example.app.catalog_microservice.application.exception.ImagineProdusNotFoundException;
import com.example.app.catalog_microservice.application.exception.ProdusCosmeticNotFoundException;
import com.example.app.catalog_microservice.application.security.CatalogAccessPolicy;
import com.example.app.catalog_microservice.application.security.RolUtilizator;
import com.example.app.catalog_microservice.domain.model.ImagineProdus;
import com.example.app.catalog_microservice.domain.contract.ImagineProdusRepository;
import com.example.app.catalog_microservice.domain.contract.ProdusCosmeticRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ManagerImagineProdusService {
    private final ImagineProdusRepository imagineRepository;
    private final ProdusCosmeticRepository produsRepository;
    private final CatalogAccessPolicy accessPolicy;

    public ManagerImagineProdusService(
            ImagineProdusRepository imagineRepository,
            ProdusCosmeticRepository produsRepository,
            CatalogAccessPolicy accessPolicy
    ) {
        this.imagineRepository = imagineRepository;
        this.produsRepository = produsRepository;
        this.accessPolicy = accessPolicy;
    }

    public List<ImagineProdus> getImaginiProdus(Integer idProdus) {
        if (!produsRepository.existsById(idProdus)) {
            throw new ProdusCosmeticNotFoundException(idProdus);
        }
        return imagineRepository.findByProdusId(idProdus);
    }

    @Transactional
    public ImagineProdus adaugaImagine(RolUtilizator rolUtilizator, Integer idProdus, ImagineProdus imagine) {
        accessPolicy.requireManager(rolUtilizator);
        if (!produsRepository.existsById(idProdus)) {
            throw new ProdusCosmeticNotFoundException(idProdus);
        }
        return imagineRepository.saveForProdus(idProdus, imagine);
    }

    @Transactional
    public ImagineProdus actualizeazaImagine(RolUtilizator rolUtilizator, Integer idProdus, Integer idImagine, ImagineProdus imagine) {
        accessPolicy.requireManager(rolUtilizator);
        if (!produsRepository.existsById(idProdus)) {
            throw new ProdusCosmeticNotFoundException(idProdus);
        }
        if (!imagineRepository.existsById(idImagine)) {
            throw new ImagineProdusNotFoundException(idImagine);
        }

        ImagineProdus imagineActualizata = new ImagineProdus(
                idImagine,
                imagine.getUrlImagine(),
                imagine.getDescriereAlternativa()
        );
        return imagineRepository.saveForProdus(idProdus, imagineActualizata);
    }

    @Transactional
    public void stergeImagine(RolUtilizator rolUtilizator, Integer idImagine) {
        accessPolicy.requireManager(rolUtilizator);
        if (!imagineRepository.existsById(idImagine)) {
            throw new ImagineProdusNotFoundException(idImagine);
        }
        imagineRepository.deleteById(idImagine);
    }
}
