package com.example.app.identity_microservice.application.contract;

public interface PasswordHasher {

    String hash(String rawPassword);
}
