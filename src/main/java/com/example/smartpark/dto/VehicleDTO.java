package com.example.smartpark.dto;

import com.example.smartpark.enums.VehicleType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class VehicleDTO {

    private Long id;

    private String plateNumber;

    @NotNull(message = "Vehicle's Type is required")
    private VehicleType vehicleType;

    @NotNull(message = "Owner's Name is required")
    private String ownerName;
}
