package com.example.app.inventory_microservice.infrastructure.persistence.mapper;

import com.example.app.inventory_microservice.domain.model.Magazin;
import com.example.app.inventory_microservice.domain.model.Stoc;
import com.example.app.inventory_microservice.infrastructure.persistence.entity.MagazinEntity;
import com.example.app.inventory_microservice.infrastructure.persistence.entity.StocEntity;
import org.springframework.stereotype.Component;

@Component
public class InventoryPersistenceMapper {
    public Magazin toDomain(MagazinEntity entity) {
        return new Magazin(entity.getIdMagazin(), entity.getNume(), entity.getAdresa(), entity.getOras());
    }

    public MagazinEntity toEntity(Magazin magazin) {
        MagazinEntity entity = new MagazinEntity();
        entity.setIdMagazin(magazin.getIdMagazin());
        entity.setNume(magazin.getNume());
        entity.setAdresa(magazin.getAdresa());
        entity.setOras(magazin.getOras());
        return entity;
    }

    public Stoc toDomain(StocEntity entity) {
        return new Stoc(
                entity.getIdStoc(),
                entity.getMagazin().getIdMagazin(),
                entity.getIdProdus(),
                entity.getCantitate(),
                entity.isDisponibil(),
                entity.getUltimaActualizare()
        );
    }

    public StocEntity toEntity(Stoc stoc) {
        StocEntity entity = new StocEntity();
        entity.setIdStoc(stoc.getIdStoc());
        MagazinEntity magazin = new MagazinEntity();
        magazin.setIdMagazin(stoc.getIdMagazin());
        entity.setMagazin(magazin);
        entity.setIdProdus(stoc.getIdProdus());
        entity.setCantitate(stoc.getCantitate());
        entity.setDisponibil(stoc.isDisponibil());
        entity.setUltimaActualizare(stoc.getUltimaActualizare());
        return entity;
    }
}
