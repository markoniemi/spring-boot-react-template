package com.example.backend.dto;

import lombok.Value;

@Value
public class ErrorDto {
    String error;
    String message;
}
