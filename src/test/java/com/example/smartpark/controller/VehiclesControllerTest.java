package com.example.smartpark.controller;

import com.example.smartpark.dto.VehicleDTO;
import com.example.smartpark.enums.VehicleType;
import com.example.smartpark.exceptions.ResourceNotFoundException;
import com.example.smartpark.service.ParkingSessionService;
import com.example.smartpark.service.VehicleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;

import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class VehiclesControllerTest {

    @MockitoBean
    private VehicleService vehicleService;

    @MockitoBean
    private ParkingSessionService parkingSessionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void registerCar_Success() throws Exception {
        VehicleType vehicleType = VehicleType.CAR;
        String plate = "1234";
        String name = "John Doe";

        VehicleDTO vehicleDTO = VehicleDTO.builder()
                .vehicleType(vehicleType)
                .plateNumber(plate)
                .ownerName(name)
                .build();

        String requestBody = objectMapper.writeValueAsString(vehicleDTO);

        when(vehicleService.registerCar(any())).thenReturn(vehicleDTO);
        mockMvc.perform(post("/api/v1/vehicle/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vehicleType").value(vehicleType.name()))
                .andExpect(jsonPath("$.plateNumber").value(plate))
                .andExpect(jsonPath("$.ownerName").value(name));
    }

    @Test
    public void registerCar_MissingRequestBody() throws Exception {

        VehicleDTO vehicleDTO = VehicleDTO.builder()
                .build();

        String requestBody = objectMapper.writeValueAsString(vehicleDTO);

        when(vehicleService.registerCar(any())).thenReturn(vehicleDTO);
        mockMvc.perform(post("/api/v1/vehicle/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.vehicleType").value("Vehicle's Type is required"))
                .andExpect(jsonPath("$.validationErrors.ownerName").value("Owner's Name is required"))
                .andExpect(jsonPath("$.error").value("Validation Failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/vehicle/register"));
    }

    @Test
    public void getParkedVehicles_Success() throws Exception {
        VehicleType vehicleType = VehicleType.CAR;
        String plate = "1234";
        String name = "John Doe";

        VehicleDTO vehicleDTO = VehicleDTO.builder()
                .vehicleType(vehicleType)
                .plateNumber(plate)
                .ownerName(name)
                .build();

        Set<VehicleDTO> vehicleDTOSet = Set.of(vehicleDTO);

        when(parkingSessionService.getParkedVehicles(anyLong())).thenReturn(vehicleDTOSet);
        mockMvc.perform(get("/api/v1/vehicles/parked/{lotID}", 1L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    public void getParkedVehicles_ResourceNotFound() throws Exception {

        String errorMessage = "Test Error";
        when(parkingSessionService.getParkedVehicles(anyLong())).thenThrow(new ResourceNotFoundException(errorMessage));
        mockMvc.perform(get("/api/v1/vehicles/parked/{lotID}", 1L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/api/v1/vehicles/parked/1"))
                .andExpect(jsonPath("$.message").value(errorMessage));
    }

}