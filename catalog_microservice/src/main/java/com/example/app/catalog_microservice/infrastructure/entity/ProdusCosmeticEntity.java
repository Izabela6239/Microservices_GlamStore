package com.example.app.catalog_microservice.infrastructure.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "produse_cosmetice")
public class ProdusCosmeticEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_produs")
    private Integer idProdus;

    @Column(name = "denumire", nullable = false, length = 100)
    private String denumire;

    @Column(name = "producator", nullable = false, length = 100)
    private String producator;

    @Column(name = "pret_achizitie", nullable = false, precision = 10, scale = 2)
    private BigDecimal pretAchizitie;

    @Column(name = "pret_vanzare", nullable = false, precision = 10, scale = 2)
    private BigDecimal pretVanzare;

    @Column(name = "descriere", columnDefinition = "TEXT")
    private String descriere;

    @Column(name = "creat_la", nullable = false, updatable = false)
    private LocalDateTime creatLa;

    @OneToMany(mappedBy = "produs", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ImagineProdusEntity> imagini = new ArrayList<>();

    @PrePersist
    void prePersist() {
        if (creatLa == null) {
            creatLa = LocalDateTime.now();
        }
    }

    public Integer getIdProdus() {
        return idProdus;
    }

    public void setIdProdus(Integer idProdus) {
        this.idProdus = idProdus;
    }

    public String getDenumire() {
        return denumire;
    }

    public void setDenumire(String denumire) {
        this.denumire = denumire;
    }

    public String getProducator() {
        return producator;
    }

    public void setProducator(String producator) {
        this.producator = producator;
    }

    public BigDecimal getPretAchizitie() {
        return pretAchizitie;
    }

    public void setPretAchizitie(BigDecimal pretAchizitie) {
        this.pretAchizitie = pretAchizitie;
    }

    public BigDecimal getPretVanzare() {
        return pretVanzare;
    }

    public void setPretVanzare(BigDecimal pretVanzare) {
        this.pretVanzare = pretVanzare;
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    public LocalDateTime getCreatLa() {
        return creatLa;
    }

    public void setCreatLa(LocalDateTime creatLa) {
        this.creatLa = creatLa;
    }

    public List<ImagineProdusEntity> getImagini() {
        return imagini;
    }

    public void setImagini(List<ImagineProdusEntity> imagini) {
        this.imagini.clear();
        if (imagini != null) {
            imagini.forEach(this::addImagine);
        }
    }

    public void addImagine(ImagineProdusEntity imagine) {
        imagine.setProdus(this);
        this.imagini.add(imagine);
    }
}
