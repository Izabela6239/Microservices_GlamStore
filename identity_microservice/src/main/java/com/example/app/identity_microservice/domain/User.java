package com.example.app.identity_microservice.domain;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class User {

    private Long id;
    private String username;
    private String parola;
    private Role role;

    public User(String username, String parola, Role role) {
        this.username = username;
        this.parola = parola;
        this.role = role;
    }
}
