package com.example.smartpark.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Custom object for returning a json error
 */
@Data
@Builder
public class ErrorResponse {
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
}
