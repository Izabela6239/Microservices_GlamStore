package com.example.app.sales_microservice.infrastructure.persistence.adapter;

import com.example.app.sales_microservice.domain.model.Vanzare;
import com.example.app.sales_microservice.domain.contract.VanzareRepository;
import com.example.app.sales_microservice.infrastructure.persistence.mapper.VanzarePersistenceMapper;
import com.example.app.sales_microservice.infrastructure.persistence.repository.JpaVanzareRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class VanzareJpaAdapter implements VanzareRepository {
    private final JpaVanzareRepository jpaRepository;
    private final VanzarePersistenceMapper mapper;

    public VanzareJpaAdapter(JpaVanzareRepository jpaRepository, VanzarePersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Vanzare save(Vanzare vanzare) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(vanzare)));
    }

    @Override
    public Optional<Vanzare> findById(Long idVanzare) {
        return jpaRepository.findWithItemeByIdVanzare(idVanzare).map(mapper::toDomain);
    }

    @Override
    public List<Vanzare> findByMagazinId(Integer idMagazin) {
        return jpaRepository.findByIdMagazin(idMagazin).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Vanzare> findByDateRange(LocalDateTime start, LocalDateTime end) {
        return jpaRepository.findByDataVanzareBetween(start, end).stream().map(mapper::toDomain).toList();
    }
}
