package com.example.app.catalog_microservice.presentation.mapper;

import com.example.app.catalog_microservice.domain.model.ImagineProdus;
import com.example.app.catalog_microservice.domain.model.ProdusCosmetic;
import com.example.app.catalog_microservice.presentation.dto.ImagineProdusRequest;
import com.example.app.catalog_microservice.presentation.dto.ImagineProdusResponse;
import com.example.app.catalog_microservice.presentation.dto.ProdusCosmeticRequest;
import com.example.app.catalog_microservice.presentation.dto.ProdusCosmeticResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProdusCosmeticRestMapper {
    public List<ImagineProdus> toImageDomain(List<ImagineProdusRequest> imagini) {
        if (imagini == null) {
            return List.of();
        }
        return imagini.stream()
                .map(imagine -> new ImagineProdus(
                        imagine.idImagine(),
                        imagine.urlImagine(),
                        imagine.descriereAlternativa()
                ))
                .toList();
    }

    public ImagineProdus toImageDomain(ImagineProdusRequest imagine) {
        return new ImagineProdus(
                imagine.idImagine(),
                imagine.urlImagine(),
                imagine.descriereAlternativa()
        );
    }

    public ProdusCosmeticResponse toResponse(ProdusCosmetic produs) {
        return new ProdusCosmeticResponse(
                produs.getIdProdus(),
                produs.getDenumire(),
                produs.getProducator(),
                produs.getPretAchizitie(),
                produs.getPretVanzare(),
                produs.getDescriere(),
                produs.getCreatLa(),
                produs.getImagini().stream().map(this::toImageResponse).toList()
        );
    }

    public List<ProdusCosmeticResponse> toResponseList(List<ProdusCosmetic> produse) {
        return produse.stream().map(this::toResponse).toList();
    }

    public List<ImagineProdus> toImageDomain(ProdusCosmeticRequest request) {
        return toImageDomain(request.imagini());
    }

    public ImagineProdusResponse toImageResponse(ImagineProdus imagine) {
        return new ImagineProdusResponse(
                imagine.getIdImagine(),
                imagine.getUrlImagine(),
                imagine.getDescriereAlternativa()
        );
    }
}
