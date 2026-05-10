package com.example.app.inventory_microservice.application.service;

import com.example.app.inventory_microservice.application.exception.MagazinNotFoundException;
import com.example.app.inventory_microservice.application.security.InventoryAccessPolicy;
import com.example.app.inventory_microservice.application.security.RolUtilizator;
import com.example.app.inventory_microservice.domain.model.Magazin;
import com.example.app.inventory_microservice.domain.contract.MagazinRepository;
import com.example.app.inventory_microservice.domain.contract.StocRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MagazinService {
    private final MagazinRepository magazinRepository;
    private final StocRepository stocRepository;
    private final InventoryAccessPolicy accessPolicy;

    public MagazinService(MagazinRepository magazinRepository, StocRepository stocRepository, InventoryAccessPolicy accessPolicy) {
        this.magazinRepository = magazinRepository;
        this.stocRepository = stocRepository;
        this.accessPolicy = accessPolicy;
    }

    public List<Magazin> getMagazine() {
        return magazinRepository.findAll();
    }

    public Magazin getMagazin(Integer idMagazin) {
        return magazinRepository.findById(idMagazin)
                .orElseThrow(() -> new MagazinNotFoundException(idMagazin));
    }

    @Transactional
    public Magazin adaugaMagazin(RolUtilizator rol, Magazin magazin) {
        accessPolicy.requireManager(rol);
        return magazinRepository.save(magazin);
    }

    @Transactional
    public Magazin actualizeazaMagazin(RolUtilizator rol, Integer idMagazin, Magazin magazin) {
        accessPolicy.requireManager(rol);
        if (!magazinRepository.existsById(idMagazin)) {
            throw new MagazinNotFoundException(idMagazin);
        }
        return magazinRepository.save(new Magazin(idMagazin, magazin.getNume(), magazin.getAdresa(), magazin.getOras()));
    }

    @Transactional
    public void stergeMagazin(RolUtilizator rol, Integer idMagazin) {
        accessPolicy.requireManager(rol);
        if (!magazinRepository.existsById(idMagazin)) {
            throw new MagazinNotFoundException(idMagazin);
        }
        stocRepository.deleteByMagazinId(idMagazin);
        magazinRepository.deleteById(idMagazin);
    }
}
