package com.example.app.sales_microservice.domain.contract;

import com.example.app.sales_microservice.domain.model.Vanzare;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VanzareRepository {
    Vanzare save(Vanzare vanzare);

    Optional<Vanzare> findById(Long idVanzare);

    List<Vanzare> findByMagazinId(Integer idMagazin);

    List<Vanzare> findByDateRange(LocalDateTime start, LocalDateTime end);
}
