package com.example.app.identity_microservice.application.contract;

import com.example.app.identity_microservice.domain.Angajat;

import java.util.List;
import java.util.Optional;

public interface AngajatRepository {

    Angajat save(Angajat angajat);

    List<Angajat> findAll();

    Optional<Angajat> findById(Long id);

    Optional<Angajat> findByUsername(String username);

    void deleteById(Long id);
}
