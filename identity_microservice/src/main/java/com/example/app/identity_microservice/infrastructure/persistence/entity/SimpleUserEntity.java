package com.example.app.identity_microservice.infrastructure.persistence.entity;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class SimpleUserEntity extends UserEntity {
}
