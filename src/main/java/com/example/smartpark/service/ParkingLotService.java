package com.example.smartpark.service;

import com.example.smartpark.dto.ParkingLotDTO;
import com.example.smartpark.entity.ParkingLot;
import com.example.smartpark.repository.ParkingLotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ParkingLotService {

    private final ParkingLotRepository parkingLotRepository;

    @Transactional
    public ParkingLotDTO registerParkingLot(ParkingLotDTO parkingLotDTO) {
        ParkingLot parkingLot = ParkingLot.builder()
                .capacity(parkingLotDTO.getCapacity())
                .location(parkingLotDTO.getLocation())
                .build();

        ParkingLot saved = parkingLotRepository.save(parkingLot);

        // Rebuild to DTO using the saved data
        return ParkingLotDTO.builder()
                .id(saved.getId())
                .capacity(saved.getCapacity())
                .location(saved.getLocation())
                .build();
    }
}
