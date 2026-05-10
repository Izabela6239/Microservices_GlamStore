package com.example.app.catalog_microservice.infrastructure.adapter;

import com.example.app.catalog_microservice.domain.model.ImagineProdus;
import com.example.app.catalog_microservice.domain.contract.ImagineProdusRepository;
import com.example.app.catalog_microservice.infrastructure.entity.ImagineProdusEntity;
import com.example.app.catalog_microservice.infrastructure.entity.ProdusCosmeticEntity;
import com.example.app.catalog_microservice.infrastructure.mapper.ProdusCosmeticPersistenceMapper;
import com.example.app.catalog_microservice.infrastructure.repository.JpaImagineProdusRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ImagineProdusJpaAdapter implements ImagineProdusRepository {
    private final JpaImagineProdusRepository jpaRepository;
    private final ProdusCosmeticPersistenceMapper mapper;

    public ImagineProdusJpaAdapter(JpaImagineProdusRepository jpaRepository, ProdusCosmeticPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public ImagineProdus saveForProdus(Integer idProdus, ImagineProdus imagineProdus) {
        ImagineProdusEntity entity = mapper.toEntity(imagineProdus);
        ProdusCosmeticEntity produs = new ProdusCosmeticEntity();
        produs.setIdProdus(idProdus);
        entity.setProdus(produs);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<ImagineProdus> findById(Integer idImagine) {
        return jpaRepository.findById(idImagine).map(mapper::toDomain);
    }

    @Override
    public List<ImagineProdus> findByProdusId(Integer idProdus) {
        return jpaRepository.findByProdusIdProdus(idProdus)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(Integer idImagine) {
        return jpaRepository.existsById(idImagine);
    }

    @Override
    public void deleteById(Integer idImagine) {
        jpaRepository.deleteById(idImagine);
    }
}
