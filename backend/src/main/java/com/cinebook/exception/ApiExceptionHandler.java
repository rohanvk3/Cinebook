package com.cinebook.exception;

import static org.springframework.http.HttpStatus.CONFLICT;

import java.util.Map;
import java.util.Objects;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
class ApiExceptionHandler {

  @ExceptionHandler(DataIntegrityViolationException.class)
  ResponseEntity<?> conflict() {
    return ResponseEntity.status(CONFLICT)
        .body(
            Map.of(
                "message",
                "This selection conflicts with existing data. Please refresh and retry."));
  }

  @ExceptionHandler(ResponseStatusException.class)
  ResponseEntity<?> invalid(ResponseStatusException e) {
    return ResponseEntity.status(e.getStatusCode())
        .body(Map.of("message", Objects.toString(e.getReason(), "Request failed")));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<?> validation(MethodArgumentNotValidException e) {
    var error = e.getBindingResult().getFieldError();
    return ResponseEntity.badRequest()
        .body(
            Map.of(
                "message",
                error == null
                    ? "Invalid input"
                    : error.getField() + " " + error.getDefaultMessage()));
  }
}
