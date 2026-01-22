package com.example.smartpark.repository;

import com.example.smartpark.entity.Vehicle;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VehicleRepository extends CrudRepository<Vehicle, Long> {

    Optional<Vehicle> findByPlateNumber(String plateNumber);
}
