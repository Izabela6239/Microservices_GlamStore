package com.example.app.identity_microservice.infrastructure.persistence.repository;

import com.example.app.identity_microservice.infrastructure.persistence.entity.SimpleUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaSimpleUserRepository extends JpaRepository<SimpleUserEntity, Long> {

    Optional<SimpleUserEntity> findByUsername(String username);
}
