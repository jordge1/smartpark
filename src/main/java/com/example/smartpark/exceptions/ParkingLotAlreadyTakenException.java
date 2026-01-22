package com.example.smartpark.exceptions;

public class ParkingLotAlreadyTakenException extends RuntimeException {

    public ParkingLotAlreadyTakenException(String message) {
        super(message);
    }
}
