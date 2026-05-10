package com.example.app.identity_microservice.infrastructure.persistence.adapter;

import com.example.app.identity_microservice.application.contract.SimpleUserRepository;
import com.example.app.identity_microservice.domain.SimpleUser;
import com.example.app.identity_microservice.infrastructure.persistence.entity.SimpleUserEntity;
import com.example.app.identity_microservice.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.example.app.identity_microservice.infrastructure.persistence.repository.JpaSimpleUserRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JpaSimpleUserRepositoryAdapter implements SimpleUserRepository {

    private final JpaSimpleUserRepository jpaSimpleUserRepository;
    private final UserPersistenceMapper mapper;

    public JpaSimpleUserRepositoryAdapter(JpaSimpleUserRepository jpaSimpleUserRepository, UserPersistenceMapper mapper) {
        this.jpaSimpleUserRepository = jpaSimpleUserRepository;
        this.mapper = mapper;
    }

    @Override
    public SimpleUser save(SimpleUser user) {
        SimpleUserEntity savedEntity = jpaSimpleUserRepository.save(mapper.toSimpleUserEntity(user));
        return mapper.toSimpleUserDomain(savedEntity);
    }

    @Override
    public List<SimpleUser> findAll() {
        return jpaSimpleUserRepository.findAll()
                .stream()
                .map(mapper::toSimpleUserDomain)
                .toList();
    }

    @Override
    public Optional<SimpleUser> findById(Long id) {
        return jpaSimpleUserRepository.findById(id)
                .map(mapper::toSimpleUserDomain);
    }

    @Override
    public Optional<SimpleUser> findByUsername(String username) {
        return jpaSimpleUserRepository.findByUsername(username)
                .map(mapper::toSimpleUserDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaSimpleUserRepository.deleteById(id);
    }
}
