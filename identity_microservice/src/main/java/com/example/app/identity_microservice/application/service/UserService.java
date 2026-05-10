package com.example.app.identity_microservice.application.service;

import com.example.app.identity_microservice.application.contract.AngajatRepository;
import com.example.app.identity_microservice.application.contract.PasswordHasher;
import com.example.app.identity_microservice.application.contract.SimpleUserRepository;
import com.example.app.identity_microservice.application.contract.UserRepository;
import com.example.app.identity_microservice.domain.Angajat;
import com.example.app.identity_microservice.domain.Role;
import com.example.app.identity_microservice.domain.SimpleUser;
import com.example.app.identity_microservice.domain.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final SimpleUserRepository simpleUserRepository;
    private final AngajatRepository angajatRepository;
    private final PasswordHasher passwordHasher;

    public UserService(
            UserRepository userRepository,
            SimpleUserRepository simpleUserRepository,
            AngajatRepository angajatRepository,
            PasswordHasher passwordHasher
    ) {
        this.userRepository = userRepository;
        this.simpleUserRepository = simpleUserRepository;
        this.angajatRepository = angajatRepository;
        this.passwordHasher = passwordHasher;
    }

    public User register(User user) {
        user.setParola(passwordHasher.hash(user.getParola()));
        return userRepository.save(user);
    }

    public SimpleUser registerSimpleUser(SimpleUser user) {
        user.setParola(passwordHasher.hash(user.getParola()));
        return simpleUserRepository.save(user);
    }

    public Angajat registerAngajat(Angajat angajat) {
        angajat.setRole(Role.ANGAJAT);
        angajat.setParola(passwordHasher.hash(angajat.getParola()));
        return angajatRepository.save(angajat);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilizatorul nu a fost gasit cu ID-ul: " + id));
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public List<SimpleUser> getAllSimpleUsers() {
        return simpleUserRepository.findAll();
    }

    public SimpleUser getSimpleUserById(Long id) {
        return simpleUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Clientul nu a fost gasit cu ID-ul: " + id));
    }

    public SimpleUser updateSimpleUser(Long id, SimpleUser updates) {
        SimpleUser existingUser = simpleUserRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Clientul nu a fost gasit"));

        if (updates.getUsername() != null) {
            existingUser.setUsername(updates.getUsername());
        }
        if (updates.getRole() != null) {
            existingUser.setRole(updates.getRole());
        }

        return simpleUserRepository.save(existingUser);
    }

    public void deleteSimpleUser(Long id) {
        simpleUserRepository.deleteById(id);
    }

    public List<Angajat> getAllAngajati() {
        return angajatRepository.findAll();
    }

    public Angajat getAngajatById(Long id) {
        return angajatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Angajatul nu a fost gasit cu ID-ul: " + id));
    }

    public Angajat updateAngajat(Long id, Angajat updates) {
        Angajat existingAngajat = angajatRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Angajatul nu a fost gasit"));

        if (updates.getUsername() != null) {
            existingAngajat.setUsername(updates.getUsername());
        }
        if (updates.getIdMagazinLucru() != 0) {
            existingAngajat.setIdMagazinLucru(updates.getIdMagazinLucru());
        }

        existingAngajat.setRole(Role.ANGAJAT);
        return angajatRepository.save(existingAngajat);
    }

    public void deleteAngajat(Long id) {
        angajatRepository.deleteById(id);
    }

    public User saveUpdate(Long id, User updates) {
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilizatorul nu a fost gasit"));

        if (updates.getUsername() != null) {
            existingUser.setUsername(updates.getUsername());
        }
        if (updates.getRole() != null) {
            existingUser.setRole(updates.getRole());
        }

        return userRepository.save(existingUser);
    }
}
