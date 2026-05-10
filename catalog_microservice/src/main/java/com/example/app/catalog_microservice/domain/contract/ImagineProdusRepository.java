package com.example.app.catalog_microservice.domain.contract;

import com.example.app.catalog_microservice.domain.model.ImagineProdus;

import java.util.List;
import java.util.Optional;

public interface ImagineProdusRepository {
    ImagineProdus saveForProdus(Integer idProdus, ImagineProdus imagineProdus);

    Optional<ImagineProdus> findById(Integer idImagine);

    List<ImagineProdus> findByProdusId(Integer idProdus);

    boolean existsById(Integer idImagine);

    void deleteById(Integer idImagine);
}
