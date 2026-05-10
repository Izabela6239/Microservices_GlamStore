package com.example.app.identity_microservice.infrastructure.persistence.adapter;

import com.example.app.identity_microservice.application.contract.AngajatRepository;
import com.example.app.identity_microservice.domain.Angajat;
import com.example.app.identity_microservice.infrastructure.persistence.entity.AngajatEntity;
import com.example.app.identity_microservice.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.example.app.identity_microservice.infrastructure.persistence.repository.JpaAngajatRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaAngajatRepositoryAdapter implements AngajatRepository {

    private final JpaAngajatRepository jpaAngajatRepository;
    private final UserPersistenceMapper mapper;

    public JpaAngajatRepositoryAdapter(JpaAngajatRepository jpaAngajatRepository, UserPersistenceMapper mapper) {
        this.jpaAngajatRepository = jpaAngajatRepository;
        this.mapper = mapper;
    }

    @Override
    public Angajat save(Angajat angajat) {
        AngajatEntity savedEntity = jpaAngajatRepository.save(mapper.toAngajatEntity(angajat));
        return mapper.toAngajatDomain(savedEntity);
    }

    @Override
    public List<Angajat> findAll() {
        return jpaAngajatRepository.findAll()
                .stream()
                .map(mapper::toAngajatDomain)
                .toList();
    }

    @Override
    public Optional<Angajat> findById(Long id) {
        return jpaAngajatRepository.findById(id)
                .map(mapper::toAngajatDomain);
    }

    @Override
    public Optional<Angajat> findByUsername(String username) {
        return jpaAngajatRepository.findByUsername(username)
                .map(mapper::toAngajatDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaAngajatRepository.deleteById(id);
    }
}
