package com.example.smartpark.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class ParkingRecord {

    private VehicleDTO vehicleDTO;
    private ParkingLotDTO parkingLotDTO;
    private LocalDateTime checkInTime;
    private LocalDateTime checkoutTime;
}
