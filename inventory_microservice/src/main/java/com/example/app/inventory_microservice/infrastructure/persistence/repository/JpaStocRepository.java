package com.example.app.inventory_microservice.infrastructure.persistence.repository;

import com.example.app.inventory_microservice.infrastructure.persistence.entity.StocEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface JpaStocRepository extends JpaRepository<StocEntity, Long> {
    @EntityGraph(attributePaths = "magazin")
    Optional<StocEntity> findByMagazinIdMagazinAndIdProdus(Integer idMagazin, Integer idProdus);

    @EntityGraph(attributePaths = "magazin")
    List<StocEntity> findByMagazinIdMagazin(Integer idMagazin);

    @EntityGraph(attributePaths = "magazin")
    List<StocEntity> findByIdProdus(Integer idProdus);

    @EntityGraph(attributePaths = "magazin")
    List<StocEntity> findByMagazinIdMagazinAndIdProdusIn(Integer idMagazin, Collection<Integer> idProduse);

    void deleteByMagazinIdMagazin(Integer idMagazin);
}
