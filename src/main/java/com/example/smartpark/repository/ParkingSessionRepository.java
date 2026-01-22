package com.example.smartpark.repository;

import com.example.smartpark.entity.ParkingLot;
import com.example.smartpark.entity.ParkingSession;
import com.example.smartpark.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface ParkingSessionRepository extends JpaRepository<ParkingSession, Long> {

    int countByParkingLotAndCheckOutTimeIsNull(ParkingLot parkingLot);

    @Query("SELECT s.vehicle FROM ParkingSession s WHERE s.parkingLot.id = :lotId AND s.checkOutTime IS NULL")
    Set<Vehicle> findVehiclesByParkingLotIdAndCheckOutTimeIsNull(@Param("lotId") Long lotId);

    @Query("SELECT p FROM ParkingSession p " +
            "WHERE p.vehicle.plateNumber = :plateNumber " +
            "AND p.checkOutTime IS NULL")
    Optional<ParkingSession> findByVehiclePlateNumber(@Param("plateNumber") String plateNumber);

}
