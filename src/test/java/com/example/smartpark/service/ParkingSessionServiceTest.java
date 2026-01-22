package com.example.smartpark.service;

import com.example.smartpark.dto.CheckInRequest;
import com.example.smartpark.dto.CheckOutRequest;
import com.example.smartpark.dto.ParkingLotStatus;
import com.example.smartpark.dto.ParkingRecord;
import com.example.smartpark.dto.VehicleDTO;
import com.example.smartpark.entity.ParkingLot;
import com.example.smartpark.entity.ParkingSession;
import com.example.smartpark.entity.Vehicle;
import com.example.smartpark.enums.VehicleType;
import com.example.smartpark.exceptions.ParkingLotAlreadyTakenException;
import com.example.smartpark.exceptions.ParkingLotFullException;
import com.example.smartpark.exceptions.ResourceNotFoundException;
import com.example.smartpark.repository.ParkingLotRepository;
import com.example.smartpark.repository.ParkingSessionRepository;
import com.example.smartpark.repository.VehicleRepository;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@SpringBootTest
public class ParkingSessionServiceTest {

    @MockitoBean
    private ParkingLotRepository parkingLotRepository;

    @MockitoBean
    private VehicleRepository vehicleRepository;

    @MockitoBean
    private ParkingSessionRepository parkingSessionRepository;

    @Autowired
    private ParkingSessionService parkingSessionService;

    private Vehicle testVehicle;
    private ParkingLot testParkingLot;
    private CheckInRequest checkInRequest;
    private CheckOutRequest checkOutRequest;

    @BeforeEach
    void setUp() {
        testVehicle = Vehicle.builder()
                .id(1L)
                .plateNumber("ABC123")
                .ownerName("John Doe")
                .vehicleType(VehicleType.CAR)
                .build();

        testParkingLot = ParkingLot.builder()
                .id(1L)
                .location("Building A")
                .capacity(100)
                .build();

        checkInRequest = new CheckInRequest();
        checkInRequest.setLicensePlate("ABC123");
        checkInRequest.setLotId(1L);

        checkOutRequest = new CheckOutRequest();
        checkOutRequest.setLicensePlate("ABC123");
        checkOutRequest.setLotId(1L);
    }

