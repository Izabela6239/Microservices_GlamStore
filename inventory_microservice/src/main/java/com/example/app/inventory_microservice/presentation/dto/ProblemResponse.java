package com.example.app.inventory_microservice.presentation.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ProblemResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        List<String> details
) {
    public static ProblemResponse of(int status, String error, String message) {
        return new ProblemResponse(LocalDateTime.now(), status, error, message, List.of());
    }

    public static ProblemResponse of(int status, String error, String message, List<String> details) {
        return new ProblemResponse(LocalDateTime.now(), status, error, message, details);
    }
}
