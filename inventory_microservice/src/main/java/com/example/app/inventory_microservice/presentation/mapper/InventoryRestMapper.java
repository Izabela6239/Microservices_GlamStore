package com.example.app.inventory_microservice.presentation.mapper;

import com.example.app.inventory_microservice.domain.model.CatalogProdus;
import com.example.app.inventory_microservice.domain.model.Magazin;
import com.example.app.inventory_microservice.domain.model.ProdusInventar;
import com.example.app.inventory_microservice.presentation.dto.CatalogProdusResponse;
import com.example.app.inventory_microservice.presentation.dto.MagazinRequest;
import com.example.app.inventory_microservice.presentation.dto.MagazinResponse;
import com.example.app.inventory_microservice.presentation.dto.ProdusInventarResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryRestMapper {
    public Magazin toDomain(MagazinRequest request) {
        return new Magazin(null, request.nume(), request.adresa(), request.oras());
    }

    public MagazinResponse toResponse(Magazin magazin) {
        return new MagazinResponse(magazin.getIdMagazin(), magazin.getNume(), magazin.getAdresa(), magazin.getOras());
    }

    public ProdusInventarResponse toResponse(ProdusInventar produsInventar) {
        return new ProdusInventarResponse(
                toResponse(produsInventar.produs()),
                toResponse(produsInventar.magazin()),
                produsInventar.stoc().getIdStoc(),
                produsInventar.stoc().getCantitate(),
                produsInventar.stoc().isDisponibil(),
                produsInventar.stoc().getUltimaActualizare()
        );
    }

    public List<ProdusInventarResponse> toProductInventoryResponseList(List<ProdusInventar> produse) {
        return produse.stream().map(this::toResponse).toList();
    }

    private CatalogProdusResponse toResponse(CatalogProdus produs) {
        return new CatalogProdusResponse(
                produs.idProdus(),
                produs.denumire(),
                produs.producator(),
                produs.pretAchizitie(),
                produs.pretVanzare(),
                produs.descriere(),
                produs.imagini()
        );
    }
}
