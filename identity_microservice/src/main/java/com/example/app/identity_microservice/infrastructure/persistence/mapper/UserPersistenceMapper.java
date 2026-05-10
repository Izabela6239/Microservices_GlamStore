package com.example.app.identity_microservice.infrastructure.persistence.mapper;

import com.example.app.identity_microservice.domain.Angajat;
import com.example.app.identity_microservice.domain.Role;
import com.example.app.identity_microservice.domain.SimpleUser;
import com.example.app.identity_microservice.domain.User;
import com.example.app.identity_microservice.infrastructure.persistence.entity.AngajatEntity;
import com.example.app.identity_microservice.infrastructure.persistence.entity.SimpleUserEntity;
import com.example.app.identity_microservice.infrastructure.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceMapper {

    public UserEntity toEntity(User user) {
        if (user instanceof Angajat angajat) {
            return toAngajatEntity(angajat);
        }

        return toSimpleUserEntity(user);
    }

    public User toDomain(UserEntity entity) {
        if (entity instanceof AngajatEntity angajatEntity) {
            return toAngajatDomain(angajatEntity);
        }

        if (entity instanceof SimpleUserEntity simpleUserEntity) {
            return toSimpleUserDomain(simpleUserEntity);
        }

        return toBaseUserDomain(entity);
    }

    public SimpleUserEntity toSimpleUserEntity(User user) {
        SimpleUserEntity entity = new SimpleUserEntity();
        copyBaseFields(user, entity);
        return entity;
    }

    public AngajatEntity toAngajatEntity(Angajat angajat) {
        AngajatEntity entity = new AngajatEntity();
        copyBaseFields(angajat, entity);
        entity.setRole(Role.ANGAJAT);
        entity.setIdMagazinLucru(angajat.getIdMagazinLucru());
        return entity;
    }

    public SimpleUser toSimpleUserDomain(SimpleUserEntity entity) {
        SimpleUser user = new SimpleUser();
        copyBaseFields(entity, user);
        return user;
    }

    public Angajat toAngajatDomain(AngajatEntity entity) {
        Angajat angajat = new Angajat();
        copyBaseFields(entity, angajat);
        angajat.setIdMagazinLucru(entity.getIdMagazinLucru());
        return angajat;
    }

    private User toBaseUserDomain(UserEntity entity) {
        User user = new User();
        copyBaseFields(entity, user);
        return user;
    }

    private void copyBaseFields(User source, UserEntity target) {
        target.setId(source.getId());
        target.setUsername(source.getUsername());
        target.setParola(source.getParola());
        target.setRole(source.getRole());
    }

    private void copyBaseFields(UserEntity source, User target) {
        target.setId(source.getId());
        target.setUsername(source.getUsername());
        target.setParola(source.getParola());
        target.setRole(source.getRole());
    }
}
