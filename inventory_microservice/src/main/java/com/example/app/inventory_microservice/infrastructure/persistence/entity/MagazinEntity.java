package com.example.app.inventory_microservice.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "magazine")
public class MagazinEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_magazin")
    private Integer idMagazin;

    @Column(name = "nume", nullable = false, length = 100)
    private String nume;

    @Column(name = "adresa", nullable = false, length = 255)
    private String adresa;

    @Column(name = "oras", nullable = false, length = 50)
    private String oras;

    public Integer getIdMagazin() {
        return idMagazin;
    }

    public void setIdMagazin(Integer idMagazin) {
        this.idMagazin = idMagazin;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getAdresa() {
        return adresa;
    }

    public void setAdresa(String adresa) {
        this.adresa = adresa;
    }

    public String getOras() {
        return oras;
    }

    public void setOras(String oras) {
        this.oras = oras;
    }
}
