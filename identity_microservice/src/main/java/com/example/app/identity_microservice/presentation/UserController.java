package com.example.app.identity_microservice.presentation;

import com.example.app.identity_microservice.application.service.UserService;
import com.example.app.identity_microservice.domain.Angajat;
import com.example.app.identity_microservice.domain.SimpleUser;
import com.example.app.identity_microservice.domain.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<SimpleUser> register(@RequestBody SimpleUser user) {
        return ResponseEntity.ok(userService.registerSimpleUser(user));
    }

    @PostMapping("/register-employee")
    public ResponseEntity<Angajat> registerEmployee(@RequestBody Angajat employee) {
        return ResponseEntity.ok(userService.registerAngajat(employee));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getAll() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> update(@PathVariable Long id, @RequestBody User userDetails) {
        try {
            User updatedUser = userService.saveUpdate(id, userDetails);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        try {
            User user = userService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/simple")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SimpleUser>> getAllSimpleUsers() {
        return ResponseEntity.ok(userService.getAllSimpleUsers());
    }

    @GetMapping("/simple/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SimpleUser> getSimpleUserById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(userService.getSimpleUserById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/simple/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SimpleUser> updateSimpleUser(@PathVariable Long id, @RequestBody SimpleUser userDetails) {
        try {
            return ResponseEntity.ok(userService.updateSimpleUser(id, userDetails));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/simple/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteSimpleUser(@PathVariable Long id) {
        userService.deleteSimpleUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/employees")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Angajat>> getAllAngajati() {
        return ResponseEntity.ok(userService.getAllAngajati());
    }

    @GetMapping("/employees/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Angajat> getAngajatById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(userService.getAngajatById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/employees/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Angajat> updateAngajat(@PathVariable Long id, @RequestBody Angajat angajatDetails) {
        try {
            return ResponseEntity.ok(userService.updateAngajat(id, angajatDetails));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/employees/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAngajat(@PathVariable Long id) {
        userService.deleteAngajat(id);
        return ResponseEntity.noContent().build();
    }
}
