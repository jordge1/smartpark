package com.example.smartpark.service;

import com.example.smartpark.dto.VehicleDTO;
import com.example.smartpark.entity.Vehicle;
import com.example.smartpark.enums.VehicleType;
import com.example.smartpark.repository.VehicleRepository;
import com.example.smartpark.utils.LicensePlateUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
public class VehicleServiceTest {

    @MockitoBean
    private VehicleRepository vehicleRepository;

    @Autowired
    private VehicleService vehicleService;

    private VehicleDTO vehicleDTO;

    @BeforeEach
    void setUp() {
        vehicleDTO = VehicleDTO.builder()
                .vehicleType(VehicleType.CAR)
                .ownerName("John Doe")
                .build();
    }

    @Test
    void registerCar_Success() {
        // Arrange
        String generatedPlate = "ABC1234567";

        try (MockedStatic<LicensePlateUtil> mockedUtil = mockStatic(LicensePlateUtil.class)) {
            mockedUtil.when(() -> LicensePlateUtil.generateLicensePlate(10, true))
                    .thenReturn(generatedPlate);

            when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> {
                Vehicle vehicle = invocation.getArgument(0);
                return Vehicle.builder()
                        .id(1L)
                        .plateNumber(vehicle.getPlateNumber())
                        .vehicleType(vehicle.getVehicleType())
                        .ownerName(vehicle.getOwnerName())
                        .build();
            });

            VehicleDTO result = vehicleService.registerCar(vehicleDTO);

            assertNotNull(result);
            assertEquals(1L, result.getId());
            assertEquals(generatedPlate, result.getPlateNumber());
            assertEquals(VehicleType.CAR, result.getVehicleType());
            assertEquals("John Doe", result.getOwnerName());

            verify(vehicleRepository, times(1)).save(any(Vehicle.class));
            mockedUtil.verify(() -> LicensePlateUtil.generateLicensePlate(10, true), times(1));
        }
    }

    @Test
    void registerCar_VerifyVehicleCreation() {
        String generatedPlate = "XYZ9876543";
        ArgumentCaptor<Vehicle> vehicleCaptor = ArgumentCaptor.forClass(Vehicle.class);

        try (MockedStatic<LicensePlateUtil> mockedUtil = mockStatic(LicensePlateUtil.class)) {
            mockedUtil.when(() -> LicensePlateUtil.generateLicensePlate(10, true))
                    .thenReturn(generatedPlate);

            when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> {
                Vehicle vehicle = invocation.getArgument(0);
                return Vehicle.builder()
                        .id(2L)
                        .plateNumber(vehicle.getPlateNumber())
                        .vehicleType(vehicle.getVehicleType())
                        .ownerName(vehicle.getOwnerName())
                        .build();
            });

            vehicleService.registerCar(vehicleDTO);

            verify(vehicleRepository).save(vehicleCaptor.capture());
            Vehicle capturedVehicle = vehicleCaptor.getValue();

            assertEquals(generatedPlate, capturedVehicle.getPlateNumber());
            assertEquals(VehicleType.CAR, capturedVehicle.getVehicleType());
            assertEquals("John Doe", capturedVehicle.getOwnerName());
        }
    }

    @Test
    void registerCar_WithDifferentVehicleType() {
        VehicleDTO truckDTO = VehicleDTO.builder()
                .vehicleType(VehicleType.TRUCK)
                .ownerName("Jane Smith")
                .build();

        String generatedPlate = "TRK1112223";

        try (MockedStatic<LicensePlateUtil> mockedUtil = mockStatic(LicensePlateUtil.class)) {
            mockedUtil.when(() -> LicensePlateUtil.generateLicensePlate(10, true))
                    .thenReturn(generatedPlate);

            when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> {
                Vehicle vehicle = invocation.getArgument(0);
                return Vehicle.builder()
                        .id(3L)
                        .plateNumber(vehicle.getPlateNumber())
                        .vehicleType(vehicle.getVehicleType())
                        .ownerName(vehicle.getOwnerName())
                        .build();
            });

            VehicleDTO result = vehicleService.registerCar(truckDTO);

            assertNotNull(result);
            assertEquals(3L, result.getId());
            assertEquals(generatedPlate, result.getPlateNumber());
            assertEquals(VehicleType.TRUCK, result.getVehicleType());
            assertEquals("Jane Smith", result.getOwnerName());

            verify(vehicleRepository, times(1)).save(any(Vehicle.class));
        }
    }
}
