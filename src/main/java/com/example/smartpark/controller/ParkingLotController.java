package com.example.smartpark.controller;

import com.example.smartpark.dto.ParkingLotDTO;
import com.example.smartpark.dto.ParkingLotStatus;
import com.example.smartpark.service.ParkingLotService;
import com.example.smartpark.service.ParkingSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ParkingLotController {

    private final ParkingLotService parkingLotService;
    private final ParkingSessionService parkingSessionService;

    @PostMapping("/parking-lot/register")
    public ResponseEntity<ParkingLotDTO> registerParkingLot(@RequestBody @Valid ParkingLotDTO parkingLotDTO) {
        ParkingLotDTO parkingLot = parkingLotService.registerParkingLot(parkingLotDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(parkingLot);
    }

    @GetMapping("/parking-lot/status/{lotID}")
    public ResponseEntity<ParkingLotStatus> getOccupancyAndAvailability(@PathVariable Long lotID) {
        ParkingLotStatus lotStatus = parkingSessionService.getLotStatus(lotID);

        return ResponseEntity.status(HttpStatus.OK).body(lotStatus);
    }

}
