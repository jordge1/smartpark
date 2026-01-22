package com.example.smartpark.service;

import com.example.smartpark.dto.VehicleDTO;
import com.example.smartpark.entity.Vehicle;
import com.example.smartpark.repository.VehicleRepository;
import com.example.smartpark.utils.LicensePlateUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleDTO registerCar(VehicleDTO vehicleDTO) {
        Vehicle vehicle = Vehicle.builder()
                .plateNumber(LicensePlateUtil.generateLicensePlate(10, true))
                .vehicleType(vehicleDTO.getVehicleType())
                .ownerName(vehicleDTO.getOwnerName())
                .build();

        Vehicle savedVehicle = vehicleRepository.save(vehicle);

        // Rebuild to DTO using the saved data
        return VehicleDTO.builder()
                .id(savedVehicle.getId())
                .plateNumber(savedVehicle.getPlateNumber())
                .ownerName(savedVehicle.getOwnerName())
                .vehicleType(savedVehicle.getVehicleType())
                .build();

    }
}
