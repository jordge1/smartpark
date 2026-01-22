package com.example.smartpark.controller;

import com.example.smartpark.dto.CheckInRequest;
import com.example.smartpark.dto.CheckOutRequest;
import com.example.smartpark.dto.ParkingRecord;
import com.example.smartpark.service.ParkingSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ParkingLotActionsController {

    private final ParkingSessionService parkingSessionService;

    @PostMapping("/parking/check-in")
    public ResponseEntity<ParkingRecord> checkIn(@RequestBody @Valid CheckInRequest checkInRequest) {
        ParkingRecord parkingRecord = parkingSessionService.checkInVehicle(checkInRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(parkingRecord);
    }

    @PutMapping("/parking/check-out")
    public ResponseEntity<ParkingRecord> checkOut(@RequestBody @Valid CheckOutRequest checkOutRequest) {
        ParkingRecord parkingRecord = parkingSessionService.checkoutVehicle(checkOutRequest);

        return ResponseEntity.status(HttpStatus.OK).body(parkingRecord);
    }
}
