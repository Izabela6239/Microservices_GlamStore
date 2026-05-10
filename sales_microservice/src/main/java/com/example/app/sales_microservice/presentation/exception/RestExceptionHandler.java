package com.example.app.sales_microservice.presentation.exception;

import com.example.app.sales_microservice.application.exception.ProdusCatalogNotFoundException;
import com.example.app.sales_microservice.application.exception.StocInsuficientException;
import com.example.app.sales_microservice.application.exception.VanzareNotFoundException;
import com.example.app.sales_microservice.application.security.AccessDeniedForRoleException;
import com.example.app.sales_microservice.presentation.dto.ProblemResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

@RestControllerAdvice
public class RestExceptionHandler {
    @ExceptionHandler({ProdusCatalogNotFoundException.class, VanzareNotFoundException.class})
    public ResponseEntity<ProblemResponse> handleNotFound(RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ProblemResponse.of(404, "Not Found", exception.getMessage()));
    }

    @ExceptionHandler(StocInsuficientException.class)
    public ResponseEntity<ProblemResponse> handleConflict(StocInsuficientException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ProblemResponse.of(409, "Conflict", exception.getMessage()));
    }

    @ExceptionHandler(AccessDeniedForRoleException.class)
    public ResponseEntity<ProblemResponse> handleForbidden(AccessDeniedForRoleException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ProblemResponse.of(403, "Forbidden", exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemResponse> handleValidation(MethodArgumentNotValidException exception) {
        List<String> details = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        return ResponseEntity.badRequest()
                .body(ProblemResponse.of(400, "Bad Request", "Cererea contine date invalide.", details));
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ProblemResponse> handleBadRequest(Exception exception) {
        return ResponseEntity.badRequest()
                .body(ProblemResponse.of(400, "Bad Request", exception.getMessage()));
    }
}
