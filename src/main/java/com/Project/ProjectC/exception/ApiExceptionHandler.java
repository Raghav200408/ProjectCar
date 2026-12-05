package com.Project.ProjectC.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(
            org.springframework.web.method.annotation.HandlerMethodValidationException.class)
    ResponseEntity<Map<String, Object>> methodValidation(
            org.springframework.web.method.annotation.HandlerMethodValidationException exception) {
        Map<String, String> fields = new LinkedHashMap<>();
        exception
                .getParameterValidationResults()
                .forEach(
                        result -> {
                            if (result
                                    instanceof
                                    org.springframework.validation.method.ParameterErrors errors) {
                                errors.getFieldErrors()
                                        .forEach(
                                                error ->
                                                        fields.putIfAbsent(
                                                                error.getField(),
                                                                error.getDefaultMessage()));
                            } else {
                                String name = result.getMethodParameter().getParameterName();
                                result.getResolvableErrors()
                                        .forEach(
                                                error ->
                                                        fields.putIfAbsent(
                                                                name == null ? "request" : name,
                                                                error.getDefaultMessage()));
                            }
                        });
        return ResponseEntity.badRequest()
                .body(Map.of("message", "Validation failed", "errors", fields));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException exception) {
        Map<String, String> fields = new LinkedHashMap<>();
        exception
                .getBindingResult()
                .getFieldErrors()
                .forEach(e -> fields.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return ResponseEntity.badRequest()
                .body(Map.of("message", "Validation failed", "errors", fields));
    }

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, String>> status(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode())
                .body(
                        Map.of(
                                "message",
                                exception.getReason() == null
                                        ? "Request failed"
                                        : exception.getReason()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Map<String, String>> conflict() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(
                        Map.of(
                                "message",
                                "Request conflicts with an existing record or database"
                                        + " constraint."));
    }
}

