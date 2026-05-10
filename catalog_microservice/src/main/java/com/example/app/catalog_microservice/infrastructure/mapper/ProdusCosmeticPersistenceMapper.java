package com.example.app.catalog_microservice.infrastructure.mapper;

import com.example.app.catalog_microservice.domain.model.ImagineProdus;
import com.example.app.catalog_microservice.domain.model.ProdusCosmetic;
import com.example.app.catalog_microservice.infrastructure.entity.ImagineProdusEntity;
import com.example.app.catalog_microservice.infrastructure.entity.ProdusCosmeticEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProdusCosmeticPersistenceMapper {
    public ProdusCosmetic toDomain(ProdusCosmeticEntity entity) {
        return new ProdusCosmetic(
                entity.getIdProdus(),
                entity.getDenumire(),
                entity.getProducator(),
                entity.getPretAchizitie(),
                entity.getPretVanzare(),
                entity.getDescriere(),
                entity.getCreatLa(),
                entity.getImagini().stream().map(this::toDomain).toList()
        );
    }

    public ProdusCosmeticEntity toEntity(ProdusCosmetic produs) {
        ProdusCosmeticEntity entity = new ProdusCosmeticEntity();
        entity.setIdProdus(produs.getIdProdus());
        entity.setDenumire(produs.getDenumire());
        entity.setProducator(produs.getProducator());
        entity.setPretAchizitie(produs.getPretAchizitie());
        entity.setPretVanzare(produs.getPretVanzare());
        entity.setDescriere(produs.getDescriere());
        entity.setCreatLa(produs.getCreatLa());
        entity.setImagini(toImageEntities(produs.getImagini()));
        return entity;
    }

    public ImagineProdus toDomain(ImagineProdusEntity entity) {
        return new ImagineProdus(
                entity.getIdImagine(),
                entity.getUrlImagine(),
                entity.getDescriereAlternativa()
        );
    }

    public ImagineProdusEntity toEntity(ImagineProdus imagine) {
        ImagineProdusEntity entity = new ImagineProdusEntity();
        entity.setIdImagine(imagine.getIdImagine());
        entity.setUrlImagine(imagine.getUrlImagine());
        entity.setDescriereAlternativa(imagine.getDescriereAlternativa());
        return entity;
    }

    private List<ImagineProdusEntity> toImageEntities(List<ImagineProdus> imagini) {
        return imagini.stream().map(this::toEntity).toList();
    }
}
