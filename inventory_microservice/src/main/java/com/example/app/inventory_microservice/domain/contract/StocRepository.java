package com.example.app.inventory_microservice.domain.contract;

import com.example.app.inventory_microservice.domain.model.Stoc;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StocRepository {
    Stoc save(Stoc stoc);

    Optional<Stoc> findByMagazinIdAndProdusId(Integer idMagazin, Integer idProdus);

    List<Stoc> findByMagazinId(Integer idMagazin);

    List<Stoc> findByProdusId(Integer idProdus);

    List<Stoc> findByMagazinIdAndProdusIdIn(Integer idMagazin, Collection<Integer> produsIds);

    void deleteByMagazinId(Integer idMagazin);
}
