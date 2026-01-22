package com.example.smartpark.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Builder
public class ParkingLotStatus {
    private Long lotId;
    private String location;
    private int capacity;
    private int occupied;
    private int available;
}