    @Test
    void checkInVehicle_Success() {
        // Arrange
        when(vehicleRepository.findByPlateNumber("ABC123")).thenReturn(Optional.of(testVehicle));
        when(parkingLotRepository.findById(1L)).thenReturn(Optional.of(testParkingLot));
        when(parkingSessionRepository.countByParkingLotAndCheckOutTimeIsNull(testParkingLot)).thenReturn(50);
        when(parkingSessionRepository.save(any(ParkingSession.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        ParkingRecord result = parkingSessionService.checkInVehicle(checkInRequest);

        // Assert
        assertNotNull(result);
        assertEquals("ABC123", result.getVehicleDTO().getPlateNumber());
        assertEquals("John Doe", result.getVehicleDTO().getOwnerName());
        assertEquals("Building A", result.getParkingLotDTO().getLocation());
        assertEquals(100, result.getParkingLotDTO().getCapacity());
        assertNotNull(result.getCheckInTime());

        verify(parkingSessionRepository, times(1)).save(any(ParkingSession.class));
    }

    @Test
    void checkInVehicle_VehicleNotFound_ThrowsException() {
        // Arrange
        when(vehicleRepository.findByPlateNumber("ABC123")).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> parkingSessionService.checkInVehicle(checkInRequest)
        );

        assertTrue(exception.getMessage().contains("Vehicle with Plate Number: ABC123 not found"));
        verify(parkingSessionRepository, never()).save(any(ParkingSession.class));
    }

    @Test
    void checkInVehicle_ParkingLotNotFound_ThrowsException() {
        // Arrange
        when(vehicleRepository.findByPlateNumber("ABC123")).thenReturn(Optional.of(testVehicle));
        when(parkingLotRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> parkingSessionService.checkInVehicle(checkInRequest)
        );

        assertTrue(exception.getMessage().contains("Parking Lot with ID: 1 not found"));
        verify(parkingSessionRepository, never()).save(any(ParkingSession.class));
    }

    @Test
    void checkInVehicle_ParkingLotFull_ThrowsException() {
        // Arrange
        when(vehicleRepository.findByPlateNumber("ABC123")).thenReturn(Optional.of(testVehicle));
        when(parkingLotRepository.findById(1L)).thenReturn(Optional.of(testParkingLot));
        when(parkingSessionRepository.countByParkingLotAndCheckOutTimeIsNull(testParkingLot)).thenReturn(100);

        // Act & Assert
        ParkingLotFullException exception = assertThrows(
                ParkingLotFullException.class,
                () -> parkingSessionService.checkInVehicle(checkInRequest)
        );

        assertEquals("Parking lot is already full", exception.getMessage());
        verify(parkingSessionRepository, never()).save(any(ParkingSession.class));
    }

    @Test
    void checkInVehicle_OptimisticLockException_ThrowsParkingLotAlreadyTakenException() {
        // Arrange
        when(vehicleRepository.findByPlateNumber("ABC123")).thenReturn(Optional.of(testVehicle));
        when(parkingLotRepository.findById(1L)).thenReturn(Optional.of(testParkingLot));
        when(parkingSessionRepository.countByParkingLotAndCheckOutTimeIsNull(testParkingLot)).thenReturn(50);
        when(parkingSessionRepository.save(any(ParkingSession.class))).thenThrow(new OptimisticLockException());

        // Act & Assert
        ParkingLotAlreadyTakenException exception = assertThrows(
                ParkingLotAlreadyTakenException.class,
                () -> parkingSessionService.checkInVehicle(checkInRequest)
        );

        assertEquals("Parking Lot is already taken", exception.getMessage());
    }

    @Test
    void checkoutVehicle_Success() {
        // Arrange
        LocalDateTime checkInTime = LocalDateTime.now().minusHours(2);
        ParkingSession session = ParkingSession.builder()
                .id(1L)
                .vehicle(testVehicle)
                .parkingLot(testParkingLot)
                .checkInTime(checkInTime)
                .build();

        when(vehicleRepository.findByPlateNumber("ABC123")).thenReturn(Optional.of(testVehicle));
        when(parkingLotRepository.findById(1L)).thenReturn(Optional.of(testParkingLot));
        when(parkingSessionRepository.findByVehiclePlateNumber("ABC123")).thenReturn(Optional.of(session));
        when(parkingSessionRepository.save(any(ParkingSession.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        ParkingRecord result = parkingSessionService.checkoutVehicle(checkOutRequest);

        // Assert
        assertNotNull(result);
        assertEquals("ABC123", result.getVehicleDTO().getPlateNumber());
        assertEquals(checkInTime, result.getCheckInTime());
        assertNotNull(result.getCheckoutTime());
        assertNotNull(session.getCheckOutTime());

        verify(parkingSessionRepository, times(1)).save(session);
    }

    @Test
    void checkoutVehicle_VehicleNotFound_ThrowsException() {
        // Arrange
        when(vehicleRepository.findByPlateNumber("ABC123")).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> parkingSessionService.checkoutVehicle(checkOutRequest)
        );

        assertTrue(exception.getMessage().contains("Vehicle with Plate Number: ABC123 not found"));
    }

    @Test
    void checkoutVehicle_ParkingLotNotFound_ThrowsException() {
        // Arrange
        when(vehicleRepository.findByPlateNumber("ABC123")).thenReturn(Optional.of(testVehicle));
        when(parkingLotRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> parkingSessionService.checkoutVehicle(checkOutRequest)
        );

        assertTrue(exception.getMessage().contains("Parking Lot with ID: 1 not found"));
    }

    @Test
    void checkoutVehicle_NoActiveSession_ThrowsException() {
        // Arrange
        when(vehicleRepository.findByPlateNumber("ABC123")).thenReturn(Optional.of(testVehicle));
        when(parkingLotRepository.findById(1L)).thenReturn(Optional.of(testParkingLot));
        when(parkingSessionRepository.findByVehiclePlateNumber("ABC123")).thenReturn(Optional.empty());

        // Act & Assert
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> parkingSessionService.checkoutVehicle(checkOutRequest)
        );

        assertEquals("Vehicle already checked out", exception.getMessage());
    }

    @Test
    void getLotStatus_Success() {
        // Arrange
        when(parkingLotRepository.findById(1L)).thenReturn(Optional.of(testParkingLot));
        when(parkingSessionRepository.countByParkingLotAndCheckOutTimeIsNull(testParkingLot)).thenReturn(60);

        // Act
        ParkingLotStatus result = parkingSessionService.getLotStatus(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getLotId());
        assertEquals("Building A", result.getLocation());
        assertEquals(100, result.getCapacity());
        assertEquals(60, result.getOccupied());
        assertEquals(40, result.getAvailable());
    }

    @Test
    void getLotStatus_ParkingLotNotFound_ThrowsException() {
        // Arrange
        when(parkingLotRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> parkingSessionService.getLotStatus(1L)
        );

        assertTrue(exception.getMessage().contains("Parking lot not found"));
    }

    @Test
    void getParkedVehicles_Success() {
        // Arrange
        Vehicle vehicle1 = Vehicle.builder()
                .plateNumber("ABC123")
                .ownerName("John Doe")
                .vehicleType(VehicleType.CAR)
                .build();

        Vehicle vehicle2 = Vehicle.builder()
                .plateNumber("XYZ789")
                .ownerName("Jane Smith")
                .vehicleType(VehicleType.CAR)
                .build();

        when(parkingSessionRepository.findVehiclesByParkingLotIdAndCheckOutTimeIsNull(1L))
                .thenReturn(Set.of(vehicle1, vehicle2));

        // Act
        Set<VehicleDTO> result = parkingSessionService.getParkedVehicles(1L);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().anyMatch(v -> v.getPlateNumber().equals("ABC123")));
        assertTrue(result.stream().anyMatch(v -> v.getPlateNumber().equals("XYZ789")));
    }

    @Test
    void getParkedVehicles_EmptyLot_ReturnsEmptySet() {
        // Arrange
        when(parkingSessionRepository.findVehiclesByParkingLotIdAndCheckOutTimeIsNull(1L))
                .thenReturn(Set.of());

        // Act
        Set<VehicleDTO> result = parkingSessionService.getParkedVehicles(1L);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
