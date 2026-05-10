package com.example.app.catalog_microservice.infrastructure.repository;

import com.example.app.catalog_microservice.infrastructure.entity.ProdusCosmeticEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface JpaProdusCosmeticRepository extends
        JpaRepository<ProdusCosmeticEntity, Integer>,
        JpaSpecificationExecutor<ProdusCosmeticEntity> {
    @EntityGraph(attributePaths = "imagini")
    Optional<ProdusCosmeticEntity> findWithImaginiByIdProdus(Integer idProdus);

    @EntityGraph(attributePaths = "imagini")
    List<ProdusCosmeticEntity> findByDenumireContainingIgnoreCase(String denumire);

    @EntityGraph(attributePaths = "imagini")
    List<ProdusCosmeticEntity> findByProducatorContainingIgnoreCase(String producator);
}
