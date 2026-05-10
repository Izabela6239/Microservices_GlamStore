package com.example.app.identity_microservice.infrastructure.persistence.entity;

import com.example.app.identity_microservice.domain.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "angajati_detalii")
@PrimaryKeyJoinColumn(name = "id_utilizator")
@Getter
@Setter
public class AngajatEntity extends UserEntity {

    private int idMagazinLucru;

    public AngajatEntity() {
        this.setRole(Role.ANGAJAT);
    }
}
