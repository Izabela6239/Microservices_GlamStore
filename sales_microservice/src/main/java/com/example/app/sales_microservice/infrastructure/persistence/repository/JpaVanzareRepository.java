package com.example.app.sales_microservice.infrastructure.persistence.repository;

import com.example.app.sales_microservice.infrastructure.persistence.entity.VanzareEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface JpaVanzareRepository extends JpaRepository<VanzareEntity, Long> {
    @EntityGraph(attributePaths = "iteme")
    Optional<VanzareEntity> findWithItemeByIdVanzare(Long idVanzare);

    @EntityGraph(attributePaths = "iteme")
    List<VanzareEntity> findByIdMagazin(Integer idMagazin);

    @EntityGraph(attributePaths = "iteme")
    List<VanzareEntity> findByDataVanzareBetween(LocalDateTime start, LocalDateTime end);
}
