package com.example.app.inventory_microservice.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "stocuri",
        uniqueConstraints = @UniqueConstraint(name = "uk_stoc_magazin_produs", columnNames = {"id_magazin", "id_produs"})
)
public class StocEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_stoc")
    private Long idStoc;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_magazin", nullable = false)
    private MagazinEntity magazin;

    @Column(name = "id_produs", nullable = false)
    private Integer idProdus;

    @Column(name = "cantitate", nullable = false)
    private int cantitate;

    @Column(name = "disponibil", nullable = false)
    private boolean disponibil;

    @Column(name = "ultima_actualizare", nullable = false)
    private LocalDateTime ultimaActualizare;

    @PrePersist
    @PreUpdate
    void markUpdated() {
        disponibil = cantitate > 0;
        ultimaActualizare = LocalDateTime.now();
    }

    public Long getIdStoc() {
        return idStoc;
    }

    public void setIdStoc(Long idStoc) {
        this.idStoc = idStoc;
    }

    public MagazinEntity getMagazin() {
        return magazin;
    }

    public void setMagazin(MagazinEntity magazin) {
        this.magazin = magazin;
    }

    public Integer getIdProdus() {
        return idProdus;
    }

    public void setIdProdus(Integer idProdus) {
        this.idProdus = idProdus;
    }

    public int getCantitate() {
        return cantitate;
    }

    public void setCantitate(int cantitate) {
        this.cantitate = cantitate;
    }

    public boolean isDisponibil() {
        return disponibil;
    }

    public void setDisponibil(boolean disponibil) {
        this.disponibil = disponibil;
    }

    public LocalDateTime getUltimaActualizare() {
        return ultimaActualizare;
    }

    public void setUltimaActualizare(LocalDateTime ultimaActualizare) {
        this.ultimaActualizare = ultimaActualizare;
    }
}
