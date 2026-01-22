package com.example.smartpark.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Payload DTO for Check Out Request
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CheckOutRequest {

    @NotNull(message = "Lot ID is required")
    private Long lotId;

    @NotNull(message = "License Plate is required")
    private String licensePlate;
}
