package com.example.app.identity_microservice.domain;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Angajat extends User {

    private int idMagazinLucru;

    public Angajat() {
        this.setRole(Role.ANGAJAT);
    }
}
