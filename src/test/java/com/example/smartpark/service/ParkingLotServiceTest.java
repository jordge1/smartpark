package com.example.smartpark.service;

import com.example.smartpark.dto.ParkingLotDTO;
import com.example.smartpark.entity.ParkingLot;
import com.example.smartpark.repository.ParkingLotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
public class ParkingLotServiceTest {

    @MockitoBean
    private ParkingLotRepository parkingLotRepository;

    @Autowired
    private ParkingLotService parkingLotService;

    private ParkingLotDTO parkingLotDTO;

    @BeforeEach
    void setUp() {
        parkingLotDTO = ParkingLotDTO.builder()
                .capacity(100)
                .location("Building A")
                .build();
    }

    @Test
    void registerParkingLot_Success() {
        when(parkingLotRepository.save(any(ParkingLot.class))).thenAnswer(invocation -> {
            ParkingLot parkingLot = invocation.getArgument(0);
            return ParkingLot.builder()
                    .id(1L)
                    .capacity(parkingLot.getCapacity())
                    .location(parkingLot.getLocation())
                    .build();
        });

        ParkingLotDTO result = parkingLotService.registerParkingLot(parkingLotDTO);

        assertNotNull(result);
        assertEquals(100, result.getCapacity());
        assertEquals("Building A", result.getLocation());

        verify(parkingLotRepository, times(1)).save(any(ParkingLot.class));
    }

    @Test
    void registerParkingLot_WithDifferentCapacity() {
        ParkingLotDTO dto = ParkingLotDTO.builder()
                .capacity(50)
                .location("Building B")
                .build();

        when(parkingLotRepository.save(any(ParkingLot.class))).thenAnswer(invocation -> {
            ParkingLot parkingLot = invocation.getArgument(0);
            return ParkingLot.builder()
                    .id(2L)
                    .capacity(parkingLot.getCapacity())
                    .location(parkingLot.getLocation())
                    .build();
        });

        ParkingLotDTO result = parkingLotService.registerParkingLot(dto);

        assertNotNull(result);
        assertEquals(50, result.getCapacity());
        assertEquals("Building B", result.getLocation());

        verify(parkingLotRepository, times(1)).save(any(ParkingLot.class));
    }

    @Test
    void registerParkingLot_WithZeroCapacity() {
        ParkingLotDTO dto = ParkingLotDTO.builder()
                .capacity(0)
                .location("Building C")
                .build();

        when(parkingLotRepository.save(any(ParkingLot.class))).thenAnswer(invocation -> {
            ParkingLot parkingLot = invocation.getArgument(0);
            return ParkingLot.builder()
                    .id(3L)
                    .capacity(parkingLot.getCapacity())
                    .location(parkingLot.getLocation())
                    .build();
        });

        ParkingLotDTO result = parkingLotService.registerParkingLot(dto);

        assertNotNull(result);
        assertEquals(0, result.getCapacity());
        assertEquals("Building C", result.getLocation());

        verify(parkingLotRepository, times(1)).save(any(ParkingLot.class));
    }

    @Test
    void registerParkingLot_WithNullLocation() {
        ParkingLotDTO dto = ParkingLotDTO.builder()
                .capacity(100)
                .location(null)
                .build();

        when(parkingLotRepository.save(any(ParkingLot.class))).thenAnswer(invocation -> {
            ParkingLot parkingLot = invocation.getArgument(0);
            return ParkingLot.builder()
                    .id(4L)
                    .capacity(parkingLot.getCapacity())
                    .location(parkingLot.getLocation())
                    .build();
        });

        ParkingLotDTO result = parkingLotService.registerParkingLot(dto);

        assertNotNull(result);
        assertEquals(100, result.getCapacity());
        assertNull(result.getLocation());

        verify(parkingLotRepository, times(1)).save(any(ParkingLot.class));
    }
}
