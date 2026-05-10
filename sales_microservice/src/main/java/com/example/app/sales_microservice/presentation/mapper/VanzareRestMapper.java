package com.example.app.sales_microservice.presentation.mapper;

import com.example.app.sales_microservice.application.service.VanzareService;
import com.example.app.sales_microservice.domain.model.ItemVanzare;
import com.example.app.sales_microservice.domain.model.Vanzare;
import com.example.app.sales_microservice.presentation.dto.ItemVanzareRequest;
import com.example.app.sales_microservice.presentation.dto.ItemVanzareResponse;
import com.example.app.sales_microservice.presentation.dto.VanzareResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class VanzareRestMapper {
    public List<VanzareService.ItemCerereVanzare> toApplicationItems(List<ItemVanzareRequest> iteme) {
        return iteme.stream()
                .map(item -> new VanzareService.ItemCerereVanzare(item.idProdus(), item.cantitate()))
                .toList();
    }

    public VanzareResponse toResponse(Vanzare vanzare) {
        return new VanzareResponse(
                vanzare.getIdVanzare(),
                vanzare.getDataVanzare(),
                vanzare.getIdAngajat(),
                vanzare.getIdMagazin(),
                vanzare.getTotalGeneral(),
                vanzare.getMetodaPlata(),
                vanzare.getIteme().stream().map(this::toResponse).toList()
        );
    }

    public List<VanzareResponse> toResponseList(List<Vanzare> vanzari) {
        return vanzari.stream().map(this::toResponse).toList();
    }

    private ItemVanzareResponse toResponse(ItemVanzare item) {
        return new ItemVanzareResponse(
                item.getIdItem(),
                item.getIdProdus(),
                item.getDenumireSnapshot(),
                item.getPretSnapshot(),
                item.getCantitate(),
                item.getSubtotal()
        );
    }
}
