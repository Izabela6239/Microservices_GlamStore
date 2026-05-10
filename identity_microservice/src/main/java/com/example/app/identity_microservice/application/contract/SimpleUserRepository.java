package com.example.app.identity_microservice.application.contract;

import com.example.app.identity_microservice.domain.SimpleUser;

import java.util.List;
import java.util.Optional;

public interface SimpleUserRepository {

    SimpleUser save(SimpleUser user);

    List<SimpleUser> findAll();

    Optional<SimpleUser> findById(Long id);

    Optional<SimpleUser> findByUsername(String username);

    void deleteById(Long id);
}
