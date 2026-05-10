package com.example.app.inventory_microservice.infrastructure.persistence.repository;

import com.example.app.inventory_microservice.infrastructure.persistence.entity.MagazinEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaMagazinRepository extends JpaRepository<MagazinEntity, Integer> {
}
