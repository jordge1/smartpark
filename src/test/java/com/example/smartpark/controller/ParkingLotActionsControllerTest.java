package com.example.smartpark.controller;

import com.example.smartpark.dto.*;
import com.example.smartpark.exceptions.ParkingLotFullException;
import com.example.smartpark.exceptions.ResourceNotFoundException;
import com.example.smartpark.service.ParkingLotService;
import com.example.smartpark.service.ParkingSessionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class ParkingLotActionsControllerTest {

    @MockitoBean
    private ParkingLotService parkingLotService;

    @MockitoBean
    private ParkingSessionService parkingSessionService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    public void checkIn_Success() throws Exception {

        String plateNumber = "12345";
        CheckInRequest checkInRequest = CheckInRequest.builder()
                .lotId(1L)
                .licensePlate(plateNumber)
                .build();

        String requestBody = objectMapper.writeValueAsString(checkInRequest);

        VehicleDTO vehicleDTO = VehicleDTO.builder()
                .plateNumber(plateNumber)
                .build();

        String location = "Luzon";
        ParkingLotDTO parkingLotDTO = ParkingLotDTO.builder()
                .id(1L)
                .location(location)
                .build();

        LocalDateTime now = LocalDateTime.now();
        ParkingRecord parkingRecord = ParkingRecord.builder()
                .vehicleDTO(vehicleDTO)
                .parkingLotDTO(parkingLotDTO)
                .checkInTime(now)
                .build();

        when(parkingSessionService.checkInVehicle(any())).thenReturn(parkingRecord);
        mockMvc.perform(post("/api/v1/parking/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vehicleDTO.plateNumber").value(plateNumber))
                .andExpect(jsonPath("$.parkingLotDTO.id").value(1L))
                .andExpect(jsonPath("$.parkingLotDTO.location").value(location));
    }

    @Test
    public void checkin_MaxCapacity() throws Exception {
        CheckInRequest checkInRequest = CheckInRequest.builder()
                .lotId(1L)
                .licensePlate("12345")
                .build();

        String requestBody = objectMapper.writeValueAsString(checkInRequest);

        String expectedErrMsg = "Test Error";
        when(parkingSessionService.checkInVehicle(any())).thenThrow(new ParkingLotFullException(expectedErrMsg));
        mockMvc.perform(post("/api/v1/parking/check-in")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/api/v1/parking/check-in"))
                .andExpect(jsonPath("$.message").value(expectedErrMsg));
    }

    @Test
    public void checkin_MissingResource() throws Exception {
        CheckInRequest checkInRequest = CheckInRequest.builder()
                .lotId(1L)
                .licensePlate("12345")
                .build();

        String requestBody = objectMapper.writeValueAsString(checkInRequest);

        String expectedErrMsg = "Test Error";
        when(parkingSessionService.checkInVehicle(any())).thenThrow(new ResourceNotFoundException(expectedErrMsg));
        mockMvc.perform(post("/api/v1/parking/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/api/v1/parking/check-in"))
                .andExpect(jsonPath("$.message").value(expectedErrMsg));
    }

    @Test
    public void checkin_MissingRequestBody() throws Exception {
        CheckInRequest checkInRequest = CheckInRequest.builder().build();

        String requestBody = objectMapper.writeValueAsString(checkInRequest);

        when(parkingSessionService.checkInVehicle(any())).thenReturn(ParkingRecord.builder().build());
        mockMvc.perform(post("/api/v1/parking/check-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/parking/check-in"))
                .andExpect(jsonPath("$.validationErrors.lotId").value("Lot ID is required"))
                .andExpect(jsonPath("$.validationErrors.licensePlate").value("License Plate is required"));
    }

    @Test
    public void checkout_Success() throws Exception {
        String plateNumber = "1234";
        CheckOutRequest checkOutRequest = CheckOutRequest.builder()
                .lotId(1L)
                .licensePlate(plateNumber)
                .build();

        String requestBody = objectMapper.writeValueAsString(checkOutRequest);

        VehicleDTO vehicleDTO = VehicleDTO.builder()
                .plateNumber(plateNumber)
                .build();

        String location = "Luzon";
        ParkingLotDTO parkingLotDTO = ParkingLotDTO.builder()
                .id(1L)
                .location(location)
                .build();

        LocalDateTime now = LocalDateTime.now();
        ParkingRecord parkingRecord = ParkingRecord.builder()
                .vehicleDTO(vehicleDTO)
                .parkingLotDTO(parkingLotDTO)
                .checkInTime(now)
                .build();

        when(parkingSessionService.checkoutVehicle(any())).thenReturn(parkingRecord);
        mockMvc.perform(put("/api/v1/parking/check-out")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vehicleDTO.plateNumber").value(plateNumber))
                .andExpect(jsonPath("$.parkingLotDTO.id").value(1L))
                .andExpect(jsonPath("$.parkingLotDTO.location").value(location));
    }

    @Test
    public void checkout_ResourceNotFound() throws Exception {
        String plateNumber = "1234";
        CheckOutRequest checkOutRequest = CheckOutRequest.builder()
                .lotId(1L)
                .licensePlate(plateNumber)
                .build();

        String requestBody = objectMapper.writeValueAsString(checkOutRequest);
        String expectedErrMsg = "Test Err Message";

        when(parkingSessionService.checkoutVehicle(any())).thenThrow(new ResourceNotFoundException(expectedErrMsg));
        mockMvc.perform(put("/api/v1/parking/check-out")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(expectedErrMsg))
                .andExpect(jsonPath("$.path").value("/api/v1/parking/check-out"));
    }

    @Test
    public void checkout_AlreadyCheckout() throws Exception {
        String plateNumber = "1234";
        CheckOutRequest checkOutRequest = CheckOutRequest.builder()
                .lotId(1L)
                .licensePlate(plateNumber)
                .build();

        String requestBody = objectMapper.writeValueAsString(checkOutRequest);
        String expectedErrMsg = "Test Err Message";

        when(parkingSessionService.checkoutVehicle(any())).thenThrow(new IllegalStateException(expectedErrMsg));
        mockMvc.perform(put("/api/v1/parking/check-out")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(expectedErrMsg))
                .andExpect(jsonPath("$.path").value("/api/v1/parking/check-out"));
    }

    @Test
    public void checkout_InternalServerError() throws Exception {
        String plateNumber = "1234";
        CheckOutRequest checkOutRequest = CheckOutRequest.builder()
                .lotId(1L)
                .licensePlate(plateNumber)
                .build();

        String requestBody = objectMapper.writeValueAsString(checkOutRequest);
        String expectedErrMsg = "Test Err Message";

        when(parkingSessionService.checkoutVehicle(any())).thenThrow(new RuntimeException(expectedErrMsg));
        mockMvc.perform(put("/api/v1/parking/check-out")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(jsonPath("$.path").value("/api/v1/parking/check-out"));
    }

    @Test
    public void checkout_MissingRequestBody() throws Exception {
        CheckOutRequest checkOutRequest = CheckOutRequest.builder()
                .build();

        String requestBody = objectMapper.writeValueAsString(checkOutRequest);

        when(parkingSessionService.checkoutVehicle(any())).thenReturn(ParkingRecord.builder().build());
        mockMvc.perform(put("/api/v1/parking/check-out")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/parking/check-out"))
                .andExpect(jsonPath("$.validationErrors.lotId").value("Lot ID is required"))
                .andExpect(jsonPath("$.validationErrors.licensePlate").value("License Plate is required"));
    }
}
