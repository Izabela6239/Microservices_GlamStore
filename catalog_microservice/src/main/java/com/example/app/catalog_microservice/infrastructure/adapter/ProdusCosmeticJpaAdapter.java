package com.example.app.catalog_microservice.infrastructure.adapter;

import com.example.app.catalog_microservice.domain.model.ProdusCatalogFilter;
import com.example.app.catalog_microservice.domain.model.ProdusCosmetic;
import com.example.app.catalog_microservice.domain.model.SortareProdus;
import com.example.app.catalog_microservice.domain.contract.ProdusCosmeticRepository;
import com.example.app.catalog_microservice.infrastructure.entity.ProdusCosmeticEntity;
import com.example.app.catalog_microservice.infrastructure.mapper.ProdusCosmeticPersistenceMapper;
import com.example.app.catalog_microservice.infrastructure.repository.JpaProdusCosmeticRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ProdusCosmeticJpaAdapter implements ProdusCosmeticRepository {
    private final JpaProdusCosmeticRepository jpaRepository;
    private final ProdusCosmeticPersistenceMapper mapper;

    public ProdusCosmeticJpaAdapter(JpaProdusCosmeticRepository jpaRepository, ProdusCosmeticPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public ProdusCosmetic save(ProdusCosmetic produsCosmetic) {
        ProdusCosmeticEntity entity = mapper.toEntity(produsCosmetic);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<ProdusCosmetic> findById(Integer idProdus) {
        return jpaRepository.findWithImaginiByIdProdus(idProdus).map(mapper::toDomain);
    }

    @Override
    public List<ProdusCosmetic> findAll(ProdusCatalogFilter filter, SortareProdus sortare) {
        return jpaRepository.findAll(specification(filter), sort(sortare))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<ProdusCosmetic> findByDenumire(String denumire) {
        return jpaRepository.findByDenumireContainingIgnoreCase(denumire)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<ProdusCosmetic> findByProducator(String producator) {
        return jpaRepository.findByProducatorContainingIgnoreCase(producator)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(Integer idProdus) {
        return jpaRepository.existsById(idProdus);
    }

    @Override
    public void deleteById(Integer idProdus) {
        jpaRepository.deleteById(idProdus);
    }

    private Specification<ProdusCosmeticEntity> specification(ProdusCatalogFilter filter) {
        return (root, query, criteriaBuilder) -> {
            if (query != null) {
                root.fetch("imagini", jakarta.persistence.criteria.JoinType.LEFT);
                query.distinct(true);
            }

            List<Predicate> predicates = new ArrayList<>();
            if (filter == null) {
                return criteriaBuilder.conjunction();
            }
            if (filter.denumire() != null && !filter.denumire().isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("denumire")),
                        "%" + filter.denumire().toLowerCase() + "%"
                ));
            }
            if (filter.producator() != null && !filter.producator().isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("producator")),
                        "%" + filter.producator().toLowerCase() + "%"
                ));
            }
            if (filter.pretMinim() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("pretVanzare"), filter.pretMinim()));
            }
            if (filter.pretMaxim() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("pretVanzare"), filter.pretMaxim()));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private Sort sort(SortareProdus sortare) {
        return switch (sortare == null ? SortareProdus.DENUMIRE_ASC : sortare) {
            case PRET_ASC -> Sort.by(Sort.Direction.ASC, "pretVanzare");
            case PRET_DESC -> Sort.by(Sort.Direction.DESC, "pretVanzare");
            case DENUMIRE_ASC -> Sort.by(Sort.Direction.ASC, "denumire");
        };
    }
}
