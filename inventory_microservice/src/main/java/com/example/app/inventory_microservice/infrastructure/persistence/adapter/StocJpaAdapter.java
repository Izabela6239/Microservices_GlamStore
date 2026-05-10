package com.example.app.inventory_microservice.infrastructure.persistence.adapter;

import com.example.app.inventory_microservice.domain.model.Stoc;
import com.example.app.inventory_microservice.domain.contract.StocRepository;
import com.example.app.inventory_microservice.infrastructure.persistence.mapper.InventoryPersistenceMapper;
import com.example.app.inventory_microservice.infrastructure.persistence.repository.JpaStocRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public class StocJpaAdapter implements StocRepository {
    private final JpaStocRepository jpaRepository;
    private final InventoryPersistenceMapper mapper;

    public StocJpaAdapter(JpaStocRepository jpaRepository, InventoryPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Stoc save(Stoc stoc) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(stoc)));
    }

    @Override
    public Optional<Stoc> findByMagazinIdAndProdusId(Integer idMagazin, Integer idProdus) {
        return jpaRepository.findByMagazinIdMagazinAndIdProdus(idMagazin, idProdus).map(mapper::toDomain);
    }

    @Override
    public List<Stoc> findByMagazinId(Integer idMagazin) {
        return jpaRepository.findByMagazinIdMagazin(idMagazin).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Stoc> findByProdusId(Integer idProdus) {
        return jpaRepository.findByIdProdus(idProdus).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Stoc> findByMagazinIdAndProdusIdIn(Integer idMagazin, Collection<Integer> produsIds) {
        if (produsIds == null || produsIds.isEmpty()) {
            return List.of();
        }
        return jpaRepository.findByMagazinIdMagazinAndIdProdusIn(idMagazin, produsIds)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteByMagazinId(Integer idMagazin) {
        jpaRepository.deleteByMagazinIdMagazin(idMagazin);
    }
}
