package com.example.smartpark.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class ParkingLotDTO {

    private Long id;

    @NotNull(message = "Parking Lot Location is Required")
    private String location;

    @NotNull(message = "Parking Lot Capacity is required")
    @Min(value = 1, message = "Parking Lot Capacity must be at least 1")
    private Integer capacity;
}
