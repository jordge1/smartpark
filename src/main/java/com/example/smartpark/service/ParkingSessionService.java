package com.example.smartpark.service;

import com.example.smartpark.dto.CheckInRequest;
import com.example.smartpark.dto.CheckOutRequest;
import com.example.smartpark.dto.ParkingLotDTO;
import com.example.smartpark.dto.ParkingLotStatus;
import com.example.smartpark.dto.ParkingRecord;
import com.example.smartpark.dto.VehicleDTO;
import com.example.smartpark.entity.ParkingLot;
import com.example.smartpark.entity.ParkingSession;
import com.example.smartpark.entity.Vehicle;
import com.example.smartpark.exceptions.ParkingLotAlreadyTakenException;
import com.example.smartpark.exceptions.ParkingLotFullException;
import com.example.smartpark.exceptions.ResourceNotFoundException;
import com.example.smartpark.repository.ParkingLotRepository;
import com.example.smartpark.repository.ParkingSessionRepository;
import com.example.smartpark.repository.VehicleRepository;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ParkingSessionService {

    private final ParkingLotRepository parkingLotRepository;
    private final VehicleRepository vehicleRepository;
    private final ParkingSessionRepository parkingSessionRepository;

    @Transactional
    public ParkingRecord checkInVehicle(CheckInRequest checkInRequest) {

        // Validation for Plate Number
        Optional<Vehicle> byPlateNumber = vehicleRepository.findByPlateNumber(checkInRequest.getLicensePlate());
        if (byPlateNumber.isEmpty()) {
            throw new ResourceNotFoundException("Vehicle with Plate Number: " + checkInRequest.getLicensePlate() + " not found");
        }

        Optional<ParkingLot> lotByID = parkingLotRepository.findById(checkInRequest.getLotId());
        if (lotByID.isEmpty()) {
            throw new ResourceNotFoundException("Parking Lot with ID: " + checkInRequest.getLotId() + " not found");
        }


        ParkingLot parkingLot = lotByID.get();
        // Count all the check-ined cars in a parking lot
        int countOccupied = parkingSessionRepository.countByParkingLotAndCheckOutTimeIsNull(parkingLot);
        if (parkingLot.getCapacity() <= countOccupied) {
            throw new ParkingLotFullException("Parking lot is already full");
        }

        try {

            LocalDateTime checkInTime = LocalDateTime.now();
            ParkingSession parkingSession = ParkingSession.builder()
                    .vehicle(byPlateNumber.get())
                    .checkInTime(checkInTime)
                    .parkingLot(lotByID.get())
                    .build();

            parkingSessionRepository.save(parkingSession);

            Vehicle vehicle = byPlateNumber.get();
            VehicleDTO vehicleDTO = VehicleDTO.builder()
                    .id(vehicle.getId())
                    .vehicleType(vehicle.getVehicleType())
                    .plateNumber(vehicle.getPlateNumber())
                    .ownerName(vehicle.getOwnerName())
                    .build();

            ParkingLotDTO parkingLotDTO = ParkingLotDTO.builder()
                    .id(parkingLot.getId())
                    .capacity(parkingLot.getCapacity())
                    .location(parkingLot.getLocation())
                    .build();

            return ParkingRecord.builder()
                    .vehicleDTO(vehicleDTO)
                    .parkingLotDTO(parkingLotDTO)
                    .checkInTime(checkInTime)
                    .build();

        } catch (OptimisticLockException e) {
            // Since we're using @Version we prevents multiple checkins at the same time by Optimistic Locking
            throw new ParkingLotAlreadyTakenException("Parking Lot is already taken");
        }
    }

    @Transactional
    public ParkingRecord checkoutVehicle(CheckOutRequest checkOutRequest) {
        Optional<Vehicle> byPlateNumber = vehicleRepository.findByPlateNumber(checkOutRequest.getLicensePlate());
        if (byPlateNumber.isEmpty()) {
            throw new ResourceNotFoundException("Vehicle with Plate Number: " + checkOutRequest.getLicensePlate() + " not found");
        }

        Optional<ParkingLot> lotByID = parkingLotRepository.findById(checkOutRequest.getLotId());
        if (lotByID.isEmpty()) {
            throw new ResourceNotFoundException("Parking Lot with ID: " + checkOutRequest.getLotId() + " not found");
        }


        ParkingSession session = parkingSessionRepository
                .findByVehiclePlateNumber(checkOutRequest.getLicensePlate())
                .orElseThrow(() -> new IllegalStateException(
                        "Vehicle already checked out"));

        LocalDateTime checkOutTime = LocalDateTime.now();

        session.setCheckOutTime(checkOutTime);
        parkingSessionRepository.save(session);

        Vehicle vehicle = byPlateNumber.get();
        VehicleDTO vehicleDTO = VehicleDTO.builder()
                .id(vehicle.getId())
                .vehicleType(vehicle.getVehicleType())
                .plateNumber(vehicle.getPlateNumber())
                .ownerName(vehicle.getOwnerName())
                .build();

        ParkingLot parkingLot = lotByID.get();
        ParkingLotDTO parkingLotDTO = ParkingLotDTO.builder()
                .id(parkingLot.getId())
                .capacity(parkingLot.getCapacity())
                .location(parkingLot.getLocation())
                .build();

        return ParkingRecord.builder()
                .vehicleDTO(vehicleDTO)
                .parkingLotDTO(parkingLotDTO)
                .checkInTime(session.getCheckInTime())
                .checkoutTime(checkOutTime)
                .build();
    }

    /**
     * Get current occupancy and available slots for a parking lot
     */
    @Transactional(readOnly = true)
    public ParkingLotStatus getLotStatus(Long lotId) {
        ParkingLot lot = parkingLotRepository.findById(lotId)
                .orElseThrow(() -> new ResourceNotFoundException("Parking lot not found"));

        int occupied = parkingSessionRepository.countByParkingLotAndCheckOutTimeIsNull(lot);
        int available = lot.getCapacity() - occupied;

        return new ParkingLotStatus(lot.getId(), lot.getLocation(), lot.getCapacity(), occupied, available);
    }

    /**
     * Get all vehicles currently parked in a parking lot
     */
    @Transactional(readOnly = true)
    public Set<VehicleDTO> getParkedVehicles(Long lotId) {
        return parkingSessionRepository.findVehiclesByParkingLotIdAndCheckOutTimeIsNull(lotId)
                .stream()
                .map(vehicle ->
                        VehicleDTO.builder()
                                .id(vehicle.getId())
                                .vehicleType(vehicle.getVehicleType())
                                .ownerName(vehicle.getOwnerName())
                                .plateNumber(vehicle.getPlateNumber())
                                .build())
                .collect(Collectors.toSet());
    }
}
