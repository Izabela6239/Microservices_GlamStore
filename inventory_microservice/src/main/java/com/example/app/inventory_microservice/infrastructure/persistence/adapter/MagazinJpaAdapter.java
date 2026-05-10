package com.example.app.inventory_microservice.infrastructure.persistence.adapter;

import com.example.app.inventory_microservice.domain.model.Magazin;
import com.example.app.inventory_microservice.domain.contract.MagazinRepository;
import com.example.app.inventory_microservice.infrastructure.persistence.mapper.InventoryPersistenceMapper;
import com.example.app.inventory_microservice.infrastructure.persistence.repository.JpaMagazinRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MagazinJpaAdapter implements MagazinRepository {
    private final JpaMagazinRepository jpaRepository;
    private final InventoryPersistenceMapper mapper;

    public MagazinJpaAdapter(JpaMagazinRepository jpaRepository, InventoryPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Magazin save(Magazin magazin) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(magazin)));
    }

    @Override
    public Optional<Magazin> findById(Integer idMagazin) {
        return jpaRepository.findById(idMagazin).map(mapper::toDomain);
    }

    @Override
    public List<Magazin> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsById(Integer idMagazin) {
        return jpaRepository.existsById(idMagazin);
    }

    @Override
    public void deleteById(Integer idMagazin) {
        jpaRepository.deleteById(idMagazin);
    }
}
