package com.example.app.sales_microservice.infrastructure.persistence.mapper;

import com.example.app.sales_microservice.domain.model.ItemVanzare;
import com.example.app.sales_microservice.domain.model.Vanzare;
import com.example.app.sales_microservice.infrastructure.persistence.entity.ItemVanzareEntity;
import com.example.app.sales_microservice.infrastructure.persistence.entity.VanzareEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class VanzarePersistenceMapper {
    public Vanzare toDomain(VanzareEntity entity) {
        return new Vanzare(
                entity.getIdVanzare(),
                entity.getDataVanzare(),
                entity.getIdAngajat(),
                entity.getIdMagazin(),
                entity.getTotalGeneral(),
                entity.getMetodaPlata(),
                entity.getIteme().stream().map(this::toDomain).toList()
        );
    }

    public VanzareEntity toEntity(Vanzare vanzare) {
        VanzareEntity entity = new VanzareEntity();
        entity.setIdVanzare(vanzare.getIdVanzare());
        entity.setDataVanzare(vanzare.getDataVanzare());
        entity.setIdAngajat(vanzare.getIdAngajat());
        entity.setIdMagazin(vanzare.getIdMagazin());
        entity.setTotalGeneral(vanzare.getTotalGeneral());
        entity.setMetodaPlata(vanzare.getMetodaPlata());
        entity.setIteme(toItemEntities(vanzare.getIteme()));
        return entity;
    }

    private ItemVanzare toDomain(ItemVanzareEntity entity) {
        return new ItemVanzare(
                entity.getIdItem(),
                entity.getIdProdus(),
                entity.getDenumireSnapshot(),
                entity.getPretSnapshot(),
                entity.getCantitate()
        );
    }

    private List<ItemVanzareEntity> toItemEntities(List<ItemVanzare> iteme) {
        return iteme.stream().map(item -> {
            ItemVanzareEntity entity = new ItemVanzareEntity();
            entity.setIdItem(item.getIdItem());
            entity.setIdProdus(item.getIdProdus());
            entity.setDenumireSnapshot(item.getDenumireSnapshot());
            entity.setPretSnapshot(item.getPretSnapshot());
            entity.setCantitate(item.getCantitate());
            entity.setSubtotal(item.getSubtotal());
            return entity;
        }).toList();
    }
}
