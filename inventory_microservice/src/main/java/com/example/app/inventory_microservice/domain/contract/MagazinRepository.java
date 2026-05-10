package com.example.app.inventory_microservice.domain.contract;

import com.example.app.inventory_microservice.domain.model.Magazin;

import java.util.List;
import java.util.Optional;

public interface MagazinRepository {
    Magazin save(Magazin magazin);

    Optional<Magazin> findById(Integer idMagazin);

    List<Magazin> findAll();

    boolean existsById(Integer idMagazin);

    void deleteById(Integer idMagazin);
}
