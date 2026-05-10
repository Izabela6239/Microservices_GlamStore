package com.example.app.catalog_microservice.domain.model;

import java.util.Objects;

public class ImagineProdus {
    private final Integer idImagine;
    private final String urlImagine;
    private final String descriereAlternativa;

    public ImagineProdus(Integer idImagine, String urlImagine, String descriereAlternativa) {
        this.idImagine = idImagine;
        this.urlImagine = Objects.requireNonNull(urlImagine, "urlImagine is required");
        this.descriereAlternativa = descriereAlternativa;
    }

    public Integer getIdImagine() {
        return idImagine;
    }

    public String getUrlImagine() {
        return urlImagine;
    }

    public String getDescriereAlternativa() {
        return descriereAlternativa;
    }
}
