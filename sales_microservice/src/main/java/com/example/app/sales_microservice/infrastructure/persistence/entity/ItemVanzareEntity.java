package com.example.app.sales_microservice.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "iteme_vanzare")
public class ItemVanzareEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item")
    private Long idItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_vanzare", nullable = false)
    private VanzareEntity vanzare;

    @Column(name = "id_produs", nullable = false)
    private Integer idProdus;

    @Column(name = "denumire_snapshot", nullable = false, length = 100)
    private String denumireSnapshot;

    @Column(name = "pret_snapshot", nullable = false, precision = 10, scale = 2)
    private BigDecimal pretSnapshot;

    @Column(name = "cantitate", nullable = false)
    private int cantitate;

    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    public Long getIdItem() {
        return idItem;
    }

    public void setIdItem(Long idItem) {
        this.idItem = idItem;
    }

    public VanzareEntity getVanzare() {
        return vanzare;
    }

    public void setVanzare(VanzareEntity vanzare) {
        this.vanzare = vanzare;
    }

    public Integer getIdProdus() {
        return idProdus;
    }

    public void setIdProdus(Integer idProdus) {
        this.idProdus = idProdus;
    }

    public String getDenumireSnapshot() {
        return denumireSnapshot;
    }

    public void setDenumireSnapshot(String denumireSnapshot) {
        this.denumireSnapshot = denumireSnapshot;
    }

    public BigDecimal getPretSnapshot() {
        return pretSnapshot;
    }

    public void setPretSnapshot(BigDecimal pretSnapshot) {
        this.pretSnapshot = pretSnapshot;
    }

    public int getCantitate() {
        return cantitate;
    }

    public void setCantitate(int cantitate) {
        this.cantitate = cantitate;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
