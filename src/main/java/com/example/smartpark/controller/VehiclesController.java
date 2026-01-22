package com.example.smartpark.controller;

import com.example.smartpark.dto.VehicleDTO;
import com.example.smartpark.service.ParkingSessionService;
import com.example.smartpark.service.VehicleService;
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

import java.util.Set;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class VehiclesController {

    private final VehicleService vehicleService;
    private final ParkingSessionService parkingSessionService;

    @PostMapping("/vehicle/register")
    public ResponseEntity<VehicleDTO> registerCar(@RequestBody @Valid VehicleDTO vehicleDTO) {
        VehicleDTO vehicle = vehicleService.registerCar(vehicleDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(vehicle);
    }

    @GetMapping("vehicles/parked/{lotID}")
    public ResponseEntity<Set<VehicleDTO>> getParkedVehicles(@PathVariable Long lotID) {
        Set<VehicleDTO> parkedVehicles = parkingSessionService.getParkedVehicles(lotID);

        return ResponseEntity.status(HttpStatus.OK).body(parkedVehicles);
    }
}
