package com.example.app.catalog_microservice.infrastructure.repository;

import com.example.app.catalog_microservice.infrastructure.entity.ImagineProdusEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaImagineProdusRepository extends JpaRepository<ImagineProdusEntity, Integer> {
    List<ImagineProdusEntity> findByProdusIdProdus(Integer idProdus);
}
