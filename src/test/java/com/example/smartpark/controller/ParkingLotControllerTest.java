package com.example.smartpark.controller;

import com.example.smartpark.dto.ParkingLotDTO;
import com.example.smartpark.dto.ParkingLotStatus;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class ParkingLotControllerTest {

    @MockitoBean
    private ParkingLotService parkingLotService;

    @MockitoBean
    private ParkingSessionService parkingSessionService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    public void registerParkingLot_Success() throws Exception {

        String location = "Luzon";
        int capacity = 6;

        ParkingLotDTO parkingLotDTO = ParkingLotDTO.builder()
                .location(location)
                .capacity(capacity)
                .build();

        String requestBody = objectMapper.writeValueAsString(parkingLotDTO);

        when(parkingLotService.registerParkingLot(any())).thenReturn(parkingLotDTO);

        mockMvc.perform(post("/api/v1/parking-lot/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.location").value(location))
                .andExpect(jsonPath("$.capacity").value(capacity));

    }

    @Test
    public void registerParkingLot_MissingRequestBody() throws Exception {

        ParkingLotDTO parkingLotDTO = ParkingLotDTO.builder().build();

        String requestBody = objectMapper.writeValueAsString(parkingLotDTO);

        when(parkingLotService.registerParkingLot(any())).thenReturn(parkingLotDTO);

        mockMvc.perform(post("/api/v1/parking-lot/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/parking-lot/register"))
                .andExpect(jsonPath("$.validationErrors.location").value("Parking Lot Location is Required"))
                .andExpect(jsonPath("$.validationErrors.capacity").value("Parking Lot Capacity is required"));
    }

    @Test
    public void registerParkingLot_ZeroCapacity() throws Exception {

        ParkingLotDTO parkingLotDTO = ParkingLotDTO.builder()
                .capacity(0)
                .location("Luzon")
                .build();

        String requestBody = objectMapper.writeValueAsString(parkingLotDTO);

        when(parkingLotService.registerParkingLot(any())).thenReturn(parkingLotDTO);

        mockMvc.perform(post("/api/v1/parking-lot/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/parking-lot/register"))
                .andExpect(jsonPath("$.validationErrors.capacity").value("Parking Lot Capacity must be at least 1"));
    }

    @Test
    public void getOccupancyAndAvailability_Success() throws Exception {
        int available = 30;
        int occupied = 20;
        int capacity = 20;

        ParkingLotStatus parkingLotStatus = ParkingLotStatus.builder()
                .lotId(1L)
                .available(available)
                .occupied(occupied)
                .capacity(capacity)
                .build();

        when(parkingSessionService.getLotStatus(anyLong())).thenReturn(parkingLotStatus);

        mockMvc.perform(get("/api/v1/parking-lot/status/{lotID}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(available))
                .andExpect(jsonPath("$.occupied").value(occupied))
                .andExpect(jsonPath("$.capacity").value(capacity));
    }

    @Test
    public void getOccupancyAndAvailability_ResourceNotFound() throws Exception {

        String expectedErrMsg = "Test Error";

        when(parkingSessionService.getLotStatus(anyLong())).thenThrow(new ResourceNotFoundException(expectedErrMsg));

        mockMvc.perform(get("/api/v1/parking-lot/status/{lotID}", 1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(expectedErrMsg))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }
}
