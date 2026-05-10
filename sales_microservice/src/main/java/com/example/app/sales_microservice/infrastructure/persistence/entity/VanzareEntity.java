package com.example.app.sales_microservice.infrastructure.persistence.entity;

import com.example.app.sales_microservice.domain.model.MetodaPlata;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "vanzari")
public class VanzareEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_vanzare")
    private Long idVanzare;

    @Column(name = "data_vanzare", nullable = false)
    private LocalDateTime dataVanzare;

    @Column(name = "id_angajat", nullable = false, length = 36)
    private String idAngajat;

    @Column(name = "id_magazin", nullable = false)
    private Integer idMagazin;

    @Column(name = "total_general", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalGeneral;

    @Enumerated(EnumType.STRING)
    @Column(name = "metoda_plata", nullable = false, length = 20)
    private MetodaPlata metodaPlata;

    @OneToMany(mappedBy = "vanzare", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemVanzareEntity> iteme = new ArrayList<>();

    @PrePersist
    void prePersist() {
        if (dataVanzare == null) {
            dataVanzare = LocalDateTime.now();
        }
    }

    public Long getIdVanzare() {
        return idVanzare;
    }

    public void setIdVanzare(Long idVanzare) {
        this.idVanzare = idVanzare;
    }

    public LocalDateTime getDataVanzare() {
        return dataVanzare;
    }

    public void setDataVanzare(LocalDateTime dataVanzare) {
        this.dataVanzare = dataVanzare;
    }

    public String getIdAngajat() {
        return idAngajat;
    }

    public void setIdAngajat(String idAngajat) {
        this.idAngajat = idAngajat;
    }

    public Integer getIdMagazin() {
        return idMagazin;
    }

    public void setIdMagazin(Integer idMagazin) {
        this.idMagazin = idMagazin;
    }

    public BigDecimal getTotalGeneral() {
        return totalGeneral;
    }

    public void setTotalGeneral(BigDecimal totalGeneral) {
        this.totalGeneral = totalGeneral;
    }

    public MetodaPlata getMetodaPlata() {
        return metodaPlata;
    }

    public void setMetodaPlata(MetodaPlata metodaPlata) {
        this.metodaPlata = metodaPlata;
    }

    public List<ItemVanzareEntity> getIteme() {
        return iteme;
    }

    public void setIteme(List<ItemVanzareEntity> iteme) {
        this.iteme.clear();
        if (iteme != null) {
            iteme.forEach(this::addItem);
        }
    }

    public void addItem(ItemVanzareEntity item) {
        item.setVanzare(this);
        this.iteme.add(item);
    }
}
