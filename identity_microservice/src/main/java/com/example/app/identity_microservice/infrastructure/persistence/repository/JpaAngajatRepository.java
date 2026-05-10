package com.example.app.identity_microservice.infrastructure.persistence.repository;

import com.example.app.identity_microservice.infrastructure.persistence.entity.AngajatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaAngajatRepository extends JpaRepository<AngajatEntity, Long> {

    Optional<AngajatEntity> findByUsername(String username);
}
