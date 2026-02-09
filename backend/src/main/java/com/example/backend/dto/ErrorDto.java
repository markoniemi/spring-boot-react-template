package com.example.backend.dto;

import java.util.Map;
import lombok.Value;
import org.springframework.web.bind.MethodArgumentNotValidException;

@Value
public class ErrorDto {
  String message;
  Map<String, String> errors;

  public static ErrorDto of(Exception e) {
    return new ErrorDto(e.getClass().getSimpleName(), null);
  }

  public static ErrorDto of(MethodArgumentNotValidException ex) {
    Map<String, String> errors = new java.util.HashMap<>();
    ex.getBindingResult()
        .getFieldErrors()
        .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
    ex.getBindingResult()
        .getGlobalErrors()
        .forEach(error -> errors.put(error.getObjectName(), error.getDefaultMessage()));
    return new ErrorDto("Validation failed", errors);
  }
}
