package com.example.app.catalog_microservice.infrastructure.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "imagini_produs")
public class ImagineProdusEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_imagine")
    private Integer idImagine;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_produs", nullable = false)
    private ProdusCosmeticEntity produs;

    @Column(name = "url_imagine", nullable = false, length = 255)
    private String urlImagine;

    @Column(name = "descriere_alternativa", length = 100)
    private String descriereAlternativa;

    public Integer getIdImagine() {
        return idImagine;
    }

    public void setIdImagine(Integer idImagine) {
        this.idImagine = idImagine;
    }

    public ProdusCosmeticEntity getProdus() {
        return produs;
    }

    public void setProdus(ProdusCosmeticEntity produs) {
        this.produs = produs;
    }

    public String getUrlImagine() {
        return urlImagine;
    }

    public void setUrlImagine(String urlImagine) {
        this.urlImagine = urlImagine;
    }

    public String getDescriereAlternativa() {
        return descriereAlternativa;
    }

    public void setDescriereAlternativa(String descriereAlternativa) {
        this.descriereAlternativa = descriereAlternativa;
    }
}
